<script setup lang="ts">
import { ref } from 'vue'
import { lookupStudent } from '../../api/management'
import { errorMessage } from '../../api/contract'
import { validUsername } from '../../utils/validation'
import type { StudentLookupVO } from '../../types/masterdata'
const username = ref(''), busy = ref(false), error = ref('')
const student = ref<StudentLookupVO | null>(null)
async function search() {
  if (busy.value) return
  student.value = null; error.value = ''
  if (!validUsername(username.value)) { error.value = '请输入3–40位小写字母、数字或下划线'; return }
  busy.value = true
  try { student.value = await lookupStudent(username.value.trim()) }
  catch (cause) { error.value = errorMessage(cause) }
  finally { busy.value = false }
}
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">MASTER DATA / STUDENTS</p><h1>学生查询</h1><p class="muted">仅支持按账号精确查询启用的学生，不展示密码或其他内部信息。</p></div></div>
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search">
        <label>学生账号<el-input v-model="username" :disabled="busy" placeholder="如 demo_student01" /></label>
        <el-button type="primary" native-type="submit" :loading="busy">查询</el-button>
      </form>
      <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
      <el-descriptions v-if="student" :column="1" border>
        <el-descriptions-item label="学生 ID">{{ student.id }}</el-descriptions-item>
        <el-descriptions-item label="账号">{{ student.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ student.displayName }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </section>
</template>
