<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { listMaster, createMaster, renameMaster, setMasterEnabled } from '../../api/management'
import { errorMessage } from '../../api/contract'
import type { MasterKind, MasterVO } from '../../types/masterdata'
import { validMasterCode, masterQuery } from '../../utils/management'
import type { EnabledFilter } from '../../utils/management'
import { validDisplayName } from '../../utils/validation'
import { usePagedList } from '../../composables/usePagedList'
const props = defineProps<{ kind: MasterKind }>()
const auth = useAuthStore()
const admin = computed(() => auth.user?.role === 'ADMIN')
const title = computed(() => props.kind === 'companies' ? '快递公司' : '货架')
const filters = reactive<{ code: string; enabled: EnabledFilter }>({ code: '', enabled: '' })
let applied = { ...filters }
const { rows, total, page, size, loading, error, load, changePage, changeSize } = usePagedList<MasterVO>((p, s) => listMaster(props.kind, masterQuery(p, s, applied.code, applied.enabled, auth.user?.role ?? 'STUDENT')))
const filterError = ref(''), actionError = ref(''), changing = ref(false)
const visible = ref(false), saving = ref(false), formError = ref(''), editId = ref<string | null>(null)
const form = reactive({ code: '', name: '' })
function search() {
  filterError.value = ''
  if (filters.code.trim() && !validMasterCode(filters.code)) { filterError.value = '编码应为1–32位大写字母、数字、下划线或短横线'; return }
  applied = { ...filters }; void load(true)
}
function reset() { Object.assign(filters, { code: '', enabled: '' }); search() }
function openEdit(row?: MasterVO) {
  if (!admin.value) return
  editId.value = row?.id ?? null; form.code = row?.code ?? ''; form.name = row?.name ?? ''; formError.value = ''; visible.value = true
}
async function submit() {
  if (!admin.value || saving.value) return
  formError.value = ''
  if ((!editId.value && !validMasterCode(form.code)) || !validDisplayName(form.name)) { formError.value = '请检查编码格式与名称长度（1–64字符）'; return }
  saving.value = true
  try {
    if (editId.value) await renameMaster(props.kind, editId.value, { name: form.name.trim() })
    else await createMaster(props.kind, { code: form.code.trim(), name: form.name.trim() })
    visible.value = false; ElMessage.success('保存成功'); await load(!editId.value)
  } catch (cause) { formError.value = errorMessage(cause) }
  finally { saving.value = false }
}
async function toggle(row: MasterVO) {
  if (!admin.value || changing.value) return
  changing.value = true; actionError.value = ''
  try {
    try { await ElMessageBox.confirm(`确认${row.enabled ? '停用' : '启用'}${title.value}「${row.name}」？停用不会删除历史订单。`, '状态管理', { type: 'warning' }) } catch { return }
    await setMasterEnabled(props.kind, row.id, !row.enabled); ElMessage.success('状态已更新'); await load()
  } catch (cause) { actionError.value = errorMessage(cause) }
  finally { changing.value = false }
}
onMounted(() => load())
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">MASTER DATA / {{ kind.toUpperCase() }}</p><h1>{{ title }}{{ admin ? '管理' : '查询' }}</h1><p class="muted">{{ admin ? '编码创建后不可修改；改名及停用不会修改历史订单快照。' : '仅展示当前启用的记录。' }}</p></div><el-button v-if="admin" type="primary" :disabled="changing" @click="openEdit()">新增{{ title }}</el-button></div>
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search">
        <label>编码<el-input v-model="filters.code" placeholder="精确编码" /></label>
        <label v-if="admin">状态<el-select v-model="filters.enabled"><el-option label="全部" value="" /><el-option label="启用" value="true" /><el-option label="停用" value="false" /></el-select></label>
        <el-button type="primary" native-type="submit" :disabled="changing">查询</el-button><el-button :disabled="changing" @click="reset">重置</el-button><el-button :disabled="changing" @click="load()">刷新</el-button>
      </form>
      <el-alert v-if="filterError || error || actionError" :title="filterError || error || actionError" type="error" :closable="false" show-icon />
      <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无记录">
        <el-table-column prop="id" label="ID" width="100" /><el-table-column prop="code" label="编码" min-width="130" /><el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" min-width="215" />
        <el-table-column v-if="admin" label="操作" width="150"><template #default="{ row }"><el-button link type="primary" :disabled="changing || loading" @click="openEdit(row)">改名</el-button><el-button link :type="row.enabled ? 'danger' : 'primary'" :disabled="changing || loading" @click="toggle(row)">{{ row.enabled ? '停用' : '启用' }}</el-button></template></el-table-column>
      </el-table>
      <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10, 20, 50, 100]" :total="total" :disabled="loading || changing" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div>
    </el-card>
    <el-dialog v-model="visible" :title="(editId ? '修改' : '新增') + title" class="management-dialog" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-alert v-if="formError" :title="formError" type="error" :closable="false" show-icon class="form-alert" />
      <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
        <el-form-item label="编码"><el-input v-model="form.code" :disabled="!!editId" placeholder="大写字母、数字、下划线或短横线" /></el-form-item><el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-button :disabled="saving" @click="visible = false">取消</el-button><el-button type="primary" native-type="submit" :loading="saving">保存</el-button>
      </el-form>
    </el-dialog>
  </section>
</template>
