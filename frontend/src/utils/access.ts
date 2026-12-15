import type { UserRole } from '../types/auth'
export function hasRole(role: UserRole | null | undefined, allowed: readonly UserRole[]): boolean {
  return role != null && allowed.includes(role)
}
// Only allow known local absolute paths, never protocol-relative / external URLs.
export function safeRedirect(value: unknown): string {
  if (typeof value !== 'string' || !value.startsWith('/') || value.startsWith('//') || /[\\\u0000-\u001f\u007f]/.test(value)) return '/'
  const path = value.split(/[?#]/)[0]
  if (!path || /^\/(login|register|unavailable|forbidden)(\/|$)/i.test(path)) return '/'
  // Reject encoded separators and percent escapes in the path, not the query.
  if (/%/.test(path)) return '/'
  return value
}
