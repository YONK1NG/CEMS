<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { errorMessage } from '../../api/contract'
import { safeRedirect } from '../../utils/access'
import { validUsername, validPassword } from '../../utils/validation'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const form = reactive({ username: '', password: '' })
const formRef = ref<FormInstance>()
const busy = ref(false)
const error = ref('')
const rules: FormRules<typeof form> = {
  username: [{ validator: (_rule, value: string, done) => done(validUsername(value) ? undefined : new Error('请输入3–40位小写字母、数字或下划线')), trigger: 'blur' }],
  password: [{ validator: (_rule, value: string, done) => done(validPassword(value) ? undefined : new Error('至少8字符且UTF-8不超过72字节')), trigger: 'blur' }],
}
async function submit() {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    if (!(await formRef.value?.validate().catch(() => false))) return
    await auth.signIn({ username: form.username.trim(), password: form.password })
    await router.replace(safeRedirect(route.query.redirect))
  } catch (cause) {
    error.value = errorMessage(cause)
  } finally {
    form.password = ''
    busy.value = false
  }
}
</script>

<template>
  <main class="auth-shell">
    <section class="auth-intro">
      <span class="brand-mark">CEMS</span>
      <p class="eyebrow">CAMPUS EXPRESS MANAGEMENT</p>
      <h1>校园快递<br />收发与异常签收平台</h1>
      <p>统一管理收件、寄件及异常工单。按角色授权访问业务数据。</p>
      <div class="intro-tags"><span>收件 · 寄件</span><span>异常处理</span><span>状态追踪</span></div>
    </section>
    <section class="auth-panel">
      <div class="auth-card">
        <p class="eyebrow">账户认证</p>
        <h2>登录 CEMS</h2>
        <p class="muted">学生、工作人员及管理员使用统一登录入口。</p>
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" class="form-alert" />
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" :disabled="busy" @submit.prevent="submit">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" autocomplete="username" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" autocomplete="current-password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button type="primary" native-type="submit" :loading="busy" class="full-button">登录</el-button>
        </el-form>
        <p class="auth-footer">没有学生账号？ <RouterLink to="/register">注册学生账号</RouterLink></p>
      </div>
    </section>
  </main>
</template>
