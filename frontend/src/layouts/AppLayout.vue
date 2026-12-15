<script setup lang="ts">
import { computed } from 'vue'
import { visibleMenu } from '../utils/menu'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { roleLabels } from '../types/auth'
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const menu = computed(() => visibleMenu(auth.user?.role))
const groups = computed(() => (['工作空间', '快递业务', '基础数据'] as const).map(title => ({ title, items: menu.value.filter(item => item.group === title) })).filter(group => group.items.length))
async function logout() {
  auth.logout()
  await router.replace({ name: 'login' })
}
</script>

<template>
  <div class="workspace">
    <aside class="sidebar">
      <RouterLink class="sidebar-brand" to="/"><span class="brand-mark small">CEMS</span><span>校园快递</span></RouterLink>
      <div v-for="group in groups" :key="group.title" class="menu-group">
        <div class="menu-label">{{ group.title }}</div>
        <nav :aria-label="group.title">
          <RouterLink v-for="item in group.items" :key="item.path" :to="item.path" exact-active-class="active" :class="{ active: (item.path === '/receive-orders' && route.name === 'receive-detail') || (item.path === '/send-orders' && route.name === 'send-detail') || (item.path === '/exception-orders' && route.name === 'exception-detail') }">{{ item.title }}</RouterLink>
        </nav>
      </div>
      <div class="sidebar-note">CEMS · 校园快递管理</div>
    </aside>
    <div class="workspace-main">
      <header class="topbar">
        <div class="breadcrumb">校园快递 / {{ route.meta.title }}</div>
        <div v-if="auth.user" class="account"><span class="account-role">{{ roleLabels[auth.user.role] }}</span><span>{{ auth.user.displayName }}</span><el-button size="small" @click="logout">退出登录</el-button></div>
      </header>
      <main class="page-content"><RouterView :key="route.path" /></main>
    </div>
  </div>
</template>
