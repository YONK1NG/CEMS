# Step 10A 系统验收（本地开发环境）

## 运行前
- 将 ZIP 解压到 CEMS 根目录。不会替换业务源代码、pom.xml、package.json、配置文件、原有 SQL。
- 在 Navicat 备份 cems；不重跑 schema.sql 或 seed.sql。测试新增记录并保留作为证据，不删除历史记录。只在个人本地测试库操作，不在生产库使用。
- 保持 MySQL83、IDEA 启动的 Spring Boot（8080）运行；前端可继续运行，但测试时不要在页面操作订单或修改主数据。保持超期阈值 72 小时及系统时钟稳定。
- 需要已启用且密码未修改的 demo_admin、demo_staff01、demo_staff02、demo_student01、demo_student02。若你改过这些演示账号，先在自己的本地测试环境恢复可用状态，不要把真实密码或 JWT 发送给别人。
- 已安装 Node.js 22，无额外 npm 依赖。本脚本使用固定 localhost 8080，不调用外部服务。

## 1. 主验收（必做）
在 PowerShell 或 IDEA Terminal：
```powershell
cd E:\ideaProj\CEMS
node backend/requests/acceptance/run.mjs
```
逐个断言打印 PASS/FAIL，首个失败停止，返回退出码 1，不会自动重试 POST。成功时退出码 0。JSON 在 docs/api-test/results/normal-*.json，含运行时间、测试断言、HTTP/业务码、并发双方返回码、生成单据 ID、接口覆盖清单，不写入 JWT、密码、取件码或完整响应。主脚本覆盖全部 49 个契约路径的正常/异常请求，预期 48 个至少成功一次，EXC-05 正常提醒需专项测试。

主脚本创建一名临时学生、一名临时员工、测试公司与货架、收件/寄件订单及关联异常，并为 demo_student01 新建一张独立超期专项订单。临时账号密码随机、运行结束停用；若提前失败，临时账号可能尚未停用，可用管理员 UI 按报告中的 ID 停用，不要删除。所有新增数据保留，原始种子记录不被更新。公司及货架保持启用。再次运行产生新标识，避免固定编码冲突。请勿并行启动多份主脚本。

## 2. 全局数据库验收（必做）
Navicat 打开 database/verify.sql（之前交付的原脚本），执行全部查询。所有 violation_count 应为 0。初始表行数 401 已不适用。然后打开 database/step10-verify.sql，将 @tag 改为 normal 报告的 tag，执行。

- 主收件：ARCHIVED / code_cleared=1 / log_count=5 / first_count=1 / signed_count=1；锁定员工 failed_count=5。
- 地址异常：RESOLVED，3 条处理记录与 3 条状态日志。
- MAIN 寄件：DISPATCHED，5/5 条记录/日志；DUP：REJECTED，4/4；CANCEL：CANCELLED，2/2；RACE：CANCELLED 2/2 或 REJECTED 3/3（受理胜出后主动拒收）。
- 报告含统计快照指标；如需要与 SQL 对比，停止其他业务操作，注意超期时钟边界及固定 72h 阈值。统计接口各自建立快照。

## 3. 超期专项（建议；会修改一张专用测试订单的时间戳）
主报告成功后，记下 `overdueReceiveId`（脚本末尾也会显示）。不操作该测试订单。备份数据库后，在 Navicat 打开 database/step10-overdue-prepare.sql，把 @fixture_id=0 改为这个 ID。在同一个查询会话执行全部 SQL，必须看到 fixture_prepared=1 且所有 SQL 均无报错；然后在同一查询会话单独执行 COMMIT;。若失败或为0，在同一会话执行 ROLLBACK;，停止，不运行后续专项。脚本不会自动提交。该脚本只接受尚未取件、无异常、未读首次通知、指定前缀的专用订单，并将入库、通知、日志时间同步回拨七天，不操作种子订单。保持 72 小时默认阈值。

然后（替换 123 为你实际 ID）：
```powershell
node backend/requests/acceptance/run.mjs overdue 123
```
检查两次提醒、首次通知时间不变、成功取件自动结案、学生签收及归档。报告：overdue-*.json。该专项只能对同一张准备好的订单成功执行一次；重跑需新建主测试订单。再次运行只读 verify.sql 和 step10-verify.sql（填写 @overdue_id）。最终主报告与超期报告的 successful 集合并集预期 49/49，而不是单个文件的成功覆盖都为49。

## 4. 真实事务回滚专项（建议；仅本地备份后的测试库）
不是仅测试参数校验：收件通知事务实际先 UPDATE receive_order，再 INSERT notification，最后 INSERT receive_status_log。通过临时触发器仅让 S10-FAULT-* 新测试订单的最后一个 INSERT 违反现有 CHECK 约束，验证前两个写入回滚。不改变正常订单或表结构。若账号没有 CREATE TRIGGER 权限，记录此项未执行，不降低数据库安全设置。执行期间不要操作其他页面。

1. 在 Navicat 执行 database/step10-fault-install.sql，确认显示 cems_step10_fault_notify；若已存在先确认来源，不直接覆盖。
2. PowerShell：`node backend/requests/acceptance/run.mjs fault`。
3. **无论结果是否通过，立即在 Navicat 执行 database/step10-fault-remove.sql，确认 SHOW TRIGGERS 返回空。**
4. 检查 fault-*.json。预期故障请求 HTTP 500 / 50001，其余校验为 PASS：订单仍为 IN_STOCK，首次通知为 NULL，通知 0 条，状态日志仅 CREATE 1 条。填写 @fault_id 运行 step10-verify.sql 独立检查数据库。

如果安装失败或没有触发错误，不得标记为真实回滚通过。触发器是测试设施，不能提交到生产初始化脚本或最终部署环境。

## 5. 单元测试及前端回归（必做）
- IDEA Maven → Lifecycle → clean，再 test，保存实际 Tests run 和 BUILD SUCCESS 输出（预计此前交付 76 个方法，实际数量以 Maven 为准）。
- 前端终端：`cd E:\ideaProj\CEMS\frontend`，依次 `npm run typecheck`、`npm run test`、`npm run build`。若 PowerShell 限制 npm.ps1，使用 npm.cmd。预计 57 个测试方法，以实际输出为准。
- 浏览器检查三角色、页面刷新、403 路由、完整收件与寄件操作、统计及审计跳转。自动 HTTP 测试不能替代浏览器 UI 验收。可用 docs/api-test/browser-checklist.md 记录真实结果。
- 测试并发是客户端同时发起请求，验证竞争结果和日志唯一性，不保证每次服务器线程严格重叠；不是压测或形式化并发证明。需要更强证据可多次重复，勿并行多个脚本。
- 不把任何测试结果提前写成 PASS。保留日志及实际截图，先遮挡真实密钥、Token、数据库密码和取件码。
