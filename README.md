# CEMS - Campus Express Management System

校园快递收发与异常签收平台

基于 Spring Boot 3、MyBatis-Plus、MySQL 和 Vue 3 实现的前后端分离校园快递管理系统。

## 项目简介

CEMS 面向校园快递驿站业务场景，提供收件入库、取件通知、取件核验、确认签收、寄件管理、异常工单处理、运营统计及业务审计等功能。

系统采用 RBAC 角色权限模型，支持学生、工作人员和管理员三种角色，并通过数据库事务、行级锁及业务状态机保证核心业务的数据一致性。

## 技术栈

### Backend

- Java 21
- Spring Boot 3.5.16
- MyBatis-Plus 3.5.18
- MySQL 8.3.0
- JWT
- BCrypt
- Maven
- Knife4j
- Jakarta Validation

### Frontend

- Vue 3
- TypeScript
- Element Plus
- Vue Router
- Pinia
- Axios
- Vite

## 核心功能

- 用户认证与角色权限管理
- 快递公司及货架管理
- 收件入库、通知、取件、签收与归档
- 寄件申请、受理、核验、揽收与寄出
- 地址异常处理及超期未取管理
- 取件码错误计数与失败锁定
- 运营数据统计 Dashboard
- 业务状态审计与历史记录追踪

## 技术特点

- 前后端分离架构
- Controller / Service / Mapper 分层设计
- 49 个 RESTful API
- 15 张关系型数据库表
- JWT 身份认证及 RBAC 权限控制
- DTO / VO 分离及统一响应结构
- 动态 SQL、多表关联查询及分页
- 全局异常处理及严格参数校验
- 基于状态机的业务流程控制
- 基于 InnoDB 行级锁的并发竞争处理
- 多表事务及故障注入回滚验证

## 系统测试

项目在本地 Spring Boot 与 MySQL 环境中完成了以下自动化验收：

| 测试类别 | 通过 | 失败 |
|---|---:|---:|
| 自动化接口验收 | 121 | 0 |
| 超期业务专项 | 17 | 0 |
| 事务回滚专项 | 12 | 0 |
| 合计 | 150 | 0 |

- RESTful API 调用覆盖：49/49
- RESTful API 成功调用覆盖：49/49
- 数据库一致性违规计数：0

上述结果为功能与业务一致性验收结果，不代表代码覆盖率或生产环境压力测试结果。

## 项目结构

- backend：Spring Boot 后端工程
- frontend：Vue 前端工程
- database：数据库初始化及验证脚本
- docs：项目技术文档

## 快速启动（Quick Start）

### 1. 环境要求

| 工具 | 版本要求 |
|---|---|
| Java | JDK 21 |
| Maven | 3.9.x |
| MySQL | 8.0.16+，推荐 8.3.0 |
| Node.js | >=22.12.0 且低于23 |
| npm | 10.x |
| IntelliJ IDEA | 推荐 |
| Navicat | 可选 |

本项目支持直接在 Windows 本地运行，无须安装 Docker。

### 2. 下载项目

```bash
git clone https://github.com/YONK1NG/CEMS.git
cd CEMS
```

也可以通过 GitHub 的 Code → Download ZIP 下载项目源码。

### 3. 初始化数据库

启动本地 MySQL 服务，使用 Navicat 或 MySQL 命令行工具依次执行：

- database/schema.sql
- database/seed.sql
- database/verify.sql

初始化完成后，数据库名称为 cems，共包含15张数据表及预置演示数据。

verify.sql 中的 violation_count 应全部为0。

初始化脚本仅需在全新数据库中执行一次，请勿对已有业务数据重复执行。

### 4. 配置 JWT 密钥

打开 Windows PowerShell，执行：

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

复制生成的 Base64 字符串，用于后续 JWT 配置。

### 5. 配置并启动后端

使用 IntelliJ IDEA 打开 backend 目录，导入 pom.xml，等待 Maven 完成依赖下载，并将项目 SDK 设置为 JDK 21。

进入 Run → Edit Configurations，为 CemsApplication 配置以下环境变量：

| 环境变量 | 参数值 |
|---|---|
| DB_USERNAME | 本地 MySQL 用户名，默认为 root |
| DB_PASSWORD | 本地 MySQL 密码 |
| JWT_SECRET_BASE64 | 上一步生成的 Base64 密钥 |
| JWT_TTL_SECONDS | 7200 |
| SPRING_PROFILES_ACTIVE | dev |

如果 MySQL 使用非默认端口或远程数据库，可以通过 DB_URL 指定实际 JDBC 连接地址。

运行启动类：

```text
backend/src/main/java/com/cems/CemsApplication.java
```

后端默认运行在8080端口。

健康检查：http://127.0.0.1:8080/api/health

接口文档：http://127.0.0.1:8080/doc.html

健康检查返回业务状态码200，表示后端数据库连接正常。

也可以在已经安装 Maven 并配置上述环境变量的终端中执行：

```bash
cd backend
mvn spring-boot:run
```

### 6. 安装前端依赖并启动

保持后端服务运行，打开新的终端，在项目根目录执行：

```bash
cd frontend
npm ci
npm run dev
```

如果 Windows PowerShell 禁止执行 npm.ps1，可以使用：

```powershell
npm.cmd ci
npm.cmd run dev
```

前端访问地址：http://127.0.0.1:5173/

### 7. 演示账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | demo_admin | CemsDemo!2026 |
| 工作人员 | demo_staff01 | CemsDemo!2026 |
| 学生 | demo_student01 | CemsDemo!2026 |

以上账号均来自数据库初始化脚本，仅供本地学习和功能演示使用。

### 8. 服务端口

| 服务 | 默认端口 |
|---|---|
| MySQL | 3306 |
| Spring Boot | 8080 |
| Vue / Vite | 5173 |

系统运行期间需要保持上述三个服务正常运行。

### 9. 常见问题

**后端启动失败，提示 JWT_SECRET_BASE64 不合法**

检查 JWT 环境变量是否正确配置，密钥进行 Base64 解码后至少需要32字节。

**健康检查失败**

确认 MySQL 服务已启动、数据库已初始化，并检查 DB_PASSWORD 和 DB_URL 配置。

**前端登录失败或无法连接后端**

确认 Spring Boot 已经启动，8080端口可正常访问。

**npm ci 安装失败**

检查 Node.js 和 npm 版本是否满足环境要求，并检查 npm Registry 网络连接。

**8080或5173端口被占用**

停止占用对应端口的其他程序，再重新启动项目。

## 演示账号

| 角色 | 用户名 |
|---|---|
| Administrator | demo_admin |
| Staff | demo_staff01 |
| Student | demo_student01 |

本地种子数据统一演示密码：`CemsDemo!2026`

以上账号仅用于本地功能演示，不应在公开部署环境中继续使用。

## 项目说明

本项目为 Java Web 后端开发技术课程设计项目，用于学习、研究及软件工程实践。系统尚未进行生产级安全审计和大规模压力测试。

项目开发过程中使用了 AI 辅助工具进行代码生成、设计分析、调试及测试辅助。

## License

MIT License。
