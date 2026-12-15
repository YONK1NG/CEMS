# Step 07 寄件模块

增量包解压到 CEMS 根目录；不覆盖 Step 01–06 的任何文件，不修改配置、POM 或数据库结构。IDEA Maven Lifecycle → test，启动原运行配置，打开 requests/step07-send.http 按顺序运行；完成后 Navicat 执行 database/step07-verify.sql（只读）。

依赖：此前所有批次、启用学生 demo_student01/demo_student02、员工 demo_staff01、管理员 demo_admin、启用公司 ID=1。脚本每次新建 4 条专用测试寄件单，不修改种子记录；失败或中断的测试订单可能保留。不得在生产环境运行。

预期每轮四条订单：DISPATCHED（记录和日志各5，重量1.250、费用8.50、运单号及寄出时间非空）、CANCELLED（各2）、核验后 REJECTED（各4，重量2.000、费用0.00、运单号为空、returned_count=1）、未收实物 REJECTED（各2，重量费用为空、returned_count=0）。三个 violation_count 应均为0；无记录不能视为测试成功。

实现 SND-01–11；所有写操作以单一 REQUIRED 事务处理订单、业务记录及状态日志；新建先锁学生再锁公司，其余写操作锁寄件单并带前置状态更新。公司停用不影响已存在的寄件单。拒绝时保留已核验重量费用。没有支付或物流到达功能。重复创建无幂等承诺，客户端不得自动重试。

测试：新增13个 JUnit 方法（4个规则测试、9个服务测试），累计预计66个。Mock 测试不等于真实事务回滚/并发验证。Maven 完整编译、JUnit 与 MySQL 测试须在本地执行。
