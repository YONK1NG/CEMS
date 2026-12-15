<script setup lang="ts">
import { ref, reactive, computed, watch, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { lookupStudent } from '../../api/management'
import { createReceive } from '../../api/receive'
import { errorMessage } from '../../api/contract'
import { validUsername } from '../../utils/validation'
import { validId, validTracking, validText } from '../../utils/receive'
import type { StudentLookupVO } from '../../types/masterdata'
import MasterPicker from '../../components/MasterPicker.vue'
const emit = defineEmits<{ (e:'created', id:string):void; (e:'cancel'):void }>()
const form = reactive({ companyId:'', shelfId:'', trackingNo:'', address:'' })
const username = ref(''), student = ref<StudentLookupVO | null>(null), lookupBusy = ref(false), saving = ref(false), error = ref('')
let seq = 0, alive = true
watch(username, () => { seq++; student.value = null; lookupBusy.value = false })
onBeforeUnmount(() => { alive = false; seq++; student.value = null })
const ready = computed(() => !saving.value && !lookupBusy.value && student.value?.username === username.value.trim())
async function lookup() {
  if (!validUsername(username.value)) { error.value = '请输入正确的学生账号'; return }
  const current = ++seq; lookupBusy.value = true; student.value = null; error.value = ''
  try { const result = await lookupStudent(username.value.trim()); if (current === seq) student.value = result }
  catch (cause) { if (current === seq) error.value = errorMessage(cause) }
  finally { if (current === seq) lookupBusy.value = false }
}
async function submit() {
  if (!ready.value || !student.value) return
  error.value = ''
  if (!validId(form.companyId) || !validId(form.shelfId) || !validTracking(form.trackingNo) || !validText(form.address, 255)) { error.value = '请选择公司、货架，填写合法运单号及1–255字符的地址'; return }
  saving.value = true
  try {
    const result = await createReceive({ companyId: form.companyId, shelfId: form.shelfId, studentId: student.value.id, trackingNo: form.trackingNo.trim(), address: form.address.trim() })
    if (alive) { ElMessage.success('入库成功'); emit('created', result.id) }
  } catch (cause) { if (alive) error.value = errorMessage(cause) }
  finally { saving.value = false }
}
</script>
<template>
  <el-card shadow="never" class="receive-create">
    <template #header>新包裹入库</template>
    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon class="form-alert" />
    <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
      <el-form-item label="学生账号（精确查询）"><div class="lookup-line"><el-input v-model="username" placeholder="例如 demo_student01" @keydown.enter.prevent="lookup" /><el-button :loading="lookupBusy" @click="lookup">查询学生</el-button></div></el-form-item>
      <el-alert v-if="student" :title="`已确认：${student.displayName}（${student.username}，ID ${student.id}）`" type="success" :closable="false" show-icon class="form-alert" />
      <div class="receive-form-grid">
        <el-form-item label="快递公司"><MasterPicker v-model="form.companyId" kind="companies" :disabled="saving" /></el-form-item>
        <el-form-item label="货架"><MasterPicker v-model="form.shelfId" kind="shelves" :disabled="saving" /></el-form-item>
      </div>
      <el-form-item label="运单号"><el-input v-model="form.trackingNo" placeholder="1–64位字母、数字、下划线或短横线" /></el-form-item>
      <el-form-item label="收件地址"><el-input v-model="form.address" type="textarea" :rows="3" placeholder="完整校园收件地址" /></el-form-item>
      <el-button :disabled="saving" @click="emit('cancel')">取消</el-button><el-button type="primary" native-type="submit" :disabled="!ready" :loading="saving">确认入库</el-button>
    </el-form>
  </el-card>
</template>
<style scoped>
.receive-create { margin-bottom:20px; }.lookup-line { display:flex; gap:8px; width:100%; }.receive-form-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:18px; } @media(max-width:820px){.receive-form-grid{grid-template-columns:1fr;}}
</style>
