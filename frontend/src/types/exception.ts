import type { ExceptionType } from './receive'
export const exceptionStatusLabels = { OPEN:'待处理', PROCESSING:'处理中', RESOLVED:'已结案' } as const
export type ExceptionStatus = keyof typeof exceptionStatusLabels
export interface ExceptionVO { id:string; receiveOrderId:string; type:ExceptionType; status:ExceptionStatus; openedAt:string; resolvedAt:string|null; resultSummary:string|null }
export interface ExceptionCreateDTO { receiveOrderId:string; type:ExceptionType; reason:string }
export interface AddressResolveDTO { newAddress:string; resultSummary:string; remark:string }
export interface ExceptionProgressVO { status:ExceptionStatus; occurredAt:string }
export interface ExceptionActionVO extends ExceptionProgressVO { id:string }
export interface ExceptionRecordVO { id:string; action:string; actorId:string; occurredAt:string; remark:string; oldAddress:string|null; newAddress:string|null; notificationId:string|null }
export interface ExceptionParams { page:number; size:number; receiveOrderId?:string; type?:ExceptionType; status?:ExceptionStatus; studentId?:string; from?:string; to?:string }
export type ExceptionOperation = 'start'|'remind'|'resolve-address'
export const exceptionOperationLabels:Record<ExceptionOperation,string> = { start:'开始处理',remind:'发送超期提醒','resolve-address':'修正地址并结案' }
