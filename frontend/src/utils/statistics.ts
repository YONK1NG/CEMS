import type { UserRole } from '../types/auth'
import type { BusinessType, StatisticsRange, StatusCount } from '../types/statistics'
import { receiveLabels } from '../types/receive'
import { sendLabels } from '../types/send'
import { exceptionStatusLabels } from '../types/exception'
import { validId, validRange } from './receive'
export const canViewOperations = (role: UserRole | null | undefined) => role === 'STAFF' || role === 'ADMIN'
// Shanghai is UTC+08:00 year-round. UTC calendar arithmetic prevents host timezone drift.
export function recentRange(now = new Date(), days = 30): StatisticsRange {
  const business = new Date(now.getTime() + 8 * 3600000)
  const midnight = Date.UTC(business.getUTCFullYear(), business.getUTCMonth(), business.getUTCDate())
  const format = (time: number) => new Date(time).toISOString().slice(0, 10)
  return { from: format(midnight - (days - 1) * 86400000), to: format(midnight + 86400000) }
}
export const validStatisticsRange = (from: string, to: string) => Boolean(from && to && validRange(from, to))
export function validBusinessType(type: unknown): type is BusinessType { return type === 'RECEIVE' || type === 'SEND' || type === 'EXCEPTION' }
export const validAuditTarget = (type: unknown, id: unknown): boolean => validBusinessType(type) && typeof id === 'string' && validId(id)
export function auditDetailRoute(type: BusinessType, id: string) {
  const names = { RECEIVE: 'receive-detail', SEND: 'send-detail', EXCEPTION: 'exception-detail' } as const
  return { name: names[type], params: { id } }
}
export function auditStatusLabel(type: BusinessType, status: string | null): string {
  if (status === null) return '—（创建）'
  const labels: Record<string, string> = type === 'RECEIVE' ? receiveLabels : type === 'SEND' ? sendLabels : exceptionStatusLabels
  return Object.prototype.hasOwnProperty.call(labels, status) ? `${labels[status]} (${status})` : status
}
export function distributionBars<S extends string>(rows: readonly StatusCount<S>[], labels: Record<S, string>) {
  const max = Math.max(0, ...rows.map(row => row.count))
  return rows.map(row => ({ ...row, label: labels[row.status] ?? row.status, width: max > 0 ? row.count / max * 100 : 0 }))
}
