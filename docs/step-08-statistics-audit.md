# Step 08 — 统计与审计

## 安装
解压合并至 CEMS 根目录。本批全部为新增文件，无需修改 pom.xml、application.yml、JWT 文件或数据库。IDEA Maven Lifecycle → test，然后启动 CemsApplication。预计新增 10 个 JUnit 测试方法（前七批完整时累计 76）。

## 接口
- GET /api/statistics/overview?from=2000-01-01&to=2099-01-01
- GET /api/statistics/status-distribution?from=2000-01-01&to=2099-01-01
- GET /api/audit/RECEIVE/1?page=1&size=10（另支持 SEND、EXCEPTION）

三者仅 STAFF、ADMIN。日期必填、左闭右开，业务时区 Asia/Shanghai。统计查询使用 REPEATABLE READ 只读事务；超期及待签收为全库当前指标，区间入库、寄件申请、寄出分别依 created_at、created_at、dispatched_at 筛选。签收率按区间入库且当前已签/归档计数，百分比两位小数 HALF_UP。状态分布按创建日期区间、当前状态分组，补齐枚举零值。每个接口单独建立快照，跨接口请求不保证同一快照。

审计只查询三种固定表及父单，按 occurred_at,id 升序分页，不暴露取件码或密码；备注沿用已有内部状态日志内容。不存在父单返回 40401。学生拒绝访问。所有 ID 字符串。

## 验收
运行 requests/step08-statistics-audit.http，按顺序登录并执行只读请求。预置种子 ID 1 的三类单据须存在；日期区间 2099-01-01 至 2099-01-02 假定无测试数据。测试不创建业务记录。然后在 Navicat 执行 database/step08-verify.sql，对比 API 与 SQL 的实际数量。不要硬编码初始种子数量，因为前面阶段可能新增订单。核对时应停止其他写操作；超期临界时间用 API asOf 复现。

## 验证边界
本批不包含前端、真实并发集成测试或全量项目验收；本地 Maven 和 MySQL 结果以实际运行输出为准。
