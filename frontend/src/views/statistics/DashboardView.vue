<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, reactive, ref } from 'vue'
import { getOverview, getDistribution } from '../../api/statistics'
import { errorMessage } from '../../api/contract'
import type { StatisticsVO, DistributionVO } from '../../types/statistics'
import { receiveLabels } from '../../types/receive'
import { sendLabels } from '../../types/send'
import { distributionBars, recentRange, validStatisticsRange } from '../../utils/statistics'
import StatusDistribution from '../../components/StatusDistribution.vue'
const filters = reactive(recentRange())
const applied = ref({ ...filters })
const overview = ref<StatisticsVO | null>(null), distribution = ref<DistributionVO | null>(null)
const loading = ref(false), filterError = ref(''), overviewError = ref(''), distributionError = ref('')
let sequence = 0
onBeforeUnmount(() => { sequence++ })
async function search() {
  filterError.value = ''
  if (!validStatisticsRange(filters.from, filters.to)) { filterError.value = '起止日期必填，起日必须早于止日（不含）'; return }
  const current = ++sequence, range = { ...filters }
  applied.value = range; loading.value = true; overview.value = null; distribution.value = null
  overviewError.value = ''; distributionError.value = ''
  const [a,b] = await Promise.allSettled([getOverview(range), getDistribution(range)])
  if (current !== sequence) return
  if (a.status === 'fulfilled') overview.value = a.value; else overviewError.value = errorMessage(a.reason)
  if (b.status === 'fulfilled') distribution.value = b.value; else distributionError.value = errorMessage(b.reason)
  loading.value = false
}
function reset() { Object.assign(filters, recentRange()); void search() }
const metrics = computed(() => {
  const o = overview.value
  return o ? [
    { label:'收件总数', value:String(o.receiveCount), note:'按入库日期', tone:'' },
    { label:'寄件申请', value:String(o.sendApplicationCount), note:'按申请日期', tone:'' },
    { label:'已寄出', value:String(o.dispatchedCount), note:'按寄出日期', tone:'' },
    { label:'已签收及归档', value:String(o.signedOrArchivedCount), note:'区间内入库且当前已签/归档', tone:'' },
    { label:'签收率', value:o.signatureRate+'%', note:'已签/归档 ÷ 区间入库数', tone:'positive' },
  ] : []
})
const receiveBars = computed(() => distributionBars(distribution.value?.receive ?? [], receiveLabels))
const sendBars = computed(() => distributionBars(distribution.value?.send ?? [], sendLabels))
onMounted(search)
</script>
<template>
  <div class="operations-dashboard">
    <el-card shadow="never" class="dashboard-filter">
      <form class="management-filter" @submit.prevent="search">
        <label>起日（含）<el-date-picker v-model="filters.from" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
        <label>止日（不含）<el-date-picker v-model="filters.to" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
        <el-button type="primary" native-type="submit" :loading="loading">查询 / 刷新</el-button>
        <el-button :disabled="loading" @click="reset">最近30日</el-button>
      </form>
      <el-alert v-if="filterError" :title="filterError" type="warning" :closable="false" show-icon />
      <p class="muted range-note">已查询区间：{{ applied.from }} 至 {{ applied.to }}（不含止日） · 业务时区 Asia/Shanghai</p>
    </el-card>
    <el-skeleton v-if="loading" :rows="6" animated class="stage-note" />
    <template v-else>
      <el-alert v-if="overviewError" :title="'运营概览：'+overviewError" type="error" :closable="false" show-icon class="form-alert" />
      <template v-if="overview">
        <div class="dashboard-subheading"><h2>实时待办</h2><span class="muted">全库当前状态 · 不受日期筛选影响</span></div>
        <div class="dashboard-live">
          <el-card shadow="never" class="metric-card"><span class="metric-label">超期未取</span><strong class="metric-value warning">{{ overview.overdueCount }}</strong><span class="muted">首次通知满 {{ overview.overdueThresholdHours }} 小时且仍未取件</span><RouterLink to="/receive-orders">进入收件管理 →</RouterLink></el-card>
          <el-card shadow="never" class="metric-card"><span class="metric-label">待确认签收</span><strong class="metric-value">{{ overview.pendingSignatureCount }}</strong><span class="muted">已取件但尚未确认签收</span><RouterLink to="/receive-orders">查看收件订单 →</RouterLink></el-card>
        </div>
        <div class="dashboard-subheading"><h2>区间业务指标</h2><span class="muted">快照 {{ overview.asOf }}</span></div>
        <div class="dashboard-metrics">
          <el-card v-for="m in metrics" :key="m.label" shadow="never" class="metric-card"><span class="metric-label">{{ m.label }}</span><strong class="metric-value" :class="m.tone">{{ m.value }}</strong><span class="muted">{{ m.note }}</span></el-card>
        </div>
        <p v-if="overview.receiveCount === 0" class="muted range-note">该区间没有收件订单，按契约签收率显示 0.00%。</p>
      </template>
      <el-alert v-if="distributionError" :title="'状态分布：'+distributionError" type="error" :closable="false" show-icon class="form-alert" />
      <template v-if="distribution">
        <div class="dashboard-subheading"><h2>订单状态分布</h2><span class="muted">快照 {{ distribution.asOf }}</span></div>
        <p class="muted range-note">按区间创建的订单的当前状态分组，并非历史时点状态。两个统计接口独立读取，快照时间可能不同。</p>
        <div class="dashboard-charts"><StatusDistribution title="收件状态" :rows="receiveBars" /><StatusDistribution title="寄件状态" :rows="sendBars" /></div>
      </template>
    </template>
  </div>
</template>
<style scoped>
.dashboard-filter .management-filter{margin-bottom:8px}.range-note{font-size:12px;margin:9px 0 0;overflow-wrap:anywhere}.dashboard-subheading{display:flex;align-items:baseline;justify-content:space-between;gap:10px;flex-wrap:wrap;margin:25px 0 12px}.dashboard-subheading h2{margin:0;font-size:17px;font-weight:650}.dashboard-subheading .muted{font-size:12px;overflow-wrap:anywhere}.dashboard-live,.dashboard-charts{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:16px}.dashboard-metrics{display:grid;grid-template-columns:repeat(auto-fit,minmax(145px,1fr));gap:14px}.metric-card :deep(.el-card__body){display:flex;flex-direction:column;gap:10px;min-height:120px}.metric-label{color:#617289;font-size:13px}.metric-value{font-size:29px;font-weight:650;font-variant-numeric:tabular-nums;overflow-wrap:anywhere}.metric-value.warning{color:#a5681b}.metric-value.positive{color:#1b7964}.metric-card .muted,.metric-card a{font-size:12px}.dashboard-charts{margin-top:14px;align-items:start}@media(max-width:800px){.dashboard-live,.dashboard-charts{grid-template-columns:1fr}}
</style>
