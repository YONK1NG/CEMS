import { describe, expect, it } from 'vitest'
import { emptyReceiveFilters, receiveQuery, validId, validTracking, validPickup, validRange, validText, receiveOperations, pickupFailure } from '../src/utils/receive'
import { ApiError } from '../src/api/contract'
import { visibleMenu } from '../src/utils/menu'
describe('receive UI policies', () => {
  it('keeps Long IDs as strings', () => { expect(validId('9223372036854775807')).toBe(true); expect(validId('9223372036854775808')).toBe(false); expect(validId('01')).toBe(false) })
  it('validates tracking numbers', () => { expect(validTracking(' Ab-09_ ')).toBe(true); expect(validTracking('a b')).toBe(false) })
  it('keeps leading zero in pickup code', () => { expect(validPickup('001234')).toBe(true); expect(validPickup('1234')).toBe(false); expect(validPickup(' 001234')).toBe(false) })
  it('validates real calendar ranges', () => { expect(validRange('2024-02-29','2024-03-01')).toBe(true); expect(validRange('2026-02-29','2026-03-01')).toBe(false); expect(validRange('2026-01-01','')).toBe(false); expect(validRange('','')).toBe(true) })
  it('validates code-point length', () => { expect(validText('🚚',1)).toBe(true); expect(validText(' ',255)).toBe(false); expect(validText('中'.repeat(256),255)).toBe(false) })
  it('omits student filter for students and preserves false', () => { const f={...emptyReceiveFilters(),studentId:'12',overdue:'false' as const}; expect(receiveQuery(1,10,f,'STUDENT').studentId).toBeUndefined(); expect(receiveQuery(1,10,f,'STAFF').studentId).toBe('12'); expect(receiveQuery(1,10,f,'STUDENT').overdue).toBe(false) })
  it('blocks staff notify/pickup during address exception', () => { expect(receiveOperations('STAFF',{status:'IN_STOCK',activeExceptionTypes:['ADDRESS_ERROR']})).toEqual([]); expect(receiveOperations('STAFF',{status:'NOTIFIED',activeExceptionTypes:['ADDRESS_ERROR']})).toEqual([]) })
  it('permits correct staff action at each state', () => { expect(receiveOperations('STAFF',{status:'IN_STOCK',activeExceptionTypes:[]})).toEqual(['notify']); expect(receiveOperations('STAFF',{status:'NOTIFIED',activeExceptionTypes:['OVERDUE']})).toEqual(['pickup']) })
  it('exposes code only to student at notified stage, even with address exception', () => { expect(receiveOperations('STUDENT',{status:'NOTIFIED',activeExceptionTypes:['ADDRESS_ERROR']})).toEqual(['code']); expect(receiveOperations('ADMIN',{status:'NOTIFIED',activeExceptionTypes:[]})).toEqual([]) })
  it('assigns signing to student and archiving to admin', () => { expect(receiveOperations('STUDENT',{status:'PICKED_UP',activeExceptionTypes:[]})).toEqual(['sign']); expect(receiveOperations('ADMIN',{status:'SIGNED',activeExceptionTypes:[]})).toEqual(['archive']); expect(receiveOperations('STAFF',{status:'SIGNED',activeExceptionTypes:[]})).toEqual([]) })
  it('retains wrong-code remaining attempts from backend', () => expect(pickupFailure(new ApiError('取件码错误',422,42201,{remainingAttempts:2})).message).toContain('剩余 2 次'))
  it('retains lock time and remaining seconds', () => { const until='2026-12-06T12:10:00.000+08:00'; const result=pickupFailure(new ApiError('已锁定',429,42901,{lockedUntil:until,remainingSeconds:600},'600')); expect(result.lockedUntil).toBe(until); expect(result.message).toContain('600 秒') })
  it('shows notification route only to student', () => { expect(visibleMenu('STUDENT').some(x=>x.path==='/notifications')).toBe(true); expect(visibleMenu('STAFF').some(x=>x.path==='/notifications')).toBe(false); expect(visibleMenu('ADMIN').some(x=>x.path==='/notifications')).toBe(false) })
})
