import { describe, expect, it } from 'vitest'
import { validUsername, validPassword, validDisplayName } from '../src/utils/validation'
import { hasRole, safeRedirect } from '../src/utils/access'
import { ApiError, errorMessage, invalidatesSession, isResult } from '../src/api/contract'
import { isPublicRequest } from '../src/api/http'

describe('auth form validation', () => {
  it('validates ASCII usernames after trimming', () => {
    expect(validUsername(' demo_student01 ')).toBe(true)
    expect(validUsername('Abc')).toBe(false)
    expect(validUsername('ab')).toBe(false)
    expect(validUsername('a'.repeat(41))).toBe(false)
  })
  it('preserves password whitespace and uses UTF-8 byte limits', () => {
    expect(validPassword(' 123456 ')).toBe(true)
    expect(validPassword('密'.repeat(24))).toBe(true)
    expect(validPassword('密'.repeat(25))).toBe(false)
    expect(validPassword('1234567')).toBe(false)
    expect(validPassword('12345678\ud800')).toBe(false)
  })
  it('counts Unicode code points in display names', () => {
    expect(validDisplayName('😀'.repeat(64))).toBe(true)
    expect(validDisplayName('😀'.repeat(65))).toBe(false)
    expect(validDisplayName('  ')).toBe(false)
  })
})

describe('route and protocol rules', () => {
  it('restricts role membership', () => {
    expect(hasRole('STAFF', ['STAFF', 'ADMIN'])).toBe(true)
    expect(hasRole('STUDENT', ['ADMIN'])).toBe(false)
    expect(hasRole(null, ['STUDENT'])).toBe(false)
  })
  it('allows only safe local redirects', () => {
    expect(safeRedirect('/profile?x=1')).toBe('/profile?x=1')
    for (const x of ['https://example.com', '//example.com', '/\\example.com', '/%2fexample.com', '/login', '/register', '/unavailable']) expect(safeRedirect(x)).toBe('/')
  })
  it('invalidates only invalid token or disabled account', () => {
    expect(invalidatesSession(40102)).toBe(true)
    expect(invalidatesSession(40302)).toBe(true)
    expect(invalidatesSession(40301)).toBe(false)
    expect(invalidatesSession(40101)).toBe(false)
  })
  it('checks response envelope and preserves pickup failure fields', () => {
    expect(isResult({ code: 200, message: 'success', data: null })).toBe(true)
    expect(isResult({ code: 200, message: 'success' })).toBe(false)
    const error = new ApiError('暂时锁定', 429, 42901, { remainingSeconds: 600 }, '600')
    expect(error.retryAfter).toBe('600')
    expect(error.data).toEqual({ remainingSeconds: 600 })
    expect(errorMessage(error)).toBe('暂时锁定')
  })
  it('uses an exact public endpoint allowlist', () => {
    expect(isPublicRequest('POST', '/auth/login')).toBe(true)
    expect(isPublicRequest('POST', '/auth/register')).toBe(true)
    expect(isPublicRequest('GET', '/health')).toBe(true)
    expect(isPublicRequest('GET', '/auth/me')).toBe(false)
    expect(isPublicRequest('GET', '/auth/login')).toBe(false)
    expect(isPublicRequest('POST', '/auth/login/extra')).toBe(false)
  })
})
