import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '../src/stores/auth'
import * as api from '../src/api/auth'
import type { UserVO } from '../src/types/auth'

vi.mock('../src/api/auth', () => ({ login: vi.fn(), me: vi.fn(), register: vi.fn() }))
const user: UserVO = { id: '9007199254740993', username: 'demo_student01', displayName: '学生', role: 'STUDENT', enabled: true, createdAt: '2026-12-06T12:00:00.000+08:00', updatedAt: '2026-12-06T12:00:00.000+08:00' }
const dto = { username: user.username, password: 'test-password' }

beforeEach(() => {
  vi.resetAllMocks()
  setActivePinia(createPinia())
  vi.mocked(api.login).mockResolvedValue({ token: 'test-token', tokenType: 'Bearer', expiresIn: 7200, user })
})

describe('auth store', () => {
  it('logs in, preserves string ID and clears session on logout', async () => {
    const auth = useAuthStore()
    await auth.signIn(dto)
    expect(auth.user?.id).toBe(user.id)
    expect(auth.authenticated).toBe(true)
    auth.logout()
    expect(auth.token).toBeNull()
    expect(auth.user).toBeNull()
  })
  it('ignores an invalidation from an older session', async () => {
    const auth = useAuthStore()
    await auth.signIn(dto)
    const old = auth.snapshot().revision
    auth.logout()
    await auth.signIn(dto)
    expect(auth.invalidate(old)).toBe(false)
    expect(auth.token).toBe('test-token')
    expect(auth.invalidate(auth.snapshot().revision)).toBe(true)
  })
  it('coalesces simultaneous profile requests', async () => {
    const auth = useAuthStore()
    await auth.signIn(dto)
    vi.mocked(api.me).mockResolvedValue(user)
    await Promise.all([auth.refreshProfile(), auth.refreshProfile()])
    expect(api.me).toHaveBeenCalledTimes(1)
  })
  it('does not restore a logged-out session after a late response', async () => {
    const auth = useAuthStore()
    await auth.signIn(dto)
    let resolve!: (value: UserVO) => void
    vi.mocked(api.me).mockReturnValue(new Promise<UserVO>((r) => { resolve = r }))
    const pending = auth.refreshProfile()
    const assertion = expect(pending).rejects.toThrow()
    auth.logout()
    resolve(user)
    await assertion
    expect(auth.user).toBeNull()
  })
})
