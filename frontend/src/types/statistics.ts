import type { ReceiveStatus } from './receive'
import type { SendStatus } from './send'
export interface StatisticsRange { from: string; to: string }
export interface StatisticsVO extends StatisticsRange {
  asOf: string; overdueThresholdHours: number; overdueCount: number; pendingSignatureCount: number
  receiveCount: number; sendApplicationCount: number; dispatchedCount: number; signedOrArchivedCount: number; signatureRate: string
}
export interface StatusCount<S extends string> { status: S; count: number }
export interface DistributionVO extends StatisticsRange { asOf: string; receive: StatusCount<ReceiveStatus>[]; send: StatusCount<SendStatus>[] }
export const businessLabels = { RECEIVE: '收件订单', SEND: '寄件订单', EXCEPTION: '异常工单' } as const
export type BusinessType = keyof typeof businessLabels
export interface AuditLogVO {
  id: string; businessType: BusinessType; businessId: string; fromStatus: string | null; toStatus: string
  action: string; actorId: string; occurredAt: string; remark: string
}
