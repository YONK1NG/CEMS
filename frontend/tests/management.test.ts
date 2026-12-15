import { describe, expect, it } from 'vitest'
import { enabledValue, masterQuery, userQuery, validMasterCode, lastPage } from '../src/utils/management'
import { visibleMenu } from '../src/utils/menu'
describe('management', () => {
  it('preserves false filters', () => expect(enabledValue('false')).toBe(false))
  it('omits enabled for non-admin', () => expect(masterQuery(1, 10, ' SF ', 'false', 'STAFF')).toEqual({ page: 1, size: 10, code: 'SF', enabled: undefined }))
  it('includes admin enabled filter', () => expect(masterQuery(1, 10, '', 'false', 'ADMIN').enabled).toBe(false))
  it('omits blank user filters', () => expect(userQuery(1, 10, ' ', '', '')).toEqual({ page: 1, size: 10, username: undefined, role: undefined, enabled: undefined }))
  it('validates immutable master code', () => { expect(validMasterCode('A_1-2')).toBe(true); expect(validMasterCode('abc')).toBe(false); expect(validMasterCode('A'.repeat(33))).toBe(false) })
  it('clamps empty pagination', () => { expect(lastPage(0, 10)).toBe(1); expect(lastPage(21, 10)).toBe(3) })
  it('limits student menus', () => expect(visibleMenu('STUDENT').map(x => x.path)).toEqual(['/', '/profile', '/receive-orders', '/send-orders', '/exception-orders', '/notifications', '/companies']))
  it('limits staff menus', () => expect(visibleMenu('STAFF').map(x => x.path)).toEqual(['/', '/audit', '/profile', '/receive-orders', '/send-orders', '/exception-orders', '/student-lookup', '/companies', '/shelves']))
  it('limits admin menus', () => expect(visibleMenu('ADMIN').map(x => x.path)).toEqual(['/', '/audit', '/profile', '/receive-orders', '/send-orders', '/exception-orders', '/users', '/companies', '/shelves']))
})
