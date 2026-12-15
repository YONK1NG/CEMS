# Step 09A 前端基础工程

## 合并与运行（Windows / IDEA）

1. 将 ZIP 中的 frontend/ 和 docs/ 合并到 E:\ideaProj\CEMS 根目录。本批不修改任何 backend/ 或 database/ 文件。
2. 用原运行配置启动 CemsApplication，浏览器访问 http://127.0.0.1:8080/api/health，确认返回 code=200。
3. 在 PowerShell 或 IDEA Terminal 中进入 `E:\ideaProj\CEMS\frontend`，执行 `node -v`、`npm -v`。使用 Node 22.12+（22.x）、npm 10.x；规范目标为 Node 22.23.3、npm 10.9.2。
4. 首次执行 `npm install` 生成 package-lock.json，再执行 `npm run typecheck`、`npm run test`、`npm run build`。之后保留锁文件，使用 `npm ci` 安装。生成环境无法访问 npm Registry，因此未提供假造的 lock 文件，也未确认精确版本能下载。
5. 执行 `npm run dev`，访问 http://127.0.0.1:5173。不要关闭后端或正在运行 Vite 的 Terminal。Vite 将 /api 转发给本机 8080。

若 PowerShell 禁止 npm.ps1，使用 `npm.cmd install` 等相同参数。若 npm 返回 ETARGET，保留完整错误（包名和版本），不要自行使用 --force 或 --legacy-peer-deps。若 npm 命令不存在，用 Node 安装目录中的 npm.cmd；无需重新配置 MySQL。

## 真实接口验收

- 未登录访问 /profile，应跳转登录，登录成功返回 /profile。
- 使用 demo_student01、demo_staff01、demo_admin 分别登录（种子密码 CemsDemo!2026），确认个人资料与角色正确。
- 刷新浏览器仍保持会话；每次进入受保护路由调用 /api/auth/me。退出后无法直接访问 /profile。
- demo_student12 为初始禁用账号，若之前未修改其状态，登录应失败。错误密码使用不少于8字符的字符串，验证 40101。
- 注册新账号（例如 s09a_student_01，若重名更换后缀），注册后登录，角色为 STUDENT。注册会新增数据库记录。
- 对本地测试学生进行启停操作后，使用其旧 Token 刷新页面，40302 应清除会话；无效 Token 返回 40102；40301 只提示，不自动退出。
- 停止后端后访问受保护路由，应显示服务不可用而非虚构数据；重启后点击重新检查。
- 登录后工作台服务连接应显示“服务正常”。

## 设计范围及注意事项

仅实现 AUTH-01/02/03、SYS-01 的前端调用。工作台为真实会话与健康检查基础页；业务视图和动态角色菜单从 09B 起开发。Token 使用 sessionStorage，密码不保存，不写日志；退出是本地退出，无服务端撤销接口。受保护路由校验 /auth/me；后端仍负责最终权限。HTTP 错误保留业务 code、HTTP status、data 与 Retry-After；40102/40302 清除当前会话，40301 不退出；写请求不自动重试。HTTP 封装提供 apiResponse（含 status）及 apiRequest（仅 data）。

本地开发配置使用 Vite 代理，无需修改后端 CORS 或数据库配置。不要将 application.yml 中的真实数据库密码、外部 JWT 密钥或任何真实 Token 提交 Git。未运行完整 Vue 构建、Vitest 和浏览器联调，需在本机验收。
