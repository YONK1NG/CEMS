<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { listNotifications, readNotification } from '../../api/receive'
import { errorMessage } from '../../api/contract'
import { usePagedList } from '../../composables/usePagedList'
import { notificationLabels } from '../../types/receive'
import type { NotificationVO } from '../../types/receive'
const unread = ref<''|'true'|'false'>(''); let applied: boolean|undefined
const changing = ref(false), actionError = ref(''); let alive = true
const {rows,total,page,size,loading,error,load,changePage,changeSize} = usePagedList<NotificationVO>((p,s)=>listNotifications({page:p,size:s,unread:applied}))
function search(){ applied=unread.value===''?undefined:unread.value==='true'; actionError.value=''; void load(true) }
async function mark(row:NotificationVO){
  if(changing.value || row.readAt) return
  changing.value=true; actionError.value=''
  try { await readNotification(row.id); if(alive){ ElMessage.success('已标记为已读'); await load() } }
  catch(cause){ if(alive) actionError.value=errorMessage(cause) }
  finally {changing.value=false}
}
onMounted(()=>load()); onBeforeUnmount(()=>{alive=false})
</script>
<template>
  <section>
    <div class="management-heading"><div><p class="eyebrow">WORKSPACE / MESSAGES</p><h1>站内消息</h1><p class="muted">查收首次取件通知、超期提醒与地址修正通知。</p></div></div>
    <el-card shadow="never">
      <form class="management-filter" @submit.prevent="search"><label>阅读状态<el-select v-model="unread"><el-option label="全部" value="" /><el-option label="未读" value="true" /><el-option label="已读" value="false" /></el-select></label><el-button type="primary" native-type="submit" :disabled="changing">查询</el-button><el-button :disabled="changing" @click="load()">刷新</el-button></form>
      <el-alert v-if="error || actionError" :title="error || actionError" type="error" :closable="false" show-icon />
      <div v-loading="loading" class="message-list">
        <el-empty v-if="!rows.length && !loading" description="暂无消息" :image-size="80" />
        <article v-for="row in rows" :key="row.id" class="message-row">
          <div class="status-line"><div><strong>{{ row.title }}</strong> <el-tag size="small" :type="row.readAt?'info':'primary'">{{ row.readAt?'已读':'未读' }}</el-tag></div><span class="muted">{{ row.createdAt }}</span></div>
          <p class="muted">{{ notificationLabels[row.kind] }} · 订单 #{{ row.receiveOrderId }}</p><p class="message-content">{{ row.content }}</p>
          <div class="status-line"><RouterLink :to="{name:'receive-detail',params:{id:row.receiveOrderId}}">查看关联收件</RouterLink><el-button v-if="!row.readAt" size="small" :disabled="changing || loading" @click="mark(row)">标记已读</el-button><span v-else class="muted">已读于 {{ row.readAt }}</span></div>
        </article>
      </div>
      <div class="management-pagination"><el-pagination :current-page="page" :page-size="size" :page-sizes="[10,20,50,100]" :total="total" :disabled="loading || changing" layout="total, sizes, prev, pager, next" @current-change="changePage" @size-change="changeSize" /></div>
    </el-card>
  </section>
</template>
<style scoped>
.message-list { min-height:100px; }.message-row { padding:18px 0; border-bottom:1px solid #e0e6ef; }.message-row:last-child { border-bottom:0; }.message-content { white-space:pre-wrap; overflow-wrap:anywhere; }.message-row .muted { font-size:13px; }
</style>
