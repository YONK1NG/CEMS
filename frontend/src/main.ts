import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus, { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/main.css'
import App from './App.vue'
import { createCemsRouter } from './router'
import { useAuthStore } from './stores/auth'
import { configureHttpAuth } from './api/http'
import { safeRedirect } from './utils/access'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)
const auth = useAuthStore(pinia)
const router = createCemsRouter(pinia)
configureHttpAuth({
  snapshot: auth.snapshot,
  invalidate: (revision) => {
    if (!auth.invalidate(revision)) return
    ElMessage.warning('登录已失效或账号已停用，请重新登录。')
    const current = router.currentRoute.value
    // During navigation the guard itself redirects; otherwise leave the protected page.
    if (!current.meta.public && current.matched.length) {
      void router.replace({ name: 'login', query: { redirect: safeRedirect(current.fullPath) } })
    }
  },
})
app.use(ElementPlus)
app.use(router)
app.mount('#app')
