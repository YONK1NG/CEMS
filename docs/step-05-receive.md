# Step 05 收件与通知模块

合并到 CEMS 根目录；不替换现有文件，不改 YAML、pom 或数据库结构。保留项目外 JWT 密钥。

实现 REC-01～09、MSG-01～02。内部增加 StatusLogPort、ReceiveRowAccess、ExceptionParticipant、NotificationWriter，后续异常、寄件模块复用。异常工单外部接口仍在 Step 06。

## 测试
1. IDEA Maven Lifecycle test；预计新增 12 个测试方法，累计数量取决于前批代码是否完整。
2. 启动 CemsApplication，检查 GET /api/health。
3. 打开 backend/requests/step05-receive.http 按顺序执行。使用现有预置学生、员工、管理员账号；每轮登录员工时生成新运单号；测试会写入一个新收件订单、通知、取件记录和日志。错误取件码第 1～4 次 42201，第 5 次 42901；员工 2 可以核验成功，不需等十分钟。测试运行结果含取件码与 Token，勿分享。
4. Navicat 执行 database/step05-verify.sql；完整执行的订单预期 ARCHIVED、code_cleared=1、log_count=5、first_count=1、signed_count=1。未跑完的历史测试行可能不符合此预期。

## 边界与实现决策
- CEMS_OVERDUE_HOURS 默认 72；无需新增配置。查询 count 与 records 同一 REPEATABLE_READ 事务。
- 主订单行先锁，未结异常按 ID 锁，再锁员工/订单的尝试记录，写记录与状态日志。失败计数通过事务返回值提交后抛业务错误。入库码冲突通过独立事务重试最多 10 次，重复运单不重试；依据 MySQL 返回的唯一索引名称区分，未知约束错误不吞掉。
- 消息由固定模板生成，不写取件码；用户进度只返回状态和时间。HTTP 测试文件只用模拟账号。
- 当前环境无 Maven 与运行中的 MySQL；仅静态语法检查及纯 Java 策略测试，不代表完整编译、并发和集成测试通过。
