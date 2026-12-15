<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { register } from '../../api/auth'
import { errorMessage } from '../../api/contract'
import { validUsername, validPassword, validDisplayName } from '../../utils/validation'

const router = useRouter()
const form = reactive({ username: '', displayName: '', password: '', confirmPassword: '' })
const formRef = ref<FormInstance>()
const busy = ref(false)
const error = ref('')
const rules: FormRules<typeof form> = {
  username: [{ validator: (_rule, value: string, done) => done(validUsername(value) ? undefined : new Error('请输入3–40位小写字母、数字或下划线')), trigger: 'blur' }],
  displayName: [{ validator: (_rule, value: string, done) => done(validDisplayName(value) ? undefined : new Error('请输入1–64字符的显示名称')), trigger: 'blur' }],
  password: [{ validator: (_rule, value: string, done) => done(validPassword(value) ? undefined : new Error('至少8字符且UTF-8不超过72字节')), trigger: 'blur' }],
  confirmPassword: [{ validator: (_rule, value: string, done) => done(value && value === form.password ? undefined : new Error('两次密码输入必须一致')), trigger: 'blur' }],
}
async function submit() {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    if (!(await formRef.value?.validate().catch(() => false))) return
    await register({ username: form.username.trim(), displayName: form.displayName.trim(), password: form.password })
    ElMessage.success('注册成功，请登录。')
    await router.replace({ name: 'login' })
  } catch (cause) {
    error.value = errorMessage(cause)
  } finally {
    form.password = ''
    form.confirmPassword = ''
    busy.value = false
  }
}
</script>

<template>
  <main class="auth-shell">
    <section class="auth-intro">
      <span class="brand-mark">CEMS</span>
      <p class="eyebrow">STUDENT REGISTRATION</p>
      <h1>创建你的<br />校园快递账号</h1>
      <p>公开注册仅创建学生账号。工作人员账号由管理员统一创建。</p>
    </section>
    <section class="auth-panel">
      <div class="auth-card">
        <p class="eyebrow">学生账户</p><h2>注册账号</h2>
        <p class="muted">请填写账号、显示名称及密码。</p>
        <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon class="form-alert" />
        <el-form ref="formRef" :model="form" :rules="rules" :disabled="busy" label-position="top" @submit.prevent="submit">
          <el-form-item label="账号" prop="username"><el-input v-model="form.username" autocomplete="username" placeholder="小写字母、数字或下划线" /></el-form-item>
          <el-form-item label="显示名称" prop="displayName"><el-input v-model="form.displayName" autocomplete="nickname" /></el-form-item>
          <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" autocomplete="new-password" show-password /></el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword"><el-input v-model="form.confirmPassword" type="password" autocomplete="new-password" show-password /></el-form-item>
          <el-button type="primary" native-type="submit" :loading="busy" class="full-button">注册</el-button>
        </el-form>
        <p class="auth-footer">已有账号？ <RouterLink to="/login">返回登录</RouterLink></p>
      </div>
    </section>
  </main>
</template>
