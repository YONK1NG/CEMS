<script setup lang="ts">
import { reactive, ref, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import MasterPicker from '../../components/MasterPicker.vue'
import { createSend } from '../../api/send'
import { errorMessage } from '../../api/contract'
import { emptySend, validSend } from '../../utils/send'
const emit = defineEmits<{(e:'created',id:string):void;(e:'cancel'):void}>()
const form=reactive(emptySend()), saving=ref(false), error=ref('')
let alive=true; onBeforeUnmount(()=>{alive=false})
async function submit(){
 if(saving.value)return
 error.value=''
 if(!validSend(form)){error.value='请选择快递公司，填写完整寄件与收件信息（姓名最多64字符、电话最多32字符、地址和物品最多255字符）。';return}
 saving.value=true
 try{const result=await createSend({companyId:form.companyId,senderName:form.senderName.trim(),senderPhone:form.senderPhone.trim(),senderAddress:form.senderAddress.trim(),recipientName:form.recipientName.trim(),recipientPhone:form.recipientPhone.trim(),recipientAddress:form.recipientAddress.trim(),itemDescription:form.itemDescription.trim()});if(alive){ElMessage.success('寄件申请已提交');emit('created',result.id)}}catch(cause){if(alive)error.value=errorMessage(cause)}finally{saving.value=false}
}
</script>
<template>
 <el-card shadow="never" class="create-card"><template #header>新建寄件申请</template>
 <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon class="form-alert" />
 <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
 <el-form-item label="快递公司"><MasterPicker v-model="form.companyId" kind="companies" :disabled="saving" /></el-form-item>
 <div class="form-grid"><div><h3>寄件人</h3><el-form-item label="姓名"><el-input v-model="form.senderName" maxlength="64" /></el-form-item><el-form-item label="联系电话"><el-input v-model="form.senderPhone" maxlength="32" /></el-form-item><el-form-item label="地址"><el-input v-model="form.senderAddress" type="textarea" :rows="3" maxlength="255" /></el-form-item></div>
 <div><h3>收件人</h3><el-form-item label="姓名"><el-input v-model="form.recipientName" maxlength="64" /></el-form-item><el-form-item label="联系电话"><el-input v-model="form.recipientPhone" maxlength="32" /></el-form-item><el-form-item label="地址"><el-input v-model="form.recipientAddress" type="textarea" :rows="3" maxlength="255" /></el-form-item></div></div>
 <el-form-item label="物品描述"><el-input v-model="form.itemDescription" type="textarea" :rows="2" maxlength="255" /></el-form-item>
 <p class="muted">重量和费用由工作人员后续核验，本系统不进行实际支付。</p>
 <el-button :disabled="saving" @click="emit('cancel')">取消</el-button><el-button type="primary" native-type="submit" :loading="saving">提交申请</el-button>
 </el-form></el-card>
</template>
<style scoped>.create-card{margin-bottom:20px}.form-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:24px}@media(max-width:820px){.form-grid{grid-template-columns:1fr}}</style>
