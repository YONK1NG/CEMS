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

## 快速启动

### 数据库

创建 MySQL 数据库环境，依次执行：

- database/schema.sql
- database/seed.sql
- database/verify.sql

### 后端

使用 IntelliJ IDEA 打开 backend 目录并导入 Maven 工程。

根据本地环境配置数据库连接信息和 JWT 签名密钥，启动 CemsApplication.java。

后端默认端口：8080。

### 前端

进入 frontend 目录，执行：

```bash
npm ci
npm run dev
```

浏览器访问 http://127.0.0.1:5173/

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

MIT License（在确认项目授权并添加 LICENSE 文件后生效）。