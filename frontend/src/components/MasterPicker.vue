<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { listMaster } from '../api/management'
import { errorMessage } from '../api/contract'
import { validMasterCode } from '../utils/management'
import type { MasterKind, MasterVO } from '../types/masterdata'
const props = defineProps<{ kind: MasterKind; modelValue: string; disabled?: boolean }>()
const emit = defineEmits<{ (e: 'update:modelValue', value: string): void }>()
const code = ref(''), rows = ref<MasterVO[]>([]), busy = ref(false), error = ref(''), total = ref(0)
let seq = 0
async function load() {
  const c = code.value.trim()
  if (c && !validMasterCode(c)) { error.value = '请输入合法的主数据编码'; return }
  const current = ++seq; busy.value = true; error.value = ''; rows.value = []; total.value = 0
  emit('update:modelValue', '')
  try {
    const result = await listMaster(props.kind, { page: 1, size: 100, code: c || undefined })
    if (current === seq) { rows.value = result.records; total.value = result.total }
  } catch (cause) { if (current === seq) error.value = errorMessage(cause) }
  finally { if (current === seq) busy.value = false }
}
onMounted(load); onBeforeUnmount(() => { seq++ })
</script>
<template>
  <div class="master-picker">
    <div class="picker-search"><el-input v-model="code" placeholder="按编码精确查询（可选）" :disabled="disabled || busy" @keydown.enter.prevent="load" /><el-button :disabled="disabled || busy" @click="load">查找</el-button></div>
    <el-select :model-value="modelValue" :disabled="disabled || busy" :loading="busy" placeholder="选择启用记录" filterable @update:model-value="emit('update:modelValue', String($event))">
      <el-option v-for="row in rows" :key="row.id" :value="row.id" :label="`${row.code} · ${row.name}`" />
    </el-select>
    <p v-if="total > rows.length" class="muted">当前仅显示前100条，请按编码查找其他记录。</p>
    <p v-if="error" role="alert" class="picker-error">{{ error }}</p>
  </div>
</template>
<style scoped>
.master-picker { width: 100%; display:grid; gap:8px; }.picker-search { display:flex; gap:8px; }.picker-error { color:var(--el-color-danger); margin:0; }.master-picker .el-select { width:100%; }.master-picker p { font-size:12px; }
</style>
