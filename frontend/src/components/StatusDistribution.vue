<script setup lang="ts">
import { computed } from 'vue'
const props = defineProps<{ title: string; rows: { status: string; label: string; count: number; width: number }[] }>()
const total = computed(() => props.rows.reduce((sum, row) => sum + row.count, 0))
</script>
<template>
  <el-card shadow="never" class="distribution-card">
    <template #header><div class="status-line"><strong>{{ title }}</strong><span class="muted">合计 {{ total }} 单</span></div></template>
    <div v-if="!total" class="muted distribution-empty">区间内暂无订单（全部状态为 0）</div>
    <div v-for="row in rows" :key="row.status" class="distribution-row">
      <span>{{ row.label }}</span>
      <div class="distribution-track" aria-hidden="true"><div class="distribution-fill" :class="{ terminal: ['ARCHIVED','DISPATCHED','SIGNED'].includes(row.status), warning: ['PICKED_UP','REJECTED'].includes(row.status) }" :style="{ width: row.width + '%' }" /></div>
      <strong>{{ row.count }}</strong>
    </div>
    <p class="muted distribution-caption">条形长度按本图最大状态数量缩放；数字为实际订单数量。</p>
  </el-card>
</template>
<style scoped>
.distribution-row{display:grid;grid-template-columns:4.5rem minmax(0,1fr) minmax(2.5rem,auto);gap:12px;align-items:center;margin:15px 0;font-size:14px}
.distribution-row strong{text-align:right;font-variant-numeric:tabular-nums}.distribution-track{height:14px;background:#edf1f6;border-radius:4px;overflow:hidden}.distribution-fill{height:100%;background:#477eae;border-radius:4px}.distribution-fill.terminal{background:#27826e}.distribution-fill.warning{background:#c28b47}.distribution-caption,.distribution-empty{font-size:12px;margin:14px 0 0}
</style>
