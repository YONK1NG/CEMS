<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { roleLabels } from '../../types/auth'
import { errorMessage } from '../../api/contract'
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
async function refresh() {
  if (loading.value) return
  loading.value = true
  error.value = ''
  try { await auth.refreshProfile() } catch (cause) { error.value = errorMessage(cause) }
  finally { loading.value = false }
}
</script>

<template>
  <section><p class="eyebrow">ACCOUNT / PROFILE</p><h1>个人资料</h1><p class="muted">来自后端 /api/auth/me 的当前账号信息。</p>
    <el-alert v-if="error" type="error" :title="error" :closable="false" class="form-alert" />
    <el-card v-if="auth.user" shadow="never" class="profile-card">
      <template #header><div class="status-line"><span>账号信息</span><el-button size="small" :loading="loading" @click="refresh">刷新资料</el-button></div></template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户 ID">{{ auth.user.id }}</el-descriptions-item>
        <el-descriptions-item label="账号">{{ auth.user.username }}</el-descriptions-item>
        <el-descriptions-item label="显示名称">{{ auth.user.displayName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabels[auth.user.role] }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag :type="auth.user.enabled ? 'success' : 'danger'">{{ auth.user.enabled ? '启用' : '停用' }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ auth.user.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ auth.user.updatedAt }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </section>
</template>
