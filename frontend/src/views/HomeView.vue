<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { health } from '../api/system'
import { roleLabels } from '../types/auth'
import { canViewOperations } from '../utils/statistics'
import DashboardView from './statistics/DashboardView.vue'
const auth = useAuthStore()
const operations = computed(() => canViewOperations(auth.user?.role))
const status = ref<'checking' | 'up' | 'down'>('checking')
async function checkHealth() {
  status.value = 'checking'
  try { status.value = (await health()).status === 'UP' ? 'up' : 'down' }
  catch { status.value = 'down' }
}
onMounted(checkHealth)
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">WORKSPACE / OVERVIEW</p><h1>{{ operations ? '运营概览' : '我的快递工作台' }}</h1><p v-if="auth.user" class="muted">{{ auth.user.displayName }}，当前身份为{{ roleLabels[auth.user.role] }}。</p></div><div class="status-line"><el-tag :type="status === 'up' ? 'success' : status === 'down' ? 'danger' : 'info'">{{ status === 'up' ? '服务正常' : status === 'down' ? '服务不可用' : '正在检查' }}</el-tag><el-button size="small" :loading="status === 'checking'" @click="checkHealth">重新检查服务</el-button></div></div>
    <DashboardView v-if="operations" />
    <template v-else>
      <div class="student-links">
        <el-card shadow="never"><template #header>我的收件</template><p class="muted">查看包裹、取件码及签收进度。</p><RouterLink to="/receive-orders">进入收件 →</RouterLink></el-card>
        <el-card shadow="never"><template #header>我的寄件</template><p class="muted">提交申请并查看寄件状态。</p><RouterLink to="/send-orders">进入寄件 →</RouterLink></el-card>
        <el-card shadow="never"><template #header>站内消息</template><p class="muted">查看取件通知和异常提醒。</p><RouterLink to="/notifications">查看消息 →</RouterLink></el-card>
        <el-card shadow="never"><template #header>我的异常</template><p class="muted">查看本人包裹的异常处理进度。</p><RouterLink to="/exception-orders">查看异常 →</RouterLink></el-card>
      </div>
      <el-card shadow="never" class="stage-note"><template #header>当前会话</template><p>{{ auth.user?.username }}</p><RouterLink to="/profile">查看个人资料</RouterLink></el-card>
    </template>
  </section>
</template>
<style scoped>.student-links{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:18px}@media(max-width:800px){.student-links{grid-template-columns:1fr}}</style>
