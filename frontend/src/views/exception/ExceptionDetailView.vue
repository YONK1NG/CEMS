<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getException, exceptionProgress, exceptionRecords, startException, remindException, resolveAddress } from '../../api/exception'
import { getReceive } from '../../api/receive'
import { errorMessage } from '../../api/contract'
import { usePagedList } from '../../composables/usePagedList'
import { exceptionStatusLabels, exceptionOperationLabels } from '../../types/exception'
import { receiveLabels, exceptionLabels } from '../../types/receive'
import type { ReceiveDetailVO } from '../../types/receive'
import type { ExceptionVO, ExceptionProgressVO, ExceptionRecordVO, ExceptionOperation } from '../../types/exception'
import { exceptionOperations } from '../../utils/exception'
import { validId, validText } from '../../utils/receive'
const auth=useAuthStore(),route=useRoute(),id=String(route.params.id??'')
const detail=ref<ExceptionVO|null>(null),parent=ref<ReceiveDetailVO|null>(null),progress=ref<ExceptionProgressVO[]>([]),error=ref(''),parentError=ref(''),actionError=ref(''),loading=ref(false),busy=ref(false),needsRefresh=ref(false)
const selected=ref<ExceptionOperation|null>(null),remark=ref(''),address=ref(''),summary=ref('')
const internal=computed(()=>auth.user?.role==='STAFF'||auth.user?.role==='ADMIN')
const operations=computed(()=>detail.value?exceptionOperations(auth.user?.role,detail.value,parent.value):[])
const records=usePagedList<ExceptionRecordVO>((p,s)=>exceptionRecords(id,p,s))
const {rows:recordRows,total:recordTotal,page:recordPage,size:recordSize,loading:recordLoading,error:recordError,changePage,changeSize}=records
let alive=true;onBeforeUnmount(()=>{alive=false})
function clearForm(){selected.value=null;remark.value='';address.value='';summary.value=''}
function choose(op:ExceptionOperation){clearForm();actionError.value='';selected.value=op}
async function load(){if(loading.value)return;loading.value=true;error.value='';parentError.value='';detail.value=null;parent.value=null;progress.value=[];clearForm();try{if(!validId(id))throw new Error('invalid');const [d,p]=await Promise.all([getException(id),exceptionProgress(id)]);if(!alive)return;detail.value=d;progress.value=p;needsRefresh.value=false;if(internal.value){void records.load(true);try{const r=await getReceive(d.receiveOrderId);if(alive)parent.value=r}catch(cause){if(alive)parentError.value=errorMessage(cause)}}}catch(cause){if(alive)error.value=validId(id)?errorMessage(cause):'异常 ID 无效'}finally{loading.value=false}}
async function submit(){const op=selected.value;if(busy.value||needsRefresh.value||loading.value||!op||!operations.value.includes(op))return;actionError.value='';const note=remark.value.trim();if(op==='resolve-address'){if(!validText(address.value,255)||!validText(summary.value,255)||!validText(note,500)||address.value.trim()===parent.value?.address){actionError.value='须填写不同的新地址、学生可见结案摘要及内部备注（255/255/500字符以内）';return}}else if(note&&!validText(note,500)){actionError.value='备注最多500字符';return}
 busy.value=true;const action=note?{remark:note}:{}
 try{if(op==='start')await startException(id,action);else if(op==='remind')await remindException(id,action);else await resolveAddress(id,{newAddress:address.value.trim(),resultSummary:summary.value.trim(),remark:note});if(alive){ElMessage.success(`${exceptionOperationLabels[op]}成功`);await load()}}catch(cause){if(alive){actionError.value=errorMessage(cause);needsRefresh.value=true}}finally{busy.value=false}
}
onMounted(load)
</script>
<template><section>
 <div class="management-heading"><div><p class="eyebrow">PARCELS / EXCEPTION DETAIL</p><h1>异常详情</h1><p class="muted">异常 ID：{{id}}</p></div><div><el-button :disabled="busy||loading" @click="actionError='';load()">刷新</el-button> <RouterLink v-if="auth.user?.role === 'STAFF' || auth.user?.role === 'ADMIN'" :to="{ name: 'audit', query: { type: 'EXCEPTION', id } }" style="margin: 0 10px">业务审计</RouterLink><RouterLink to="/exception-orders">返回异常列表</RouterLink></div></div>
 <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon /><el-skeleton v-if="loading" :rows="5" animated />
 <template v-if="detail"><el-card shadow="never"><template #header><div class="status-line"><span>异常信息</span><el-tag>{{exceptionStatusLabels[detail.status]}}</el-tag></div></template>
 <el-descriptions :column="2" border><el-descriptions-item label="异常类型">{{exceptionLabels[detail.type]}}</el-descriptions-item><el-descriptions-item label="关联收件"><RouterLink :to="{name:'receive-detail',params:{id:detail.receiveOrderId}}">订单 #{{detail.receiveOrderId}}</RouterLink></el-descriptions-item><el-descriptions-item label="登记时间">{{detail.openedAt}}</el-descriptions-item><el-descriptions-item label="结案时间">{{detail.resolvedAt??'—'}}</el-descriptions-item><el-descriptions-item label="结案摘要（学生可见）" :span="2">{{detail.resultSummary??'—'}}</el-descriptions-item></el-descriptions>
 <el-alert v-if="parentError" :title="parentError" type="warning" :closable="false" class="form-alert" />
 <el-descriptions v-if="parent&&internal" :column="2" border class="form-alert"><el-descriptions-item label="收件状态">{{receiveLabels[parent.status]}}</el-descriptions-item><el-descriptions-item label="未结异常">{{parent.activeExceptionTypes.map(t=>exceptionLabels[t]).join('、')||'无'}}</el-descriptions-item><el-descriptions-item label="当前地址" :span="2">{{parent.address}}</el-descriptions-item></el-descriptions></el-card>
 <el-card v-if="internal" shadow="never" class="stage-note"><template #header>业务操作</template><el-alert v-if="actionError" :title="actionError" type="error" :closable="false" show-icon class="form-alert" /><p v-if="needsRefresh" class="muted">请刷新核对实际状态后再操作，不自动重试。</p>
 <p v-if="detail.type==='OVERDUE'" class="muted">超期提醒不会重置首次通知时间。收件成功取件后自动结案。</p><el-alert v-if="detail.type==='OVERDUE'&&parent?.activeExceptionTypes.includes('ADDRESS_ERROR')" title="存在未结地址异常，超期提醒被阻断。" type="warning" :closable="false" class="form-alert" />
 <p v-if="!operations.length" class="muted">当前状态及角色无可执行操作。</p><el-button v-for="op in operations" :key="op" type="primary" :disabled="busy||loading||needsRefresh" @click="choose(op)">{{exceptionOperationLabels[op]}}</el-button>
 <el-form v-if="selected&&operations.includes(selected)" label-position="top" class="action-form" :disabled="busy||loading||needsRefresh" @submit.prevent="submit"><p>确认执行{{exceptionOperationLabels[selected]}}。</p><template v-if="selected==='resolve-address'"><el-form-item label="新地址"><el-input v-model="address" type="textarea" maxlength="255" /></el-form-item><el-form-item label="结案摘要（学生可见，请勿填写内部备注）"><el-input v-model="summary" type="textarea" maxlength="255" /></el-form-item></template><el-form-item :label="selected==='resolve-address'?'内部处理备注（必填）':'内部备注（选填）'"><el-input v-model="remark" type="textarea" maxlength="500" /></el-form-item><el-button :disabled="busy" @click="clearForm">取消</el-button><el-button type="primary" native-type="submit" :loading="busy">确认{{exceptionOperationLabels[selected]}}</el-button></el-form></el-card>
 <el-card shadow="never" class="stage-note"><template #header>异常进度</template><el-timeline v-if="progress.length"><el-timeline-item v-for="(p,i) in progress" :key="i" :timestamp="p.occurredAt">{{exceptionStatusLabels[p.status]}}</el-timeline-item></el-timeline><el-empty v-else description="暂无状态记录" :image-size="60" /></el-card>
 <el-card v-if="internal" shadow="never" class="stage-note"><template #header>内部处理记录</template><el-alert v-if="recordError" :title="recordError" type="error" :closable="false" /><el-table v-loading="recordLoading" :data="recordRows" row-key="id"><el-table-column prop="action" label="操作" min-width="120" /><el-table-column prop="actorId" label="操作者 ID" min-width="100" /><el-table-column prop="occurredAt" label="时间" min-width="215" /><el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip /><el-table-column prop="oldAddress" label="原地址" min-width="150" show-overflow-tooltip /><el-table-column prop="newAddress" label="新地址" min-width="150" show-overflow-tooltip /><el-table-column prop="notificationId" label="通知 ID" min-width="100" /></el-table><div class="management-pagination"><el-pagination :current-page="recordPage" :page-size="recordSize" :total="recordTotal" :page-sizes="[10,20,50,100]" :disabled="recordLoading" layout="total,sizes,prev,pager,next" @current-change="changePage" @size-change="changeSize" /></div></el-card>
 </template></section></template>
<style scoped>.action-form{max-width:650px;margin-top:20px}.el-descriptions{overflow-wrap:anywhere}</style>
