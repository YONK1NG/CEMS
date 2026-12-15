<script setup lang="ts">
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getReceive, receiveProgress, getPickupCode, notifyReceive, pickupReceive, signReceive, archiveReceive } from '../../api/receive'
import { ApiError, errorMessage } from '../../api/contract'
import { receiveLabels, exceptionLabels } from '../../types/receive'
import type { ReceiveDetailVO, ReceiveProgressVO } from '../../types/receive'
import { receiveOperations, pickupFailure, validId, validPickup, validText } from '../../utils/receive'
import type { ReceiveOperation } from '../../utils/receive'
const route = useRoute(), auth = useAuthStore()
const id = String(route.params.id ?? '')
const detail = ref<ReceiveDetailVO | null>(null), progress = ref<ReceiveProgressVO[]>([])
const loading = ref(false), error = ref(''), actionError = ref(''), busy = ref(false), codeBusy = ref(false), revealedCode = ref('')
const selected = ref<Exclude<ReceiveOperation, 'code'> | null>(null), remark = ref(''), pickupCode = ref('')
const lockUntil = ref<string | null>(null), remaining = ref(0)
let seq = 0, alive = true, timer: ReturnType<typeof setInterval> | undefined, lockDeadline = 0
const operations = computed(() => detail.value ? receiveOperations(auth.user?.role, detail.value) : [])
const labels: Record<ReceiveOperation, string> = { notify:'发送首次通知', pickup:'核验取件码', sign:'确认签收', archive:'归档订单', code:'查看取件码' }
function clearCode() { revealedCode.value = '' }
function clearForm() { selected.value = null; remark.value = ''; pickupCode.value = '' }
function tick() { remaining.value = Math.max(0, Math.ceil((lockDeadline - performance.now()) / 1000)); if (!remaining.value && timer !== undefined) { clearInterval(timer); timer = undefined } }
function recordLock(cause: unknown) {
  if (!(cause instanceof ApiError) || cause.code !== 42901 || !cause.data || typeof cause.data !== 'object') return
  const d = cause.data as Record<string, unknown>
  if (typeof d.lockedUntil !== 'string' || typeof d.remainingSeconds !== 'number' || !Number.isFinite(d.remainingSeconds)) return
  lockUntil.value = d.lockedUntil; lockDeadline = performance.now() + Math.max(0, Math.min(600, d.remainingSeconds)) * 1000
  if (timer !== undefined) clearInterval(timer)
  tick(); if (remaining.value) timer = setInterval(tick, 250)
}
async function load() {
  if (!validId(id)) { error.value = '订单 ID 无效'; return }
  const current = ++seq; loading.value = true; error.value = ''; clearCode(); clearForm(); detail.value = null; progress.value = []
  try {
    const [row, history] = await Promise.all([getReceive(id), receiveProgress(id)])
    if (alive && current === seq) { detail.value = row; progress.value = history }
  } catch (cause) { if (alive && current === seq) error.value = errorMessage(cause) }
  finally { if (alive && current === seq) loading.value = false }
}
async function reveal() {
  if (codeBusy.value || busy.value || !operations.value.includes('code')) return
  codeBusy.value = true; actionError.value = ''; clearCode()
  const current = seq
  try { const data = await getPickupCode(id); if (alive && current === seq && auth.user?.role === 'STUDENT' && operations.value.includes('code')) revealedCode.value = data.pickupCode }
  catch (cause) { if (alive && current === seq) actionError.value = errorMessage(cause) }
  finally { codeBusy.value = false }
}
function choose(op: Exclude<ReceiveOperation,'code'>) {
  if (busy.value || !operations.value.includes(op) || (op === 'pickup' && remaining.value > 0)) return
  clearForm(); clearCode(); actionError.value = ''; selected.value = op
}
async function submit() {
  const op = selected.value
  if (!op || busy.value || !operations.value.includes(op) || (op === 'pickup' && remaining.value > 0)) return
  actionError.value = ''
  if (remark.value.trim() && !validText(remark.value,500)) { actionError.value = '备注不能超过500个字符'; return }
  if (op === 'pickup' && !validPickup(pickupCode.value)) { actionError.value = '请输入6位数字取件码（保留前导零）'; return }
  const body = remark.value.trim() ? { remark: remark.value.trim() } : {}
  busy.value = true
  try {
    if (op === 'pickup') await pickupReceive(id, {...body, pickupCode:pickupCode.value})
    else if (op === 'notify') await notifyReceive(id,body)
    else if (op === 'sign') await signReceive(id,body)
    else await archiveReceive(id,body)
    if (alive) { ElMessage.success(`${labels[op]}成功`); clearForm(); await load() }
  } catch (cause) {
    if (alive) {
      actionError.value = op === 'pickup' ? pickupFailure(cause).message : errorMessage(cause)
      if (op === 'pickup') recordLock(cause)
    }
  } finally { pickupCode.value = ''; busy.value = false }
}
onMounted(load)
onBeforeUnmount(() => { alive = false; seq++; clearCode(); clearForm(); if (timer !== undefined) clearInterval(timer) })
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">PARCELS / DETAIL</p><h1>收件详情</h1><p class="muted">订单 ID：{{ id }}</p></div><div><el-button :disabled="busy || loading || codeBusy" @click="actionError=''; load()">刷新</el-button><RouterLink v-if="auth.user?.role === 'STAFF' || auth.user?.role === 'ADMIN'" :to="{ name: 'audit', query: { type: 'RECEIVE', id } }" style="margin: 0 10px">业务审计</RouterLink><RouterLink to="/receive-orders" class="back-link">返回收件列表</RouterLink></div></div>
    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
    <el-card v-if="loading" shadow="never"><el-skeleton :rows="6" animated /></el-card>
    <template v-if="detail">
      <el-card shadow="never">
        <template #header><div class="status-line"><strong>{{ detail.trackingNo }}</strong><div><el-tag>{{ receiveLabels[detail.status] }}</el-tag> <el-tag v-if="detail.overdue" type="danger">超期未取</el-tag></div></div></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="快递公司">{{ detail.companyName }} <el-tag v-if="!detail.companyEnabled" type="info">已停用</el-tag></el-descriptions-item>
          <el-descriptions-item label="收件学生">{{ detail.studentName }}（{{ detail.studentId }}）</el-descriptions-item>
          <el-descriptions-item label="货架">{{ detail.shelfCode }} · {{ detail.shelfName }}</el-descriptions-item>
          <el-descriptions-item label="收件地址">{{ detail.address }}</el-descriptions-item>
          <el-descriptions-item label="入库时间">{{ detail.createdAt }}</el-descriptions-item><el-descriptions-item label="首次通知">{{ detail.firstNotifiedAt ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="取件时间">{{ detail.pickedUpAt ?? '—' }}</el-descriptions-item><el-descriptions-item label="签收时间">{{ detail.signedAt ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="归档时间">{{ detail.archivedAt ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="未结异常"><span v-if="!detail.activeExceptionTypes.length">无</span><el-tag v-for="kind in detail.activeExceptionTypes" :key="kind" type="warning" class="exception-tag">{{ exceptionLabels[kind] }}</el-tag></el-descriptions-item>
        </el-descriptions>
      </el-card>
      <el-alert v-if="detail.activeExceptionTypes.includes('ADDRESS_ERROR')" title="存在未结地址异常，通知和取件暂不可执行。请联系工作人员处理。" type="warning" :closable="false" show-icon class="stage-note" />
      <el-card shadow="never" class="stage-note">
        <template #header>业务操作</template>
        <el-alert v-if="actionError" :title="actionError" type="error" :closable="false" show-icon class="form-alert" />
        <el-alert v-if="remaining > 0" :title="`当前员工核验锁定至 ${lockUntil}，响应后倒计时 ${remaining} 秒。实际解锁以服务器为准。`" type="warning" :closable="false" show-icon class="form-alert" />
        <p v-if="!operations.length" class="muted">当前状态下无可执行操作。</p>
        <div v-else class="status-line">
          <template v-for="op in operations" :key="op">
            <el-button v-if="op==='code'" type="primary" :loading="codeBusy" :disabled="busy" @click="reveal">{{ labels[op] }}</el-button>
            <el-button v-else type="primary" :disabled="busy || codeBusy || (op==='pickup' && remaining>0)" @click="choose(op)">{{ labels[op] }}</el-button>
          </template>
        </div>
        <div v-if="revealedCode && auth.user?.role==='STUDENT' && operations.includes('code')" class="pickup-secret"><div><p class="muted">本人取件码，请仅向核验工作人员出示。</p><strong>{{ revealedCode }}</strong></div><el-button @click="clearCode">隐藏</el-button></div>
        <el-form v-if="selected && operations.includes(selected)" label-position="top" class="action-form" :disabled="busy" @submit.prevent="submit">
          <p>{{ selected==='sign' ? '请确认已实际收到包裹，再提交签收。' : selected==='archive' ? '归档后不可回退，请确认签收已完成。' : selected==='notify' ? '确认后将发送首次站内通知。' : '请由学生本人提供取件码。' }}</p>
          <el-form-item v-if="selected==='pickup'" label="六位取件码"><el-input v-model="pickupCode" type="password" inputmode="numeric" maxlength="6" autocomplete="off" placeholder="请输入6位数字" /></el-form-item>
          <el-form-item label="备注（选填）"><el-input v-model="remark" type="textarea" :rows="2" placeholder="不超过500字符，请勿填写取件码或密码" /></el-form-item>
          <el-button :disabled="busy" @click="clearForm">取消</el-button><el-button type="primary" native-type="submit" :loading="busy" :disabled="selected==='pickup' && remaining>0">确认{{ labels[selected] }}</el-button>
        </el-form>
        <p v-if="actionError" class="muted">若请求超时或状态冲突，请先刷新详情核对实际结果，不要重复提交。</p>
      </el-card>
      <el-card shadow="never" class="stage-note"><template #header>业务进度</template><el-timeline v-if="progress.length"><el-timeline-item v-for="(item,i) in progress" :key="i" :timestamp="item.occurredAt" placement="top" type="primary">{{ receiveLabels[item.status] }}</el-timeline-item></el-timeline><el-empty v-else description="暂无状态记录" :image-size="60" /></el-card>
    </template>
  </section>
</template>
<style scoped>
.back-link { margin-left:14px; }.exception-tag { margin-right:6px; }.action-form { margin-top:20px; max-width:600px; }.pickup-secret { display:flex; align-items:center; justify-content:space-between; gap:12px; padding:16px; margin-top:16px; border:1px solid #d3e1ef; border-radius:8px; background:#f4f8fc; }.pickup-secret strong { font-size:32px; letter-spacing:.22em; font-variant-numeric:tabular-nums; }.el-descriptions { overflow-wrap:anywhere; }
</style>
