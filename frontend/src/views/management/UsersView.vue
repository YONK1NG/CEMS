<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsers, createStaff, setUserEnabled } from '../../api/management'
import { errorMessage } from '../../api/contract'
import { roleLabels } from '../../types/auth'
import type { UserRole, UserVO } from '../../types/auth'
import { validUsername, validPassword, validDisplayName } from '../../utils/validation'
import { userQuery } from '../../utils/management'
import type { EnabledFilter } from '../../utils/management'
import { usePagedList } from '../../composables/usePagedList'
const filters = reactive<{ username: string; role: UserRole | ''; enabled: EnabledFilter }>({ username: '', role: '', enabled: '' })
let applied = { ...filters }
const { rows, total, page, size, loading, error, load, changePage, changeSize } = usePagedList<UserVO>((p, s) => listUsers(userQuery(p, s, applied.username, applied.role, applied.enabled)))
const filterError = ref(''), actionError = ref(''), changing = ref(false)
const visible = ref(false), saving = ref(false), formError = ref('')
const form = reactive({ username: '', displayName: '', password: '', confirmPassword: '' })
function search() {
  filterError.value = ''
  if (filters.username.trim() && !validUsername(filters.username)) { filterError.value = '请输入完整合法账号'; return }
  applied = { ...filters }; void load(true)
}
function reset() { Object.assign(filters, { username: '', role: '', enabled: '' }); search() }
function openCreate() { Object.assign(form, { username: '', displayName: '', password: '', confirmPassword: '' }); formError.value = ''; visible.value = true }
function clearPassword() { form.password = ''; form.confirmPassword = '' }
async function submit() {
  if (saving.value) return
  formError.value = ''
  if (!validUsername(form.username) || !validDisplayName(form.displayName) || !validPassword(form.password) || form.password !== form.confirmPassword) {
    formError.value = '请检查账号（3–40位小写字母、数字或下划线）、名称（1–64字符）、密码（至少8字符且UTF-8不超过72字节）及确认密码。'; return
  }
  saving.value = true
  try {
    await createStaff({ username: form.username.trim(), displayName: form.displayName.trim(), password: form.password })
    visible.value = false; ElMessage.success('员工账号已创建'); await load(true)
  } catch (cause) { formError.value = errorMessage(cause) }
  finally { clearPassword(); saving.value = false }
}
async function toggle(row: UserVO) {
  if (changing.value || row.role === 'ADMIN') return
  changing.value = true; actionError.value = ''
  try {
    try { await ElMessageBox.confirm(`确认${row.enabled ? '停用' : '启用'}账号 ${row.username}？`, '账号状态', { type: 'warning' }) } catch { return }
    await setUserEnabled(row.id, !row.enabled); ElMessage.success('账号状态已更新'); await load()
  } catch (cause) { actionError.value = errorMessage(cause) }
  finally { changing.value = false }
}
onMounted(() => load())
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">MASTER DATA / USERS</p><h1>用户管理</h1><p class="muted">查询账号、创建工作人员及管理启停状态。管理员账号不可停用。</p></div><el-button type="primary" :disabled="changing" @click="openCreate">新增员工</el-button></div>
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search">
        <label>账号<el-input v-model="filters.username" placeholder="精确账号" /></label>
        <label>角色<el-select v-model="filters.role"><el-option label="全部" value="" /><el-option v-for="(label, role) in roleLabels" :key="role" :label="label" :value="role" /></el-select></label>
        <label>状态<el-select v-model="filters.enabled"><el-option label="全部" value="" /><el-option label="启用" value="true" /><el-option label="停用" value="false" /></el-select></label>
        <el-button type="primary" native-type="submit" :disabled="changing">查询</el-button><el-button :disabled="changing" @click="reset">重置</el-button><el-button :disabled="changing" @click="load()">刷新</el-button>
      </form>
      <el-alert v-if="filterError || error || actionError" :title="filterError || error || actionError" type="error" :closable="false" show-icon />
      <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无用户">
        <el-table-column prop="id" label="ID" width="100" /><el-table-column prop="username" label="账号" min-width="150" /><el-table-column prop="displayName" label="姓名" min-width="130" />
        <el-table-column label="角色" width="110"><template #default="{ row }">{{ roleLabels[row.role as UserRole] }}</template></el-table-column>
        <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" min-width="215" />
        <el-table-column label="操作" width="100"><template #default="{ row }"><el-button v-if="row.role !== 'ADMIN'" link :type="row.enabled ? 'danger' : 'primary'" :disabled="changing || loading" @click="toggle(row)">{{ row.enabled ? '停用' : '启用' }}</el-button><span v-else class="muted">受保护</span></template></el-table-column>
      </el-table>
      <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10, 20, 50, 100]" :total="total" :disabled="loading || changing" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div>
    </el-card>
    <el-dialog v-model="visible" title="新增工作人员" class="management-dialog" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving" @closed="clearPassword">
      <el-alert v-if="formError" :title="formError" type="error" :closable="false" show-icon class="form-alert" />
      <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
        <el-form-item label="账号"><el-input v-model="form.username" autocomplete="off" /></el-form-item><el-form-item label="姓名"><el-input v-model="form.displayName" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password autocomplete="new-password" /></el-form-item><el-form-item label="确认密码"><el-input v-model="form.confirmPassword" type="password" show-password autocomplete="new-password" /></el-form-item>
        <el-button :disabled="saving" @click="visible = false">取消</el-button><el-button type="primary" native-type="submit" :loading="saving">创建</el-button>
      </el-form>
    </el-dialog>
  </section>
</template>
