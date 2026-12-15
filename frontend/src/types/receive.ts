export type ReceiveStatus = 'IN_STOCK' | 'NOTIFIED' | 'PICKED_UP' | 'SIGNED' | 'ARCHIVED'
export type ExceptionType = 'ADDRESS_ERROR' | 'OVERDUE'
export type NotificationKind = 'FIRST' | 'OVERDUE_REMINDER' | 'ADDRESS_UPDATED'
export interface ReceiveSummaryVO {
  id: string; companyId: string; companyName: string; trackingNo: string
  studentId: string; studentName: string; shelfId: string; shelfCode: string; shelfName: string
  status: ReceiveStatus; createdAt: string; firstNotifiedAt: string | null; overdue: boolean
}
export interface ReceiveDetailVO extends ReceiveSummaryVO {
  address: string; companyEnabled: boolean; pickedUpAt: string | null; signedAt: string | null
  archivedAt: string | null; activeExceptionTypes: ExceptionType[]
}
export interface ReceiveCreateDTO { companyId: string; trackingNo: string; studentId: string; address: string; shelfId: string }
export interface ReceiveActionVO { id: string; status: ReceiveStatus; occurredAt: string }
export interface ReceiveProgressVO { status: ReceiveStatus; occurredAt: string }
export interface PickupCodeVO { receiveOrderId: string; pickupCode: string }
export interface ActionDTO { remark?: string }
export interface PickupDTO extends ActionDTO { pickupCode: string }
export interface NotificationVO { id: string; receiveOrderId: string; kind: NotificationKind; title: string; content: string; createdAt: string; readAt: string | null }
export interface ReadVO { id: string; readAt: string }
export interface ReceiveParams {
  page: number; size: number; status?: ReceiveStatus; companyId?: string; studentId?: string
  trackingNo?: string; overdue?: boolean; from?: string; to?: string
}
export const receiveLabels: Record<ReceiveStatus, string> = { IN_STOCK: '已入库', NOTIFIED: '已通知', PICKED_UP: '已取件', SIGNED: '已签收', ARCHIVED: '已归档' }
export const notificationLabels: Record<NotificationKind, string> = { FIRST: '首次通知', OVERDUE_REMINDER: '超期提醒', ADDRESS_UPDATED: '地址已修正' }
export const exceptionLabels: Record<ExceptionType, string> = { ADDRESS_ERROR: '地址异常', OVERDUE: '超期未取' }
