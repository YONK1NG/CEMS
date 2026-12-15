<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { listSend } from '../../api/send'
import { usePagedList } from '../../composables/usePagedList'
import { sendLabels } from '../../types/send'
import type { SendSummaryVO } from '../../types/send'
import { emptySendFilters, sendQuery } from '../../utils/send'
import { validId, validRange, validTracking } from '../../utils/receive'

import SendCreateForm from './SendCreateForm.vue'
const auth=useAuthStore(),router=useRouter(),student=computed(()=>auth.user?.role==='STUDENT'),canCreate=computed(()=>auth.user?.role==='STUDENT')
const filters=reactive(emptySendFilters());let applied=emptySendFilters()
const filterError=ref(''),creating=ref(false)
const {rows,total,page,size,loading,error,load,changePage,changeSize}=usePagedList<SendSummaryVO>((p,s)=>listSend(sendQuery(p,s,applied,auth.user?.role??'STUDENT')))
function search(){filterError.value='';if((filters.companyId.trim()&&!validId(filters.companyId.trim()))||(!student.value&&filters.studentId.trim()&&!validId(filters.studentId.trim()))){filterError.value='ID 须为合法正整数';return}
if(filters.trackingNo.trim()&&!validTracking(filters.trackingNo)){filterError.value='运单号格式错误';return}
if(!validRange(filters.from,filters.to)){filterError.value='起止日期须同时填写，且开始早于结束（不含结束日）';return}applied={...filters};void load(true)}
function reset(){Object.assign(filters,emptySendFilters());search()}
function created(id:string){creating.value=false;void router.push({name:'send-detail',params:{id}})}
onMounted(()=>load())
</script>
<template><section>
 <div class="management-heading"><div><p class="eyebrow">PARCELS / SEND</p><h1>{{student ? '我的寄件' : '寄件管理'}}</h1><p class="muted">寄件申请、受理、核验、揽收及寄出全程追踪。</p></div><el-button v-if="canCreate&&!creating" type="primary" @click="creating=true">新增寄件申请</el-button></div>
 <SendCreateForm v-if="creating&&canCreate" @created="created" @cancel="creating=false" />
 <el-card shadow="never"><form class="management-filter" @submit.prevent="search">
 <label>运单号<el-input v-model="filters.trackingNo" placeholder="精确匹配" /></label><label>状态<el-select v-model="filters.status"><el-option label="全部" value="" /><el-option v-for="(label,key) in sendLabels" :key="key" :label="label" :value="key" /></el-select></label>
 <label>公司 ID<el-input v-model="filters.companyId" /></label><label v-if="!student">学生 ID<el-input v-model="filters.studentId" /></label>
 <label>日期起<el-date-picker v-model="filters.from" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label><label>日期止（不含）<el-date-picker v-model="filters.to" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
 <el-button type="primary" native-type="submit">查询</el-button><el-button @click="reset">重置</el-button><el-button @click="load()">刷新</el-button></form>
 <el-alert v-if="filterError||error" :title="filterError||error" type="error" :closable="false" show-icon />
 <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无记录"><el-table-column prop="id" label="ID" min-width="95" /><el-table-column prop="companyName" label="快递公司" min-width="120" /><el-table-column prop="trackingNo" label="运单号" min-width="150" show-overflow-tooltip /><el-table-column v-if="!student" prop="studentId" label="学生 ID" min-width="95" />
 <el-table-column label="状态" min-width="100"><template #default="{row}"><el-tag>{{sendLabels[(row as SendSummaryVO).status]}}</el-tag></template></el-table-column><el-table-column prop="createdAt" label="申请时间" min-width="215" />
 <el-table-column label="操作" width="85" fixed="right"><template #default="{row}"><RouterLink :to="{name:'send-detail',params:{id:row.id}}">详情</RouterLink></template></el-table-column></el-table>
 <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10,20,50,100]" :total="total" :disabled="loading" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div></el-card>
 </section></template>
