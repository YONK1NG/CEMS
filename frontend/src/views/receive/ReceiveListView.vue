<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { listReceive } from '../../api/receive'
import { usePagedList } from '../../composables/usePagedList'
import { receiveLabels } from '../../types/receive'
import type { ReceiveSummaryVO } from '../../types/receive'
import { emptyReceiveFilters, receiveQuery, validId, validTracking, validRange } from '../../utils/receive'
import ReceiveCreateForm from './ReceiveCreateForm.vue'
const auth = useAuthStore(), router = useRouter()
const staff = computed(() => auth.user?.role === 'STAFF'), student = computed(() => auth.user?.role === 'STUDENT')
const filters = reactive(emptyReceiveFilters()); let applied = emptyReceiveFilters()
const filterError = ref(''), creating = ref(false)
const { rows, total, page, size, loading, error, load, changePage, changeSize } = usePagedList<ReceiveSummaryVO>((p,s) => listReceive(receiveQuery(p,s,applied,auth.user?.role ?? 'STUDENT')))
function search() {
  filterError.value = ''
  if ((filters.companyId.trim() && !validId(filters.companyId.trim())) || (!student.value && filters.studentId.trim() && !validId(filters.studentId.trim()))) { filterError.value='ID 应为正整数（Long 范围）'; return }
  if (filters.trackingNo.trim() && !validTracking(filters.trackingNo)) { filterError.value='运单号格式不正确'; return }
  if (!validRange(filters.from, filters.to)) { filterError.value='起止日期须同时填写，且起始日期早于结束日期（不含结束日）'; return }
  applied = {...filters}; void load(true)
}
function reset() { Object.assign(filters, emptyReceiveFilters()); search() }
function created(id:string) { creating.value = false; void router.push({name:'receive-detail',params:{id}}) }
onMounted(() => load())
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">PARCELS / RECEIVE</p><h1>{{ student ? '我的收件' : '收件管理' }}</h1><p class="muted">{{ student ? '查看本人包裹、取件码和签收进度。' : '从入库、通知到取件、签收和归档，全程可追踪。' }}</p></div><el-button v-if="staff && !creating" type="primary" @click="creating=true">新增入库</el-button></div>
    <ReceiveCreateForm v-if="creating && staff" @created="created" @cancel="creating=false" />
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search">
        <label>运单号<el-input v-model="filters.trackingNo" placeholder="精确匹配" /></label>
        <label>状态<el-select v-model="filters.status"><el-option label="全部" value="" /><el-option v-for="(label,key) in receiveLabels" :key="key" :label="label" :value="key" /></el-select></label>
        <label>公司 ID<el-input v-model="filters.companyId" placeholder="公司列表中的 ID" /></label>
        <label v-if="!student">学生 ID<el-input v-model="filters.studentId" placeholder="学生 ID" /></label>
        <label>超期<el-select v-model="filters.overdue"><el-option label="全部" value="" /><el-option label="超期未取" value="true" /><el-option label="未超期" value="false" /></el-select></label>
        <label>创建日期起<el-date-picker v-model="filters.from" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
        <label>创建日期止（不含）<el-date-picker v-model="filters.to" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
        <el-button type="primary" native-type="submit">查询</el-button><el-button @click="reset">重置</el-button><el-button @click="load()">刷新</el-button>
      </form>
      <el-alert v-if="filterError || error" :title="filterError || error" type="error" :closable="false" show-icon />
      <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无包裹">
        <el-table-column prop="trackingNo" label="运单号" min-width="150" show-overflow-tooltip /><el-table-column prop="companyName" label="快递公司" min-width="120" />
        <el-table-column v-if="!student" prop="studentName" label="收件学生" min-width="100" /><el-table-column prop="shelfCode" label="货架" min-width="85" />
        <el-table-column label="状态" min-width="120"><template #default="{row}"><el-tag>{{ receiveLabels[(row as ReceiveSummaryVO).status] }}</el-tag> <el-tag v-if="row.overdue" type="danger">超期</el-tag></template></el-table-column>
        <el-table-column prop="createdAt" label="入库时间" min-width="215" />
        <el-table-column label="操作" width="85" fixed="right"><template #default="{row}"><RouterLink :to="{name:'receive-detail',params:{id:row.id}}">详情</RouterLink></template></el-table-column>
      </el-table>
      <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10,20,50,100]" :total="total" :disabled="loading" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div>
    </el-card>
  </section>
</template>
