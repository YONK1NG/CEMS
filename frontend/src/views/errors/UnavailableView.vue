<script setup lang="ts">
import { useRoute } from 'vue-router'
import { safeRedirect } from '../../utils/access'
const route = useRoute()
</script>
<template><main class="error-page"><el-result icon="warning" title="服务暂不可用" sub-title="无法验证当前会话，请检查后端或网络。现有登录状态不会因网络失败而清除。"><template #extra><RouterLink :to="safeRedirect(route.query.redirect)"><el-button type="primary">重新检查</el-button></RouterLink><RouterLink to="/login"><el-button>返回登录</el-button></RouterLink></template></el-result></main></template>
