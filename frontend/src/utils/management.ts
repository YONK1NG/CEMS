import type { UserRole } from '../types/auth'
export type EnabledFilter = '' | 'true' | 'false'
export function enabledValue(value: EnabledFilter): boolean | undefined {
  return value === '' ? undefined : value === 'true'
}
export function validMasterCode(value: string): boolean {
  return /^[A-Z0-9_-]{1,32}$/.test(value.trim())
}
export function masterQuery(page: number, size: number, code: string, enabled: EnabledFilter, role: UserRole) {
  return { page, size, code: code.trim() || undefined, enabled: role === 'ADMIN' ? enabledValue(enabled) : undefined }
}
export function userQuery(page: number, size: number, username: string, role: UserRole | '', enabled: EnabledFilter) {
  return { page, size, username: username.trim() || undefined, role: role || undefined, enabled: enabledValue(enabled) }
}
export function lastPage(total: number, size: number): number {
  return Math.max(1, Math.ceil(total / size))
}
