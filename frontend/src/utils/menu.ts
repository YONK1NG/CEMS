import type { UserRole } from '../types/auth'
export interface MenuItem { path: string; title: string; roles: UserRole[]; group: '工作空间' | '基础数据' | '快递业务' }
export const menuItems: MenuItem[] = [
  { path: '/', title: '工作台', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '工作空间' },
  { path: '/audit', title: '业务审计', roles: ['STAFF', 'ADMIN'], group: '工作空间' },
  { path: '/profile', title: '个人资料', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '工作空间' },
  { path: '/receive-orders', title: '收件管理', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '快递业务' },
  { path: '/send-orders', title: '寄件管理', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '快递业务' },
  { path: '/exception-orders', title: '异常处理', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '快递业务' },
  { path: '/notifications', title: '站内消息', roles: ['STUDENT'], group: '快递业务' },
  { path: '/users', title: '用户管理', roles: ['ADMIN'], group: '基础数据' },
  { path: '/student-lookup', title: '学生查询', roles: ['STAFF'], group: '基础数据' },
  { path: '/companies', title: '快递公司', roles: ['STUDENT', 'STAFF', 'ADMIN'], group: '基础数据' },
  { path: '/shelves', title: '货架管理', roles: ['STAFF', 'ADMIN'], group: '基础数据' },
]
export function visibleMenu(role: UserRole | undefined): MenuItem[] {
  return role ? menuItems.filter(item => item.roles.includes(role)) : []
}
