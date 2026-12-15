<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getSend, sendProgress, sendRecords, acceptSend, verifySend, collectSend, dispatchSend, cancelSend, rejectSend } from '../../api/send'
import { errorMessage } from '../../api/contract'
import { usePagedList } from '../../composables/usePagedList'
import { sendLabels, sendOperationLabels } from '../../types/send'
import type { SendDetailVO, SendProgressVO, SendRecordVO, SendOperation } from '../../types/send'
import { sendOperations, validWeight, validFee, validReject } from '../../utils/send'
import { validId, validText, validTracking } from '../../utils/receive'
const auth=useAuthStore(),route=useRoute(),id=String(route.params.id??'')
const detail=ref<SendDetailVO|null>(null),progress=ref<SendProgressVO[]>([]),error=ref(''),actionError=ref(''),loading=ref(false),busy=ref(false),needsRefresh=ref(false)
const selected=ref<SendOperation|null>(null),remark=ref(''),reason=ref(''),weight=ref(''),fee=ref(''),tracking=ref(''),received=ref(false),returned=ref(false)
const internal=computed(()=>auth.user?.role==='STAFF'||auth.user?.role==='ADMIN')
const operations=computed(()=>detail.value?sendOperations(auth.user?.role,detail.value.status):[])
const records=usePagedList<SendRecordVO>((p,s)=>sendRecords(id,p,s))
const {rows:recordRows,total:recordTotal,page:recordPage,size:recordSize,loading:recordLoading,error:recordError,changePage,changeSize}=records
let alive=true;onBeforeUnmount(()=>{alive=false})
function clearForm(){selected.value=null;remark.value='';reason.value='';weight.value='';fee.value='';tracking.value='';received.value=false;returned.value=false}
function choose(op:SendOperation){clearForm();actionError.value='';selected.value=op;if(op==='reject'&&detail.value?.status==='VERIFIED'){received.value=true;returned.value=false}}
async function load(){if(loading.value)return;loading.value=true;error.value='';detail.value=null;progress.value=[];clearForm();try{if(!validId(id))throw new Error('invalid');const [d,p]=await Promise.all([getSend(id),sendProgress(id)]);if(!alive)return;detail.value=d;progress.value=p;needsRefresh.value=false;if(internal.value)void records.load(true)}catch(cause){if(alive)error.value=validId(id)?errorMessage(cause):'订单 ID 无效'}finally{loading.value=false}}
async function submit(){const op=selected.value,d=detail.value;if(busy.value||needsRefresh.value||!op||!d||!operations.value.includes(op))return;actionError.value='';const note=remark.value.trim();const why=reason.value.trim();if(op==='cancel'||op==='reject'){if(!validText(why,500)){actionError.value='原因须为1–500字符';return}}else if(note&&!validText(note,500)){actionError.value='备注最多500字符';return}
 if(op==='verify'&&(!validWeight(weight.value)||!validFee(fee.value))){actionError.value='重量须大于0且保留3位小数，费用非负且保留2位小数，不能超出数据库精度。';return}
 if(op==='collect'&&!validTracking(tracking.value)){actionError.value='运单号须为1–64位字母、数字、下划线或短横线';return}
 if(op==='reject'&&!validReject(d.status,received.value,returned.value)){actionError.value='已接收实物必须已退还；已核验订单须明确确认接收和退还。';return}
 const action=note?{remark:note}:{};busy.value=true
 try{switch(op){case 'accept':await acceptSend(id,action);break;case 'verify':await verifySend(id,{...action,weightKg:weight.value.trim(),fee:fee.value.trim()});break;case 'collect':await collectSend(id,{...action,trackingNo:tracking.value.trim()});break;case 'dispatch':await dispatchSend(id,action);break;case 'cancel':await cancelSend(id,{reason:why});break;case 'reject':await rejectSend(id,{reason:why,physicalReceived:received.value,parcelReturned:returned.value});break}if(alive){ElMessage.success(`${sendOperationLabels[op]}成功`);await load()}}catch(cause){if(alive){actionError.value=errorMessage(cause);needsRefresh.value=true}}finally{busy.value=false}
}
onMounted(load)
const flag=(v:boolean|null)=>v===null?'—':v?'是':'否'
</script>
<template><section>
 <div class="management-heading"><div><p class="eyebrow">PARCELS / SEND DETAIL</p><h1>寄件详情</h1><p class="muted">订单 ID：{{id}}</p></div><div><el-button :disabled="busy||loading" @click="actionError='';load()">刷新</el-button> <RouterLink v-if="auth.user?.role === 'STAFF' || auth.user?.role === 'ADMIN'" :to="{ name: 'audit', query: { type: 'SEND', id } }" style="margin: 0 10px">业务审计</RouterLink><RouterLink to="/send-orders">返回寄件列表</RouterLink></div></div>
 <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon /><el-skeleton v-if="loading" :rows="6" animated />
 <template v-if="detail"><el-card shadow="never"><template #header><div class="status-line"><span>订单信息</span><el-tag>{{sendLabels[detail.status]}}</el-tag></div></template>
 <el-descriptions :column="2" border><el-descriptions-item label="快递公司">{{detail.companyName}}</el-descriptions-item><el-descriptions-item label="运单号">{{detail.trackingNo??'—'}}</el-descriptions-item><el-descriptions-item label="学生 ID">{{detail.studentId}}</el-descriptions-item><el-descriptions-item label="申请时间">{{detail.createdAt}}</el-descriptions-item><el-descriptions-item label="寄件人">{{detail.senderName}}</el-descriptions-item><el-descriptions-item label="寄件电话">{{detail.senderPhone}}</el-descriptions-item><el-descriptions-item label="寄件地址" :span="2">{{detail.senderAddress}}</el-descriptions-item><el-descriptions-item label="收件人">{{detail.recipientName}}</el-descriptions-item><el-descriptions-item label="收件电话">{{detail.recipientPhone}}</el-descriptions-item><el-descriptions-item label="收件地址" :span="2">{{detail.recipientAddress}}</el-descriptions-item><el-descriptions-item label="物品描述" :span="2">{{detail.itemDescription}}</el-descriptions-item><el-descriptions-item label="重量 (kg)">{{detail.weightKg??'待核验'}}</el-descriptions-item><el-descriptions-item label="费用 (元)">{{detail.fee??'待核验'}}</el-descriptions-item><el-descriptions-item label="寄出时间" :span="2">{{detail.dispatchedAt??'—'}}</el-descriptions-item></el-descriptions></el-card>
 <el-card shadow="never" class="stage-note"><template #header>业务操作</template><el-alert v-if="actionError" :title="actionError" type="error" :closable="false" show-icon class="form-alert" /><p v-if="needsRefresh" class="muted">请刷新详情核对实际状态后再操作，不自动重试。</p><p v-if="!operations.length" class="muted">当前状态及角色无可执行操作。</p>
 <el-button v-for="op in operations" :key="op" :type="op==='reject'||op==='cancel'?'danger':'primary'" :disabled="busy||needsRefresh" @click="choose(op)">{{sendOperationLabels[op]}}</el-button>
 <el-form v-if="selected&&operations.includes(selected)" label-position="top" class="action-form" :disabled="busy||needsRefresh" @submit.prevent="submit">
 <p>请确认业务已实际完成，再提交{{sendOperationLabels[selected]}}操作。</p>
 <template v-if="selected==='verify'"><el-form-item label="重量（kg，三位小数）"><el-input v-model="weight" placeholder="1.250" inputmode="decimal" /></el-form-item><el-form-item label="费用（元，两位小数）"><el-input v-model="fee" placeholder="8.50" inputmode="decimal" /></el-form-item></template>
 <el-form-item v-if="selected==='collect'" label="运单号"><el-input v-model="tracking" maxlength="64" /></el-form-item>
 <template v-if="selected==='cancel'||selected==='reject'"><el-form-item label="原因（内部记录）"><el-input v-model="reason" type="textarea" maxlength="500" /></el-form-item><template v-if="selected==='reject'"><el-form-item><el-checkbox v-model="received" :disabled="detail.status==='VERIFIED'">已接收实物</el-checkbox></el-form-item><el-form-item><el-checkbox v-model="returned">已将实物退还给学生</el-checkbox></el-form-item></template></template>
 <el-form-item v-else label="备注（选填）"><el-input v-model="remark" type="textarea" maxlength="500" /></el-form-item><el-button :disabled="busy" @click="clearForm">取消</el-button><el-button type="primary" native-type="submit" :loading="busy">确认{{sendOperationLabels[selected]}}</el-button></el-form></el-card>
 <el-card shadow="never" class="stage-note"><template #header>业务进度</template><el-timeline v-if="progress.length"><el-timeline-item v-for="(p,i) in progress" :key="i" :timestamp="p.occurredAt">{{sendLabels[p.status]}}</el-timeline-item></el-timeline><el-empty v-else description="暂无状态记录" :image-size="60" /></el-card>
 <el-card v-if="internal" shadow="never" class="stage-note"><template #header>内部业务记录</template><el-alert v-if="recordError" :title="recordError" type="error" :closable="false" /><el-table v-loading="recordLoading" :data="recordRows" row-key="id"><el-table-column prop="action" label="操作" min-width="100" /><el-table-column prop="actorId" label="操作者 ID" min-width="100" /><el-table-column prop="occurredAt" label="时间" min-width="215" /><el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip /><el-table-column label="接收实物" width="100"><template #default="{row}">{{flag(row.physicalReceived)}}</template></el-table-column><el-table-column label="退还实物" width="100"><template #default="{row}">{{flag(row.parcelReturned)}}</template></el-table-column></el-table><div class="management-pagination"><el-pagination :current-page="recordPage" :page-size="recordSize" :total="recordTotal" :page-sizes="[10,20,50,100]" :disabled="recordLoading" layout="total,sizes,prev,pager,next" @current-change="changePage" @size-change="changeSize" /></div></el-card>
 </template></section></template>
<style scoped>.action-form{max-width:650px;margin-top:20px}.el-descriptions{overflow-wrap:anywhere}</style>
