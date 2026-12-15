import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as authApi from '../api/auth'
import { ApiError } from '../api/contract'
import type { LoginDTO, UserVO } from '../types/auth'

const STORAGE_KEY = 'cems.accessToken'
function readToken(): string | null {
  try { return sessionStorage.getItem(STORAGE_KEY) || null } catch { return null }
}
function saveToken(token: string | null): void {
  try {
    if (token) sessionStorage.setItem(STORAGE_KEY, token)
    else sessionStorage.removeItem(STORAGE_KEY)
  } catch { /* storage unavailable: in-memory session remains usable */ }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(readToken())
  const user = ref<UserVO | null>(null)
  const revision = ref(0)
  const authenticated = computed(() => token.value !== null && user.value !== null)
  let pending: { revision: number; promise: Promise<UserVO> } | null = null

  function snapshot() { return { token: token.value, revision: revision.value } }
  function logout(): void {
    revision.value++
    token.value = null
    user.value = null
    saveToken(null)
    pending = null
  }
  function invalidate(expected: number): boolean {
    if (expected !== revision.value || !token.value) return false
    logout()
    return true
  }
  async function signIn(dto: LoginDTO): Promise<UserVO> {
    const expected = revision.value
    const result = await authApi.login(dto)
    if (revision.value !== expected) throw new ApiError('登录状态已变化，请重新登录')
    if (!result.token || result.tokenType !== 'Bearer' || !result.user?.enabled) throw new ApiError('登录响应无效')
    revision.value++
    token.value = result.token
    user.value = result.user
    saveToken(result.token)
    return result.user
  }
  function refreshProfile(): Promise<UserVO> {
    if (!token.value) return Promise.reject(new ApiError('请先登录', 401, 40102))
    const expected = revision.value
    if (pending?.revision === expected) return pending.promise
    const promise = authApi.me().then((profile) => {
      if (revision.value !== expected || !token.value) throw new ApiError('登录状态已变化', 401, 40102)
      user.value = profile
      return profile
    }).finally(() => {
      if (pending?.revision === expected) pending = null
    })
    pending = { revision: expected, promise }
    return promise
  }
  return { token, user, authenticated, snapshot, logout, invalidate, signIn, refreshProfile }
})
