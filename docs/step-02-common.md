# Step 02 — 公共组件

## 合并方式
关闭运行中的后端，把压缩包内 backend/ 和 docs/ 合并到 CEMS 根目录，允许覆盖 4 个已存在的 Java 文件（Result、HealthController、HealthService、HealthControllerTest）。不要删除现有目录。未包含 pom.xml 或任何 application*.yml，不改变当前已成功的数据库配置。

## 验收
1. IDEA Maven -> Lifecycle -> test（双击），检查 Tests run / Failures / Errors。无需 PowerShell mvn。本批无新增 Maven 依赖，若 IDEA 未显示新增类，可同步项目。
2. 运行现有 CemsApplication 配置，访问 http://127.0.0.1:8080/api/health，预期 HTTP 200，code=200，data.status=UP。
3. 访问 http://127.0.0.1:8080/api/health?unknown=1，预期 HTTP 400，code=40001，data=null。
4. 访问 http://127.0.0.1:8080/api/health?x=1&x=2，预期 HTTP 400，code=40001。
5. 不必停止 MySQL；503 和 500 路径用 MockMvc 模拟验证。

## 边界
- DTO 的必填、非密码 trim、长度、ID、定点值由具体 DTO/Service 调用公共校验；严格 JSON token 已全局配置。查询参数的允许名单由各 Controller 显式声明；本批只接入 health。ID 输出通过 IdCodec.formatId，时间输出通过 BusinessClock.toApiTime，禁止直接暴露 Entity；不全局把 Long 转字符串，因为统计和分页 total 是 JSON 数字。
- 422/429 错误数据与 Retry-After 工厂已准备，取件事务必须先提交失败计数，再在事务外转成业务异常。
- 405/415 等框架协议错误保留 HTTP 状态；不凭空新增业务码。
- JWT、角色校验、用户上下文、业务日志、真实分页 SQL 属于后续批次；当前只开放 health，没有新增业务 API。
- 不要提交含真实密码的 application.yml 或 IDEA 运行配置。当前本地明文配置是临时调试措施；后续恢复外部配置并轮换密码。在此之前不要 git add -A。
- 本地生成环境没有 Maven 或依赖缓存，Java 框架代码与 JUnit 测试尚未实际编译执行，以你的 IDEA 结果为准。
