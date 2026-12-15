# Step 09E — 运营统计与业务审计

将压缩包根目录的 frontend、docs 合并至 CEMS，替换同名文件。不修改 package.json、package-lock.json 或后端配置。不需要 npm install。

## 本地运行

后端保持运行，停止 Vite 后合并文件，在 frontend 执行：

```powershell
npm run typecheck
npm run test
npm run build
npm run dev
```

如果 PowerShell 禁止 npm.ps1，请用 npm.cmd 代替 npm。

## 验收

1. 使用 demo_admin 或 demo_staff01 登录（种子密码 CemsDemo!2026），首页显示运营概览，默认上海时区最近30个自然日（含今天）。起止日均必填，结束日不含。
2. 对比 /api/statistics/overview、/api/statistics/status-distribution 与 Navicat step08-verify.sql 的实际口径，确保超期/待签收为全库实时值；不要将初始种子数作为固定期望。两个接口分别有快照时间。
3. 选择过去无订单的日期区间，签收率为0.00%，状态分布全0，但实时待办可能非0。图形条宽为相对最大值，非比例百分比。
4. 进入业务审计，分别查询 RECEIVE/1、SEND/1、EXCEPTION/1。验证日志时间升序、首次 fromStatus 为空、分页、原单跳转及详情页中的审计入口。实际结果以数据库为准。
5. 使用 demo_student01 登录，只能看到学生工作台；无审计菜单，手动访问 /audit 跳转无权限。学生首页不发运营统计请求。
6. 后端停止时，统计错误应显示错误提示而非虚构零值。重新启动后手动刷新。

本批新增10个 Vitest 测试，上一批47个为计划累计数量；以本地输出为准。尚未实际执行完整 Vue 构建或浏览器联调。
