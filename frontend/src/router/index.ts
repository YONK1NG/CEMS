import { createRouter, createWebHistory } from 'vue-router'
import type { Pinia } from 'pinia'
import type { UserRole } from '../types/auth'
import { useAuthStore } from '../stores/auth'
import { ApiError, invalidatesSession } from '../api/contract'
import { hasRole, safeRedirect } from '../utils/access'

declare module 'vue-router' {
  interface RouteMeta {
    public?: boolean
    roles?: UserRole[]
    title?: string
  }
}

export function createCemsRouter(pinia: Pinia) {
  const router = createRouter({
    history: createWebHistory(),
    routes: [
      { path: '/login', name: 'login', component: () => import('../views/auth/LoginView.vue'), meta: { public: true, title: '登录' } },
      { path: '/register', name: 'register', component: () => import('../views/auth/RegisterView.vue'), meta: { public: true, title: '注册' } },
      { path: '/unavailable', name: 'unavailable', component: () => import('../views/errors/UnavailableView.vue'), meta: { public: true, title: '服务暂不可用' } },
      { path: '/', component: () => import('../layouts/AppLayout.vue'), children: [
        { path: '', name: 'home', component: () => import('../views/HomeView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '工作台' } },
        { path: 'profile', name: 'profile', component: () => import('../views/auth/ProfileView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '个人资料' } },
        { path: 'users', name: 'users', component: () => import('../views/management/UsersView.vue'), meta: { roles: ['ADMIN'], title: '用户管理' } },
        { path: 'student-lookup', name: 'student-lookup', component: () => import('../views/management/StudentLookupView.vue'), meta: { roles: ['STAFF'], title: '学生查询' } },
        { path: 'companies', name: 'companies', component: () => import('../views/management/MasterView.vue'), props: { kind: 'companies' }, meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '快递公司' } },
        { path: 'shelves', name: 'shelves', component: () => import('../views/management/MasterView.vue'), props: { kind: 'shelves' }, meta: { roles: ['STAFF', 'ADMIN'], title: '货架管理' } },
        { path: 'receive-orders', name: 'receive-orders', component: () => import('../views/receive/ReceiveListView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '收件管理' } },
        { path: 'receive-orders/:id', name: 'receive-detail', component: () => import('../views/receive/ReceiveDetailView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '收件详情' } },
        { path: 'send-orders', name: 'send-orders', component: () => import('../views/send/SendListView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '寄件管理' } },
        { path: 'send-orders/:id', name: 'send-detail', component: () => import('../views/send/SendDetailView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '寄件详情' } },
        { path: 'exception-orders', name: 'exception-orders', component: () => import('../views/exception/ExceptionListView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '异常处理' } },
        { path: 'exception-orders/:id', name: 'exception-detail', component: () => import('../views/exception/ExceptionDetailView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '异常详情' } },
        { path: 'notifications', name: 'notifications', component: () => import('../views/receive/NotificationsView.vue'), meta: { roles: ['STUDENT'], title: '站内消息' } },
        { path: 'audit', name: 'audit', component: () => import('../views/statistics/AuditView.vue'), meta: { roles: ['STAFF', 'ADMIN'], title: '业务审计' } },
        { path: 'forbidden', name: 'forbidden', component: () => import('../views/errors/ForbiddenView.vue'), meta: { roles: ['STUDENT', 'STAFF', 'ADMIN'], title: '无权限' } },
      ] },
      { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/errors/NotFoundView.vue'), meta: { public: true, title: '页面不存在' } },
    ],
  })
  router.beforeEach(async (to) => {
    const auth = useAuthStore(pinia)
    if (to.meta.public) return true
    const login = { name: 'login', query: { redirect: safeRedirect(to.fullPath) } }
    if (!auth.token) return login
    const revision = auth.snapshot().revision
    try {
      const profile = await auth.refreshProfile()
      if (!hasRole(profile.role, to.meta.roles ?? [])) return { name: 'forbidden' }
      return true
    } catch (error) {
      if (error instanceof ApiError && invalidatesSession(error.code)) {
        auth.invalidate(revision)
        if (!auth.token) return login
      }
      if (!auth.token) return login
      return { name: 'unavailable', query: { redirect: safeRedirect(to.fullPath) } }
    }
  })
  router.afterEach((to) => { document.title = `${to.meta.title ?? '校园快递'} · CEMS` })
  return router
}
