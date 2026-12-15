import { describe,expect,it } from 'vitest'
import { emptySend,validSend,validWeight,validFee,validReject,sendOperations,emptySendFilters,sendQuery,validPhone } from '../src/utils/send'
import { canRegister,exceptionOperations,emptyExceptionFilters,exceptionQuery } from '../src/utils/exception'
import type { ReceiveDetailVO } from '../src/types/receive'
import type { ExceptionVO } from '../src/types/exception'
const parent:ReceiveDetailVO={id:'1',companyId:'1',companyName:'公司',trackingNo:'A1',studentId:'1',studentName:'学生',shelfId:'1',shelfCode:'A1',shelfName:'货架',status:'NOTIFIED',createdAt:'',firstNotifiedAt:'',overdue:true,address:'地址',companyEnabled:true,pickedUpAt:null,signedAt:null,archivedAt:null,activeExceptionTypes:[]}
const ex:ExceptionVO={id:'1',receiveOrderId:'1',type:'OVERDUE',status:'PROCESSING',openedAt:'',resolvedAt:null,resultSummary:null}
describe('send',()=>{
 it('weight precision and limits',()=>{expect(validWeight('0.001')).toBe(true);expect(validWeight('9999999.999')).toBe(true);expect(validWeight('0.000')).toBe(false);expect(validWeight('10000000.000')).toBe(false);expect(validWeight('1.2')).toBe(false)})
 it('fee precision and limits',()=>{expect(validFee('0.00')).toBe(true);expect(validFee('99999999.99')).toBe(true);expect(validFee('-1.00')).toBe(false);expect(validFee('1.000')).toBe(false)})
 it('phone and required fields',()=>{expect(validPhone('+86 123-456')).toBe(true);expect(validPhone('abc')).toBe(false);expect(validSend(emptySend())).toBe(false)})
 it('valid submission',()=>expect(validSend({companyId:'1',senderName:'甲',senderPhone:'123',senderAddress:'A',recipientName:'乙',recipientPhone:'456',recipientAddress:'B',itemDescription:'书'})).toBe(true))
 it('role and state gating',()=>{expect(sendOperations('STUDENT','PENDING')).toEqual(['cancel']);expect(sendOperations('STAFF','VERIFIED')).toEqual(['collect','reject']);expect(sendOperations('STAFF','COLLECTED')).toEqual(['dispatch']);expect(sendOperations('ADMIN','PENDING')).toEqual([]);expect(sendOperations('STUDENT','ACCEPTED')).toEqual([])})
 it('physical return constraints',()=>{expect(validReject('PENDING',false,false)).toBe(true);expect(validReject('VERIFIED',false,false)).toBe(false);expect(validReject('VERIFIED',true,true)).toBe(true);expect(validReject('ACCEPTED',true,false)).toBe(false);expect(validReject('COLLECTED',true,true)).toBe(false)})
 it('student query excludes owner',()=>{const f={...emptySendFilters(),studentId:'2'};expect(sendQuery(1,10,f,'STUDENT').studentId).toBeUndefined();expect(sendQuery(1,10,f,'STAFF').studentId).toBe('2')})
})
describe('exception',()=>{
 it('registration conditions',()=>{expect(canRegister('OVERDUE',parent)).toBe(true);expect(canRegister('OVERDUE',{...parent,overdue:false})).toBe(false);expect(canRegister('ADDRESS_ERROR',{...parent,status:'PICKED_UP'})).toBe(false)})
 it('allows different type and blocks duplicate',()=>{const p:ReceiveDetailVO={...parent,activeExceptionTypes:['ADDRESS_ERROR']};expect(canRegister('OVERDUE',p)).toBe(true);expect(canRegister('ADDRESS_ERROR',p)).toBe(false)})
 it('reminder blocked by address exception',()=>{expect(exceptionOperations('STAFF',ex,parent)).toEqual(['remind']);expect(exceptionOperations('STAFF',ex,{...parent,activeExceptionTypes:['ADDRESS_ERROR']})).toEqual([])})
 it('admin only address resolution',()=>{const row:ExceptionVO={...ex,type:'ADDRESS_ERROR'};expect(exceptionOperations('ADMIN',row,parent)).toEqual(['resolve-address']);expect(exceptionOperations('STAFF',row,parent)).toEqual([]);expect(exceptionOperations('STUDENT',row,parent)).toEqual([])})
 it('only staff starts open exception',()=>{expect(exceptionOperations('STAFF',{...ex,status:'OPEN'},null)).toEqual(['start']);expect(exceptionOperations('ADMIN',{...ex,status:'OPEN'},parent)).toEqual([]);expect(exceptionOperations('STAFF',{...ex,status:'RESOLVED'},parent)).toEqual([])})
 it('student query excludes owner',()=>{const f={...emptyExceptionFilters(),studentId:'2',receiveOrderId:'1'};expect(exceptionQuery(1,10,f,'STUDENT').studentId).toBeUndefined();expect(exceptionQuery(1,10,f,'ADMIN').studentId).toBe('2');expect(exceptionQuery(1,10,f,'ADMIN').receiveOrderId).toBe('1')})
})
