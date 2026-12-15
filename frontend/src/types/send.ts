export const sendLabels = { PENDING:'待受理', ACCEPTED:'已受理', VERIFIED:'已核验', COLLECTED:'已揽收', DISPATCHED:'已寄出', CANCELLED:'已取消', REJECTED:'已拒收' } as const
export type SendStatus = keyof typeof sendLabels
export interface SendCreateDTO { companyId:string; senderName:string; senderPhone:string; senderAddress:string; recipientName:string; recipientPhone:string; recipientAddress:string; itemDescription:string }
export interface SendSummaryVO { id:string; studentId:string; companyId:string; companyName:string; status:SendStatus; trackingNo:string|null; createdAt:string; dispatchedAt:string|null }
export interface SendDetailVO extends SendSummaryVO, SendCreateDTO { weightKg:string|null; fee:string|null }
export interface SendProgressVO { status:SendStatus; occurredAt:string }
export interface SendActionVO extends SendProgressVO { id:string }
export interface SendRecordVO { id:string; action:string; actorId:string; occurredAt:string; remark:string; physicalReceived:boolean|null; parcelReturned:boolean|null }
export interface SendParams { page:number; size:number; status?:SendStatus; companyId?:string; studentId?:string; trackingNo?:string; from?:string; to?:string }
export type SendOperation = 'accept'|'verify'|'collect'|'dispatch'|'cancel'|'reject'
export const sendOperationLabels:Record<SendOperation,string> = { accept:'受理',verify:'核验重量及费用',collect:'揽收',dispatch:'寄出',cancel:'取消申请',reject:'拒收' }
