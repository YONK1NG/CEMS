<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { listExceptions } from '../../api/exception'
import { usePagedList } from '../../composables/usePagedList'
import { exceptionStatusLabels } from '../../types/exception'
import type { ExceptionVO } from '../../types/exception'
import { emptyExceptionFilters, exceptionQuery } from '../../utils/exception'
import { validId, validRange } from '../../utils/receive'
import { exceptionLabels } from '../../types/receive'
import ExceptionCreateForm from './ExceptionCreateForm.vue'
const auth=useAuthStore(),router=useRouter(),student=computed(()=>auth.user?.role==='STUDENT'),canCreate=computed(()=>auth.user?.role==='STAFF')
const filters=reactive(emptyExceptionFilters());let applied=emptyExceptionFilters()
const filterError=ref(''),creating=ref(false)
const {rows,total,page,size,loading,error,load,changePage,changeSize}=usePagedList<ExceptionVO>((p,s)=>listExceptions(exceptionQuery(p,s,applied,auth.user?.role??'STUDENT')))
function search(){filterError.value='';if((filters.receiveOrderId.trim()&&!validId(filters.receiveOrderId.trim()))||(!student.value&&filters.studentId.trim()&&!validId(filters.studentId.trim()))){filterError.value='ID 须为合法正整数';return}

if(!validRange(filters.from,filters.to)){filterError.value='起止日期须同时填写，且开始早于结束（不含结束日）';return}applied={...filters};void load(true)}
function reset(){Object.assign(filters,emptyExceptionFilters());search()}
function created(id:string){creating.value=false;void router.push({name:'exception-detail',params:{id}})}
onMounted(()=>load())
</script>
<template><section>
 <div class="management-heading"><div><p class="eyebrow">PARCELS / EXCEPTION</p><h1>{{student ? '我的异常' : '异常处理'}}</h1><p class="muted">地址异常与超期未取的处理进度。</p></div><el-button v-if="canCreate&&!creating" type="primary" @click="creating=true">登记异常</el-button></div>
 <ExceptionCreateForm v-if="creating&&canCreate" @created="created" @cancel="creating=false" />
 <el-card shadow="never"><form class="management-filter" @submit.prevent="search">
 <label>异常类型<el-select v-model="filters.type"><el-option label="全部" value="" /><el-option v-for="(label,key) in exceptionLabels" :key="key" :label="label" :value="key" /></el-select></label><label>状态<el-select v-model="filters.status"><el-option label="全部" value="" /><el-option v-for="(label,key) in exceptionStatusLabels" :key="key" :label="label" :value="key" /></el-select></label>
 <label>收件订单 ID<el-input v-model="filters.receiveOrderId" /></label><label v-if="!student">学生 ID<el-input v-model="filters.studentId" /></label>
 <label>日期起<el-date-picker v-model="filters.from" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label><label>日期止（不含）<el-date-picker v-model="filters.to" type="date" value-format="YYYY-MM-DD" :clearable="false" /></label>
 <el-button type="primary" native-type="submit">查询</el-button><el-button @click="reset">重置</el-button><el-button @click="load()">刷新</el-button></form>
 <el-alert v-if="filterError||error" :title="filterError||error" type="error" :closable="false" show-icon />
 <el-table v-loading="loading" :data="rows" row-key="id" class="management-table" empty-text="暂无记录"><el-table-column prop="id" label="ID" min-width="95" /><el-table-column prop="receiveOrderId" label="收件订单 ID" min-width="130" /><el-table-column label="异常类型" min-width="120"><template #default="{row}">{{exceptionLabels[(row as ExceptionVO).type]}}</template></el-table-column>
 <el-table-column label="状态" min-width="100"><template #default="{row}"><el-tag>{{exceptionStatusLabels[(row as ExceptionVO).status]}}</el-tag></template></el-table-column><el-table-column prop="openedAt" label="登记时间" min-width="215" />
 <el-table-column label="操作" width="85" fixed="right"><template #default="{row}"><RouterLink :to="{name:'exception-detail',params:{id:row.id}}">详情</RouterLink></template></el-table-column></el-table>
 <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10,20,50,100]" :total="total" :disabled="loading" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div></el-card>
 </section></template>
