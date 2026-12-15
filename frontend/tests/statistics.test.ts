import { describe, expect, it } from 'vitest'
import { canViewOperations, recentRange, validStatisticsRange, validAuditTarget, auditDetailRoute, auditStatusLabel, distributionBars } from '../src/utils/statistics'
import { receiveLabels } from '../src/types/receive'
import { visibleMenu } from '../src/utils/menu'
describe('statistics and audit', () => {
  it('limits operations to staff and admin', () => { expect(canViewOperations('STAFF')).toBe(true); expect(canViewOperations('ADMIN')).toBe(true); expect(canViewOperations('STUDENT')).toBe(false); expect(canViewOperations(null)).toBe(false) })
  it('uses Shanghai date at midnight rather than host timezone', () => { expect(recentRange(new Date('2026-12-05T16:00:00Z'))).toEqual({from:'2026-11-07',to:'2026-12-07'}); expect(recentRange(new Date('2026-12-05T15:59:59Z'),1)).toEqual({from:'2026-12-05',to:'2026-12-06'}) })
  it('handles leap-day calendar arithmetic', () => expect(recentRange(new Date('2024-02-29T00:00:00Z'),2)).toEqual({from:'2024-02-28',to:'2024-03-01'}))
  it('requires both valid ordered dates', () => { expect(validStatisticsRange('','')).toBe(false); expect(validStatisticsRange('2026-02-30','2026-03-01')).toBe(false); expect(validStatisticsRange('2026-03-01','2026-03-01')).toBe(false); expect(validStatisticsRange('2026-03-01','2026-03-02')).toBe(true) })
  it('validates exact audit type and Long ID without Number coercion', () => { expect(validAuditTarget('RECEIVE','9223372036854775807')).toBe(true); expect(validAuditTarget('SEND','9223372036854775808')).toBe(false); expect(validAuditTarget('EXCEPTION','01')).toBe(false); expect(validAuditTarget('receive','1')).toBe(false); expect(validAuditTarget('RECEIVE',1)).toBe(false); expect(validAuditTarget('RECEIVE/../SEND','1')).toBe(false) })
  it('links to correct original detail routes', () => { expect(auditDetailRoute('RECEIVE','1')).toEqual({name:'receive-detail',params:{id:'1'}}); expect(auditDetailRoute('SEND','2').name).toBe('send-detail'); expect(auditDetailRoute('EXCEPTION','3').name).toBe('exception-detail') })
  it('preserves null and raw status values', () => { expect(auditStatusLabel('RECEIVE',null)).toBe('—（创建）'); expect(auditStatusLabel('SEND','VERIFIED')).toBe('已核验 (VERIFIED)'); expect(auditStatusLabel('EXCEPTION','RESOLVED')).toBe('已结案 (RESOLVED)'); expect(auditStatusLabel('SEND','UNKNOWN')).toBe('UNKNOWN'); expect(auditStatusLabel('SEND','toString')).toBe('toString') })
  it('renders zero distributions without division by zero', () => expect(distributionBars([{status:'IN_STOCK',count:0}], receiveLabels)[0].width).toBe(0))
  it('scales bars against maximum while preserving counts', () => expect(distributionBars([{status:'IN_STOCK',count:2},{status:'NOTIFIED',count:8}],receiveLabels).map(x=>[x.count,x.width])).toEqual([[2,25],[8,100]]))
  it('exposes audit menu to privileged roles only', () => { expect(visibleMenu('STUDENT').some(x=>x.path==='/audit')).toBe(false); expect(visibleMenu('STAFF').some(x=>x.path==='/audit')).toBe(true); expect(visibleMenu('ADMIN').some(x=>x.path==='/audit')).toBe(true) })
})
