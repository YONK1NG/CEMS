import type { UserRole } from '../types/auth'
import type { SendStatus, SendOperation, SendParams, SendCreateDTO } from '../types/send'
import { validId, validText } from './receive'
export const emptySend = ():SendCreateDTO => ({companyId:'',senderName:'',senderPhone:'',senderAddress:'',recipientName:'',recipientPhone:'',recipientAddress:'',itemDescription:''})
export const validPhone = (s:string) => /^[0-9+() -]{1,32}$/.test(s.trim())
export const validWeight = (s:string) => /^(?:0|[1-9][0-9]{0,6})\.[0-9]{3}$/.test(s.trim()) && s.trim()!=='0.000'
export const validFee = (s:string) => /^(?:0|[1-9][0-9]{0,7})\.[0-9]{2}$/.test(s.trim())
export function validSend(f:SendCreateDTO) { return validId(f.companyId) && validText(f.senderName,64) && validPhone(f.senderPhone) && validText(f.senderAddress,255) && validText(f.recipientName,64) && validPhone(f.recipientPhone) && validText(f.recipientAddress,255) && validText(f.itemDescription,255) }
export function sendOperations(role:UserRole|undefined,status:SendStatus):SendOperation[] {
  if(role==='STUDENT' && status==='PENDING') return ['cancel']
  if(role!=='STAFF') return []
  switch(status){case 'PENDING':return ['accept','reject'];case 'ACCEPTED':return ['verify','reject'];case 'VERIFIED':return ['collect','reject'];case 'COLLECTED':return ['dispatch'];default:return []}
}
export function validReject(status:SendStatus,received:boolean,returned:boolean) { return ['PENDING','ACCEPTED','VERIFIED'].includes(status) && received===returned && (status!=='VERIFIED'||received) }
export const emptySendFilters = () => ({status:'' as SendStatus|'', companyId:'',studentId:'',trackingNo:'',from:'',to:''})
export function sendQuery(page:number,size:number,f:ReturnType<typeof emptySendFilters>,role:UserRole):SendParams {return {page,size,status:f.status||undefined,companyId:f.companyId.trim()||undefined,studentId:role==='STUDENT'?undefined:f.studentId.trim()||undefined,trackingNo:f.trackingNo.trim()||undefined,from:f.from||undefined,to:f.to||undefined}}
