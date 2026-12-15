# 第一步：后端最小工程与数据库探测

基于 CEMS 01–04 V1.0。用户报告 Navicat MySQL 8.3.0、15 表、401 行、25 项一致性检查为零；8.3.0 与原目标 8.0.46 不同，当前仅作为本地开发实测环境使用。未修改 SQL、API 路径或业务规则。不使用 Docker。

## 放置与启动

将 ZIP 中 backend/、docs/ 合并至现有 CEMS 根目录；不要覆盖已有 database/ 或设计文件。若 backend 已有代码，先对比再合并。
IDEA 打开 backend/pom.xml（作为 Maven 项目），Project SDK 选择 JDK 21。
Run > Edit Configurations 创建 Spring Boot/Application 配置，Main class 为 com.cems.CemsApplication，环境变量：

- SPRING_PROFILES_ACTIVE=dev
- DB_URL=jdbc:mysql://127.0.0.1:3306/cems?connectionTimeZone=%2B08:00&forceConnectionTimeZoneToSession=true&characterEncoding=UTF-8
- DB_USERNAME=你的本地 MySQL 应用账号
- DB_PASSWORD=该账号的真实密码（只在本地填写，不提交或发送给助手）

建议通过 Navicat 用管理员账户创建专用 cems_app 用户，限定本机连接并授予 cems.* 的 SELECT、INSERT、UPDATE 权限；不要给 DROP、ALTER 或 DELETE 权限。此阶段仅 SELECT 1；后续新增业务可能需要进一步审查权限。不要删除现有数据库或重复运行 seed。

在 IDEA 的 Terminal 进入 backend 执行 `mvn clean verify`，再运行 CemsApplication；也可在 IDEA Maven 工具窗口执行 clean 和 verify。检查 http://127.0.0.1:8080/api/health，应为 HTTP 200 和 {"code":200,"message":"success","data":{"status":"UP"}}；dev 文档 http://127.0.0.1:8080/doc.html 与 /v3/api-docs。

## 交付边界

本批仅实现 SYS-01、最小 Result、启动配置及四个 MockMvc 测试。17 个公共错误码、JWT、全局异常、严格 JSON 和分页等下一批实现；健康接口局部错误处理届时统一重构。暂不开放其他业务接口。仅本机监听；不部署公网。

依赖目标沿用 CEMS 04，不代表已经解析。Maven Wrapper 尚未生成，使用你本机的 Maven 3.9.x。当前生成环境无 Maven 或可用依赖缓存，未运行编译、测试或启动。若构建报错，将错误文本（脱敏）提供给助手，先修复再继续。G0 尚未完成。
