import type { UserRole } from '../types/auth'
import type { ReceiveDetailVO, ExceptionType } from '../types/receive'
import type { ExceptionVO, ExceptionOperation, ExceptionStatus, ExceptionParams } from '../types/exception'
export const emptyExceptionFilters = () => ({status:'' as ExceptionStatus|'',type:'' as ExceptionType|'',receiveOrderId:'',studentId:'',from:'',to:''})
export function exceptionQuery(page:number,size:number,f:ReturnType<typeof emptyExceptionFilters>,role:UserRole):ExceptionParams {return {page,size,status:f.status||undefined,type:f.type||undefined,receiveOrderId:f.receiveOrderId.trim()||undefined,studentId:role==='STUDENT'?undefined:f.studentId.trim()||undefined,from:f.from||undefined,to:f.to||undefined}}
export function canRegister(type:ExceptionType,parent:ReceiveDetailVO):boolean { return !parent.activeExceptionTypes.includes(type) && (type==='ADDRESS_ERROR'?['IN_STOCK','NOTIFIED'].includes(parent.status):parent.status==='NOTIFIED'&&parent.overdue) }
export function exceptionOperations(role:UserRole|undefined,row:ExceptionVO,parent:ReceiveDetailVO|null):ExceptionOperation[] {
  if(row.status==='OPEN'&&role==='STAFF')return ['start']
  if(row.status!=='PROCESSING'||!parent)return []
  if(row.type==='ADDRESS_ERROR'&&role==='ADMIN'&&['IN_STOCK','NOTIFIED'].includes(parent.status))return ['resolve-address']
  if(row.type==='OVERDUE'&&role==='STAFF'&&parent.status==='NOTIFIED'&&!parent.activeExceptionTypes.includes('ADDRESS_ERROR'))return ['remind']
  return []
}
