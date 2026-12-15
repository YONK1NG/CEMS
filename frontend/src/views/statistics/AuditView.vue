<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { listAudit } from '../../api/statistics'
import { usePagedList } from '../../composables/usePagedList'
import { businessLabels } from '../../types/statistics'
import type { BusinessType, AuditLogVO } from '../../types/statistics'
import { validAuditTarget, validBusinessType, auditDetailRoute, auditStatusLabel } from '../../utils/statistics'
const route = useRoute()
const filters = reactive<{ type: BusinessType; id: string }>({ type: 'RECEIVE', id: '' })
const applied = ref<{ type: BusinessType; id: string } | null>(null)
const filterError = ref('')
const { rows, total, page, size, loading, error, load, changePage, changeSize } = usePagedList<AuditLogVO>((p,s) => {
  const target = applied.value
  if (!target) return Promise.resolve({ records: [], total: 0, page: p, size: s })
  return listAudit(target.type, target.id, p, s)
})
function search() {
  filterError.value = ''
  if (!validAuditTarget(filters.type, filters.id.trim())) { filterError.value = '请选择业务类型并输入有效的正整数业务 ID（Long 范围）'; return }
  applied.value = { type: filters.type, id: filters.id.trim() }; void load(true)
}
watch(() => [route.query.type, route.query.id], ([type, id]) => {
  if (validBusinessType(type) && typeof id === 'string' && validAuditTarget(type, id)) { filters.type = type; filters.id = id; search() }
  else { filters.type = 'RECEIVE'; filters.id = ''; applied.value = null; filterError.value = ''; void load(true) }
}, { immediate: true })
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">OPERATIONS / AUDIT</p><h1>业务审计</h1><p class="muted">按业务类型和单据 ID 查询状态流转历史。只读操作，按发生时间及日志 ID 升序排列。</p></div></div>
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search">
        <label>业务类型<el-select v-model="filters.type"><el-option v-for="(label,key) in businessLabels" :key="key" :label="label" :value="key" /></el-select></label>
        <label>业务 ID<el-input v-model="filters.id" placeholder="订单或异常工单 ID" maxlength="19" inputmode="numeric" /></label>
        <el-button type="primary" native-type="submit" :loading="loading">查询</el-button>
        <el-button :disabled="!applied || loading" @click="load()">刷新结果</el-button>
      </form>
      <el-alert v-if="filterError || error" :title="filterError || error" type="error" :closable="false" show-icon class="form-alert" />
      <template v-if="applied">
        <div class="status-line"><strong>{{ businessLabels[applied.type] }} #{{ applied.id }}</strong><RouterLink :to="auditDetailRoute(applied.type, applied.id)">查看原单详情 →</RouterLink></div>
        <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无审计记录">
          <el-table-column prop="id" label="日志 ID" min-width="110" />
          <el-table-column label="原状态" min-width="165"><template #default="{row}">{{ auditStatusLabel(row.businessType,row.fromStatus) }}</template></el-table-column>
          <el-table-column label="目标状态" min-width="165"><template #default="{row}">{{ auditStatusLabel(row.businessType,row.toStatus) }}</template></el-table-column>
          <el-table-column prop="action" label="操作编码" min-width="135" />
          <el-table-column prop="actorId" label="操作者 ID" min-width="110" />
          <el-table-column prop="occurredAt" label="发生时间" min-width="220" />
          <el-table-column prop="remark" label="内部备注" min-width="220" show-overflow-tooltip />
        </el-table>
        <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10,20,50,100]" :total="total" :disabled="loading" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div>
      </template>
      <el-empty v-else description="请选择业务类型并输入单据 ID 开始查询" :image-size="70" />
    </el-card>
  </section>
</template>
