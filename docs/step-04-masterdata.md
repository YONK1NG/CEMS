# Step 04 — 快递公司与货架管理

## 安装
停止应用，解压至 CEMS 根目录并合并 backend、docs。全部文件为新增；保留现有 application.yml、JWT 配置、pom.xml 和数据库。IDEA Maven Lifecycle → test，再启动 CemsApplication。新加 11 个 JUnit 测试方法（纯单元测试，不连接 MySQL）。

## 接口
CO-01~04 /api/companies；SH-01~04 /api/shelves。GET 分页、POST 新增（HTTP 201）、PATCH /{id} 改名、PATCH /{id}/enabled 启停。结果统一 MasterVO。管理员全权；员工查询启用公司和货架；学生只查询启用公司。任何非管理员显式传 enabled 返回 40301（角色参数权限不足）；合法 code 精确筛选允许所有具有列表权限的角色。ID 以字符串返回，名称去除首尾空白，编码只允许大写 ASCII 字母、数字、下划线、连字符。固定 id DESC，读事务 REPEATABLE_READ。

## 并发与后续订单模块
CompanyAccess.lockEnabledCompany / ShelfAccess.lockEnabledShelf 使用 MANDATORY 事务传播及 SELECT FOR UPDATE。新收件应在外层事务按 student→company→shelf 加锁；新寄件按其业务要求加锁公司。停用和改名锁同一行，不回写历史订单。重复启停、重复改名保持 updated_at。内部参与者尚未接入订单模块，真实锁竞争、事务传播与回滚需要后续 MySQL 集成测试。

## HTTP 验收
backend/requests/step04-masterdata.http 按顺序运行，前三个请求登录三角色。脚本固定新增 STEP04_CO、STEP04_SH，重跑允许创建返回 40902，并按 code 重新查询 ID。若这些编码已被其他用途占用，先修改文件顶部两个 code 为未使用的专属测试编码。脚本仅修改这两条测试主数据并在最后恢复启用；不删除数据、不修改种子记录。执行后每个主数据表比初始数据多一条（首次测试），原始固定种子行数校验不再适用。未通过 Step 03 登录与权限验收时先修复认证。

## 验证范围
本包按既有 OpenAPI、schema.sql、前两批公共组件及 Step 03 接口实现。不含依赖或配置变更；生成环境未运行 Maven/JUnit、未连接真实 MySQL。
