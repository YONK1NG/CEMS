# Step 03：JWT 与用户管理

前置：Step 01 和 Step 02 已合并，数据库已初始化，健康检查通过。

## 1. 合并

停止 IDEA 服务。将本 ZIP 解压到 CEMS 根目录。仅增加 Java 文件、测试、此说明和 HTTP 测试文件，不覆盖原有文件。不执行 schema 或 seed。

## 2. 配置 JWT 密钥（必须）

在 PowerShell 执行以下命令，自动创建项目外的密钥文件；不需要 mvn 命令。已存在文件时不覆盖：

```powershell
$path = 'E:\ideaProj\cems-jwt.yml'
if (-not (Test-Path $path)) {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    $key = [Convert]::ToBase64String($bytes)
    Set-Content -Path $path -Value ('JWT_SECRET_BASE64: "' + $key + '"') -Encoding ascii
}
```

IDEA → Run → Edit Configurations，选择实际运行的 CemsApplication。Program arguments 增加（不覆盖已有必要参数；若已设置 additional-location，请合并逗号分隔路径）：

```text
--spring.config.additional-location=file:E:/ideaProj/cems-jwt.yml
```

现有 `application.yml` 数据库设置不变。缺失或无效密钥将导致启动失败。密钥文件不要上传或提交。可选：`--spring.profiles.active=dev`（如 dev 配置覆盖数据库设置则先检查）。

## 3. 单元测试

IDEA Maven → Lifecycle → test。新增 10 个测试方法，连同 Step 02 预期共 21 个。无须真实 MySQL（新增测试使用 mock）。本地尚未执行 Maven，实际结果以运行日志为准。

## 4. API 验收

启动 CemsApplication。GET http://127.0.0.1:8080/api/health 应为 200。打开 http://127.0.0.1:8080/doc.html （若文档没有开启，使用 application-dev.yml 的现有文档开关或 HTTP Client）。也可使用 IDEA HTTP Client 逐个执行 backend/requests/step03-auth.http。

所有 seed 演示账号密码为 CemsDemo!2026：demo_student01、demo_staff01、demo_admin。demo_student12 已停用。

| ID | 方法与路径 | 权限 |
|---|---|---|
| AUTH-01 | POST /api/auth/register | 公开 |
| AUTH-02 | POST /api/auth/login | 公开 |
| AUTH-03 | GET /api/auth/me | 已登录 |
| USR-01 | GET /api/users | ADMIN |
| USR-02 | POST /api/users/staff | ADMIN |
| USR-03 | PATCH /api/users/{id}/enabled | ADMIN |
| USR-04 | GET /api/users/student-lookup?username=demo_student01 | STAFF |

登录请求 JSON：`{"username":"demo_student01","password":"CemsDemo!2026"}`。返回 data.token；调用受保护接口时设置 Authorization: Bearer <token>。勿将真实 token 发到聊天或 Git。

HTTP 测试文件中的注册和创建员工会插入测试账号。首次执行用未存在的账号；重复注册应得到 40902。启停测试只针对新增测试学生，最后恢复，不修改 seed 用户。测试完毕后不要重新执行 seed.sql。

## 5. 本地限制

此批为模拟教学环境。没有实现 refresh/logout API、密码重置、生产 HTTPS 与登录限流，符合 V1.0 接口范围；生产部署另行加固。OpenAPI 代码注解仅用于调试，不替代 CEMS_03 契约。不要提交当前含数据库明文密码的 application.yml。
