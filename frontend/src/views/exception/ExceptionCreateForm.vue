<script setup lang="ts">
import { ref, computed, watch, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { getReceive } from '../../api/receive'
import { createException } from '../../api/exception'
import { errorMessage } from '../../api/contract'
import { validId, validText } from '../../utils/receive'
import { canRegister } from '../../utils/exception'
import { receiveLabels, exceptionLabels } from '../../types/receive'
import type { ReceiveDetailVO, ExceptionType } from '../../types/receive'
const emit=defineEmits<{(e:'created',id:string):void;(e:'cancel'):void}>()
const id=ref(''), parent=ref<ReceiveDetailVO|null>(null), type=ref<ExceptionType>('ADDRESS_ERROR'), reason=ref(''), error=ref(''), loading=ref(false), saving=ref(false)
let seq=0, alive=true
watch(id,()=>{seq++;parent.value=null;loading.value=false})
onBeforeUnmount(()=>{alive=false;seq++})
const ready=computed(()=>parent.value!==null&&parent.value.id===id.value.trim()&&canRegister(type.value,parent.value))
async function lookup(){if(saving.value)return;const key=id.value.trim();if(!validId(key)){error.value='请输入有效收件订单 ID';return}const current=++seq;parent.value=null;loading.value=true;error.value='';try{const result=await getReceive(key);if(current===seq)parent.value=result}catch(cause){if(current===seq)error.value=errorMessage(cause)}finally{if(current===seq)loading.value=false}}
async function submit(){if(saving.value||!ready.value||!parent.value)return;error.value='';if(!validText(reason.value,500)){error.value='原因须为1–500字符';return}saving.value=true;try{const result=await createException({receiveOrderId:parent.value.id,type:type.value,reason:reason.value.trim()});if(alive){ElMessage.success('异常登记成功');emit('created',result.id)}}catch(cause){if(alive)error.value=errorMessage(cause)}finally{saving.value=false}}
</script>
<template>
 <el-card shadow="never" class="create-card"><template #header>登记异常工单</template>
 <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon class="form-alert" />
 <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
 <el-form-item label="收件订单 ID（可在收件详情查看）"><div class="lookup"><el-input v-model="id" @keydown.enter.prevent="lookup" /><el-button :loading="loading" @click="lookup">核对收件订单</el-button></div></el-form-item>
 <el-descriptions v-if="parent" :column="2" border class="form-alert"><el-descriptions-item label="运单号">{{parent.trackingNo}}</el-descriptions-item><el-descriptions-item label="收件状态">{{receiveLabels[parent.status]}}</el-descriptions-item><el-descriptions-item label="当前超期">{{parent.overdue?'是':'否'}}</el-descriptions-item><el-descriptions-item label="未结异常">{{parent.activeExceptionTypes.map(t=>exceptionLabels[t]).join('、')||'无'}}</el-descriptions-item></el-descriptions>
 <el-form-item label="异常类型"><el-select v-model="type"><el-option v-for="(label,key) in exceptionLabels" :key="key" :label="label" :value="key" /></el-select></el-form-item>
 <el-alert v-if="parent&&!ready" title="当前订单不满足该类型的登记条件，或已存在同类型未结工单。" type="warning" :closable="false" show-icon class="form-alert" />
 <el-form-item label="异常原因（内部记录）"><el-input v-model="reason" type="textarea" :rows="3" maxlength="500" /></el-form-item>
 <el-button :disabled="saving" @click="emit('cancel')">取消</el-button><el-button type="primary" native-type="submit" :loading="saving" :disabled="!ready||loading">登记异常</el-button>
 </el-form></el-card>
</template>
<style scoped>.create-card{margin-bottom:20px}.lookup{display:flex;gap:8px;width:100%}</style>
