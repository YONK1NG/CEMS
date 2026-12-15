import type { UserRole } from '../types/auth'
import type { ReceiveStatus, ReceiveParams, ReceiveDetailVO } from '../types/receive'
import { ApiError, errorMessage } from '../api/contract'
export interface ReceiveFilters { status: ReceiveStatus | ''; companyId: string; studentId: string; trackingNo: string; overdue: '' | 'true' | 'false'; from: string; to: string }
export const emptyReceiveFilters = (): ReceiveFilters => ({ status: '', companyId: '', studentId: '', trackingNo: '', overdue: '', from: '', to: '' })
export const validId = (id: string) => /^[1-9][0-9]{0,18}$/.test(id) && BigInt(id) <= 9223372036854775807n
export const validTracking = (value: string) => /^[A-Za-z0-9_-]{1,64}$/.test(value.trim())
export const validPickup = (value: string) => /^[0-9]{6}$/.test(value)
export function validText(value: string, max: number): boolean {
  const text = value.trim()
  return [...text].length >= 1 && [...text].length <= max && ![...text].some(c => { const n = c.codePointAt(0)!; return n >= 0xd800 && n <= 0xdfff })
}
export function validDate(value: string): boolean {
  if (!/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/.test(value) || value.startsWith('0000')) return false
  const date = new Date(`${value}T00:00:00Z`)
  return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value
}
export function validRange(from: string, to: string): boolean { return (!from && !to) || (validDate(from) && validDate(to) && from < to) }
export function receiveQuery(page: number, size: number, f: ReceiveFilters, role: UserRole): ReceiveParams {
  return { page, size, status: f.status || undefined, companyId: f.companyId.trim() || undefined,
    studentId: role === 'STUDENT' ? undefined : f.studentId.trim() || undefined,
    trackingNo: f.trackingNo.trim() || undefined, overdue: f.overdue === '' ? undefined : f.overdue === 'true',
    from: f.from || undefined, to: f.to || undefined }
}
export type ReceiveOperation = 'notify' | 'pickup' | 'sign' | 'archive' | 'code'
export function receiveOperations(role: UserRole | undefined, row: Pick<ReceiveDetailVO, 'status' | 'activeExceptionTypes'>): ReceiveOperation[] {
  const blocked = row.activeExceptionTypes.includes('ADDRESS_ERROR')
  if (role === 'STAFF' && !blocked) {
    if (row.status === 'IN_STOCK') return ['notify']
    if (row.status === 'NOTIFIED') return ['pickup']
  }
  if (role === 'STUDENT' && row.status === 'NOTIFIED') return ['code']
  if (role === 'STUDENT' && row.status === 'PICKED_UP') return ['sign']
  if (role === 'ADMIN' && row.status === 'SIGNED') return ['archive']
  return []
}
export interface PickupFailure { message: string; lockedUntil: string | null }
export function pickupFailure(error: unknown): PickupFailure {
  const message = errorMessage(error)
  if (!(error instanceof ApiError) || !error.data || typeof error.data !== 'object') return { message, lockedUntil: null }
  const data = error.data as Record<string, unknown>
  if (error.code === 42201 && typeof data.remainingAttempts === 'number') return { message: `${message}；剩余 ${data.remainingAttempts} 次。`, lockedUntil: null }
  if (error.code === 42901 && typeof data.lockedUntil === 'string') return { message: `${message}；锁定至 ${data.lockedUntil}${typeof data.remainingSeconds === 'number' ? `（响应时剩余 ${data.remainingSeconds} 秒）` : ''}。`, lockedUntil: data.lockedUntil }
  return { message, lockedUntil: null }
}
