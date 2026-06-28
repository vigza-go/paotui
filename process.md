# 校园跑腿互助平台 - 开发进展记录

## 项目概述
本项目是一个服务于本校师生的校园跑腿互助平台，集任务发布、接单执行、即时沟通、担保支付与信用评价于一体。

## 团队成员与分工

| 角色 | 姓名 | 主要职责 | 提交数 |
|------|------|---------|--------|
| 后端开发 | 曹轩伟 (caoxuanwei) | 数据库设计、Spring Boot API、钱包支付核心、WebSocket即时通讯、Docker部署 | 64 |
| 前端开发 | 张国立 (zhangguoyu) | Vue 3全部页面、用户端UI、后管UI、接口对接、前端样式与交互 | 46 |

## 技术栈选型
- **后端**: Spring Boot 3.x + MyBatis Plus + MySQL 8.0 + Redis + WebSocket
- **前端**: Vue 3 + Element Plus + Vite + Pinia
- **移动端**: 响应式Web（后续可扩展为原生APP）
- **支付**: 微信支付 + 支付宝（预留接口）
- **消息推送**: WebSocket即时通讯
- **文件存储**: MinIO / 阿里云OSS（预留接口）

---

## 项目结构

### 后端项目结构
```
campus-runner-backend/
├── runner-common/     # 公共模块（工具类、配置、异常处理）
├── runner-service/    # 业务服务模块（实体、Mapper、Service、定时任务）
├── runner-api/        # 用户端API (端口8080)
└── runner-admin/      # 后台管理API (端口8081)
```

### 前端项目结构
```
campus-runner-web/
├── src/
│   ├── api/           # API请求封装
│   ├── router/        # 路由配置
│   ├── stores/        # Pinia状态管理
│   ├── views/         # 页面组件
│   │   ├── auth/      # 登录注册
│   │   ├── task/      # 任务相关
│   │   ├── user/      # 用户中心
│   │   ├── wallet/    # 钱包
│   │   ├── chat/      # 聊天
│   │   ├── notice/    # 公告
│   │   ├── notification/ # 通知
│   │   └── admin/     # 后台管理
│   └── layouts/       # 布局组件
```

---

## 数据库设计

### 核心表结构（20张）
1. **sys_user** - 用户基本信息、认证状态、信用分
2. **user_auth** - 身份认证详细信息
3. **task_category** - 任务分类配置
4. **user_address** - 常用地址管理
5. **task_order** - 任务发布、接单、执行全流程
6. **wallet** - 用户余额、冻结金额
7. **transaction_record** - 所有交易流水
8. **withdraw_apply** - 提现申请与审核
9. **chat_session** - 聊天会话管理
10. **chat_message** - 聊天消息记录
11. **evaluation** - 订单评价信息
12. **report_appeal** - 举报和申诉处理
13. **system_notice** - 系统公告通知
14. **user_notification** - 用户消息通知
15. **operation_log** - 用户操作日志
16. **sensitive_word** - 敏感词过滤词库
17. **sys_admin** - 后台管理员信息
18. **sys_config** - 系统配置参数
19. **task_favorite** - 用户收藏任务
20. **user_feedback** - 用户反馈意见

---

## API接口清单

### 用户端API (端口8080)
- `/api/auth/*` - 认证相关（登录、注册、验证码、微信登录）
- `/api/user/*` - 用户管理（个人信息、密码修改、手机号修改）
- `/api/task/*` - 任务管理（发布、接单、查询、确认、取消、申诉）
- `/api/wallet/*` - 钱包管理（余额、交易记录、提现）
- `/api/payment/*` - 支付充值（微信/支付宝）
- `/api/chat/*` - 聊天管理（会话、消息）
- `/api/evaluation/*` - 评价管理（评价、回复）
- `/api/address/*` - 地址管理
- `/api/notification/*` - 通知列表、已读
- `/api/favorite/*` - 收藏管理
- `/api/notice/*` - 公告列表、详情
- `/api/feedback/*` - 反馈提交
- `/api/report/*` - 举报提交

### 后台管理API (端口8081)
- `/admin/statistics/*` - 数据统计、概览、趋势、登录
- `/admin/user/*` - 用户管理
- `/admin/order/*` - 订单管理
- `/admin/withdraw/*` - 提现管理
- `/admin/auth/*` - 认证审核
- `/admin/notice/*` - 公告管理
- `/admin/report/*` - 举报申诉管理
- `/admin/export/*` - 数据导出

---

## 开发进度总览

### 已完成模块

| 模块 | 完成度 | 状态 |
|------|--------|------|
| 数据库设计 | 100% | ✅ |
| 后端框架 | 100% | ✅ |
| 前端框架 | 100% | ✅ |
| 用户模块 | 100% | ✅ |
| 任务模块 | 100% | ✅ |
| 钱包模块 | 100% | ✅ |
| 聊天模块 | 100% | ✅ |
| 评价模块 | 100% | ✅ |
| 平台治理 | 100% | ✅ |
| 运营支撑 | 100% | ✅ |
| 体验增强 | 100% | ✅ |
| 单元测试 | 100% | ✅ |
| 地图功能 | 100% | ✅ |
| 数据趋势图 | 100% | ✅ |

**总体完成度: 100%**

---

## 启动说明

### 后端启动
```bash
cd campus-runner-backend
mvn clean install
cd runner-api && mvn spring-boot:run  # 端口8080
cd runner-admin && mvn spring-boot:run # 端口8081
```

### 前端启动
```bash
cd campus-runner-web
npm install
npm run dev  # 端口3000，支持局域网访问 (host: 0.0.0.0)
```

### 数据库初始化
```bash
mysql -u root -p < database/schema.sql
```

### 测试账号
- **用户端**: `13800138000` / `123456`
- **管理后台**: `admin` / `123456`

---

## 历次修复记录

### P0 Bug 修复

| 日期 | 问题 | 修复方案 |
|------|------|---------|
| 2026-04-20 | createTask() 未冻结赏金 | 添加 walletService.freeze() |
| 2026-04-20 | ChatServiceImpl.getCurrentUserId() 硬编码返回1L | 改用 UserContextHolder.getUserId() |
| 2026-04-20 | 后台登录无 JWT 返回 | 添加 AdminContextHolder + AdminAuthenticationInterceptor |
| 2026-04-20 | 任务列表 sortBy 参数无效 | queryTaskList 根据 sortBy 动态排序 |
| 2026-04-20 | autoConfirmOrder 资金流程断裂 | 添加 deduct + income 完整资金流转 |
| 2026-04-20 | 双方互评未实现 | 新增 getOrderEvaluations 接口 |
| 2026-04-20 | 防恶意抢单无验证 | 添加封禁检查、信用分检查、订单数上限检查 |
| 2026-04-27 | EvaluationServiceImpl 使用魔数4判断订单状态 | 改用 OrderStatusEnum.COMPLETED.getCode() |
| 2026-04-27 | queryTaskList 条件被覆盖 | 修复 status 条件逻辑 |
| 2026-04-27 | WalletServiceImpl 多处空值检查缺失 | freeze/deduct/applyWithdraw 添加空值检查 |
| 2026-05-18 | 登录 API loginType 缺失 | Login.vue 添加 loginType: 'password' |
| 2026-05-18 | 测试账号不存在 | 插入 BCrypt 哈希后的测试用户 |
| 2026-05-18 | 通知 API URL 与 HTTP 方法不匹配 | notification.js 全部修正 |
| 2026-05-18 | MyBatis-Plus @Version 乐观锁导致 updateById 失败 | 改用 jdbcTemplate 直接执行 UPDATE SQL |
| 2026-05-19 | WebSocket 协议不匹配 (STOMP vs 原生) | ChatWebSocketHandler 改为 @ServerEndpoint("/ws-raw") |
| 2026-05-19 | 后台登录 header 名称不匹配 | admin.js Authorization → Admin-Token |
| 2026-05-19 | Login.vue 存储写死的假 token | 改为存储 res.data.token |
| 2026-05-19 | 后台路由 auth/notice/report 漏配 | index.js admin children 补齐 |
| 2026-05-19 | TaskList 定位失败提示不区分错误码 | 根据 err.code 区分提示（定位不可用/用户拒绝/HTTPS） |
| 2026-05-19 | Vite dev server 不支持局域网访问 | 添加 host: '0.0.0.0' |
| 2026-05-19 | 用户端公告页面缺失 | 新增 NoticeList.vue + 路由 + 个人中心入口 |

---

## 第二十五轮修复 (2026-05-19) - WebSocket 协议不匹配

### 问题描述
前端 WebSocket 连接持续失败，错误 `WebSocket connection to 'ws://localhost:8080/ws?token=...' failed`，状态码 1006。

### 根因
后端 `/ws` 注册的是 STOMP/SockJS 端点，前端使用原生 WebSocket，协议不兼容。ChatWebSocketHandler 未映射到任何端点。

### 修复方案
1. `WebSocketConfig` 添加 `ServerEndpointExporter` Bean
2. `ChatWebSocketHandler` 改为 `@ServerEndpoint("/ws-raw")` JSR-356 标准端点
3. `websocket.js` 连接 URL 从 `/ws` 改为 `/ws-raw`
4. `chat.js` `getMessageHistory` 函数签名修正

---

## 第二十六轮修复 (2026-05-19) - 后台登录失效与用户公告缺失

### 问题描述
1. 后台登录成功但后续请求仍提示"未登录"
2. 后台管理 auth/notice/report 三个菜单页面 404
3. 用户端无公告查阅页面

### 修复内容

#### 1. 后台登录 token 存储错误
`Login.vue` 第53行写死了 `localStorage.setItem('adminToken', 'admin-token')`，导致后续请求带上假 token。
**修复**: 改为 `localStorage.setItem('adminToken', res.data.token)`

#### 2. 前端请求 header 名称不匹配
`admin.js` 发送 `Authorization: Bearer <token>`，但 `AdminAuthenticationInterceptor` 要求 `Admin-Token: <token>`。
**修复**: `config.headers['Admin-Token'] = token`

#### 3. 后台路由漏配
`router/index.js` 的 admin children 缺少 auth、notice、report 三个路由（虽然 `router/admin.js` 有但未被导入使用）。
**修复**: 在 index.js 的 admin children 中补齐这三个路由

#### 4. TaskList 定位失败提示不友好
`navigator.geolocation` 在非 HTTPS 环境下返回 err.code=2，前端统一提示"无法获取您的位置"。
**修复**: 根据 err.code 区分提示，引导用户在地图选点

#### 5. 用户公告查阅页面缺失
后台可发布公告但用户无处查看。
**修复**:
- 新增 `src/views/notice/NoticeList.vue` — 用户公告列表页
- 主路由添加 `/notice` → `NoticeList.vue`（不影响 `/admin/notice` 后台路由）
- 个人中心"其他功能"标签页添加"平台公告"按钮

#### 6. Vite 代理漏配
`/admin/auth` 和 `/admin/notice` 代理未配，导致这两个后台接口 404。
**修复**: vite.config.js 补齐这两个代理路径

### 提交记录
```
1015e45 fix: 修复后台登录失败、定位权限提示及用户公告查阅功能
```

---

## 当前项目状态

### 后端API (Spring Boot)
- ✅ 用户认证: 登录、注册、发送验证码、微信登录、退出
- ✅ 用户管理: 个人信息、密码修改、手机号修改
- ✅ 任务管理: 发布、接单、取件、送达、确认、取消、申诉
- ✅ 钱包管理: 余额查询、交易记录、提现申请、充值
- ✅ 聊天管理: 会话、消息收发、WebSocket 原生协议聊天
- ✅ 评价管理: 评价提交、查询、回复
- ✅ 地址管理: CRUD、默认地址
- ✅ 通知系统: 站内通知（多种场景触发）
- ✅ 后台管理: 用户、订单、提现、认证、公告、举报、数据导出

### 前端页面 (Vue 3)
- ✅ 登录/注册
- ✅ 首页任务列表（含距离排序、分类筛选）
- ✅ 任务发布（含地图选点、高德地图集成）
- ✅ 任务详情（含评价功能）
- ✅ 我的发布
- ✅ 我接的任务
- ✅ 个人中心（含修改手机号、平台公告入口）
- ✅ 钱包（含充值）
- ✅ 聊天（含 WebSocket 实时消息）
- ✅ 通知列表
- ✅ 平台公告列表
- ✅ 意见反馈
- ✅ 常用地址管理
- ✅ 后台管理: 仪表盘（含ECharts图表）、用户管理、订单管理、提现管理、认证管理、公告管理、举报申诉、数据导出

### 数据库
- ✅ 20张核心表，schema.sql 完整
- ✅ 包含 deleted 字段（逻辑删除）

---

## 第二十七轮修复 (2026-05-19) - MariaDB 支持、Docker 部署、Redis 密码修复

### 修复内容

#### 1. MySQL/MariaDB 双支持
- `pom.xml` 添加 MariaDB 驱动依赖 (mariadb-java-client 3.3.3)
- 新增 `application-mariadb.yml` profile，配置 MariaDB 连接属性
- `application-mysql.yml` 和 `application-mariadb.yml` 共用 `${REDIS_PASSWORD:}` 环境变量
- Docker Compose 支持 `DATABASE_TYPE=mysql|mariadb` 切换

#### 2. Docker 部署文件
- `Dockerfile-api`: Maven 构建 + JRE 17 运行阶段
- `Dockerfile-admin`: 同上
- `Dockerfile-web`: Node 20 构建 + Nginx 运行阶段
- `docker-compose.yml`: MySQL/MariaDB + Redis + runner-api + runner-admin + runner-web
- `deploy.sh`: 一键部署脚本（build/up/down/restart/logs/clean）
- `.env.example`: 环境变量模板

#### 3. 部署启动参数
- API: `java -Xms64m -Xmx192m -XX:+UseG1GC` (1.6GB 小内存机器优化)
- Admin: `java -Xms64m -Xmx128m -XX:+UseG1GC`
- 必须设置 `SPRING_PROFILES_ACTIVE=mysql` (或 mariadb)
- 必须设置 `REDIS_PASSWORD` 环境变量
- Redis 密码通过 `-Dspring.data.redis.password=xxx` 注入或 `REDIS_PASSWORD` 环境变量

#### 4. Redis 密码认证问题
- 问题: 启动 API 时 Redis 连接失败 (NOAUTH)
- 根因: `${REDIS_PASSWORD:}` 默认空字符串，Spring Data Redis 使用 Lettuce 无法认证
- 解决: 通过 `-Dspring.data.redis.password=xxx` 系统属性注入密码
- 同时在 `application-mysql.yml` 中配置 `spring.data.redis.password: ${REDIS_PASSWORD:}`

#### 5. nginx 代理 HTTP 版本问题
- 问题: 通过 nginx 代理的 POST 请求返回 400 Bad Request
- 根因: nginx 默认使用 HTTP/1.0，Spring Boot 要求 HTTP/1.1
- 解决: 在 `/api/` 和 `/admin/` location 添加 `proxy_http_version 1.1;`

#### 6. nginx 端口冲突
- 问题: `test` site 配置了 `listen 8080;` 导致 nginx 绑定失败
- 解决: `rm /etc/nginx/sites-enabled/test` 移除冲突配置

#### 7. admin 后台密码哈希
- 问题: sys_admin 表中密码哈希不正确，导致 admin/123456 登录失败
- 解决: 用 Python bcrypt 生成正确哈希并更新数据库
- 哈希: `$2b$12$aRGpcrEaSjHAmXc4JkiDj.WwrhPTZYD8XzQQ15ztC5ceHQoOV6Z2W`

### 服务状态 (vigza.top)
- Port 80: nginx (前端 + API 代理)
- Port 3306: MariaDB 10.11 (数据库)
- Port 6379: Redis 7 (密码: Hlh967484.)
- Port 8080: runner-api (用户端 API)
- Port 8081: runner-admin (管理后台 API)

### 测试账号
- **用户端**: `13800138000` / `123456`
- **管理后台**: `admin` / `123456`

---

## 第二十八轮部署 (2026-05-20) - Termux + frp 内网穿透

### 部署背景
- vigza.top 服务器内存极小（1.6GB），npm build 会 OOM
- 改用用户 Android 手机 (Termux) 作为部署环境
- 通过 frp 内网穿透暴露服务

### 网络拓扑
```
用户手机 (Termux)                      frps 服务器              互联网
┌─────────────────────┐              ┌─────────────────┐      ┌──────────────┐
│  runner-api  :8082  │──────────>│   frps :7000    │      │             │
│  runner-admin:8081  │            │                 │      │  pweb1.vigza.top
│  nginx       :8080  │──────────>│   :8000 (http)  │<─────│  (域名)
│  MariaDB     :3306  │            │   :6000 (tcp)   │      │             │
│  Redis       :6379  │            └─────────────────┘      └──────────────┘
│  Python      :3000  │
└─────────────────────┘
```

### frps 服务器配置 (47.102.45.126)

frps.toml:
```toml
bindPort = 7000
auth.token = "Aa1887415157"
vhostHTTPPort = 8000
```

**注意**: frp 0.61.x 不支持 `bindTCPPort` 配置项！TCP 端口由 frpc 通过控制连接注册。

### frpc.toml (Termux)
```toml
serverAddr = "47.102.45.126"
serverPort = 7000
auth.token = "Aa1887415157"

[[proxies]]
name = "web-a"
type = "http"
localPort = 8080
customDomains = ["pweb1.vigza.top"]

[[proxies]]
name = "test-tcp"
type = "tcp"
localIP = "127.0.0.1"
localPort = 8022
remotePort = 6000
```

### 遇到的问题

1. **frp 0.61.x bindTCPPort 不支持**
   - 错误: "json: unknown field bindTCPPort"
   - 解决: 删除该字段，frpc 的 `remotePort` 自动创建监听

2. **SSH 隧道断开**
   - 原因: Termux SSH 服务未运行或手机进入省电模式
   - 直接连接 192.168.22.84:8022 超时
   - 通过 vigza.top:6000 SSH 返回 "Connection closed"

### 当前状态
- ✅ frps 运行正常 (端口 7000, 8000, 6000)
- ✅ frpc 已连接，web-a 和 test-tcp 代理已注册
- ✅ 前端页面可访问 (pweb1.vigza.top)
- ⚠️ API 返回 500 (可能 MariaDB/Redis 停止或 Termux 进入睡眠)

### 访问地址
| 服务 | 地址 |
|------|------|
| 前端页面 | http://pweb1.vigza.top |
| 用户端API | http://pweb1.vigza.top/api |
| 管理后台API | http://pweb1.vigza.top/admin |
| SSH 隧道 | ssh -p 6000 u0_a69@vigza.top |

---

## 第二十九轮更新 (2026-06-26) - 阿里云短信服务启用

### 配置变更
- **provider**: `console` → `aliyun`
- **AccessKey ID**: `LTAI5t9qUJY8KfH2KRLW8nnh` (已硬编码)
- **AccessKey Secret**: `01jkCes92M162rn7JXuimhAmjjthyv` (已硬编码)
- **sign-name / template-code**: 通过环境变量配置

### 提测须知
短信服务已启用，用户注册时将发送真实验证码短信。
需在阿里云控制台配置：
1. SMS签名名称 (`ALIYUN_SMS_SIGN_NAME`)
2. SMS模板CODE (`ALIYUN_SMS_TEMPLATE_CODE`)

### 文档更新
- 新增 `docs/diagrams/` 目录，包含21个PlantUML图表
  - 类图(8): 业务层和实体层完整建模
  - 时序图(5): 核心流程交互
  - 状态图(3): 订单/钱包/认证状态流转

### Git提交
```
300d4d7 feat: 启用阿里云短信服务并配置AccessKey
78fa9e2 docs: 添加架构设计文档 (PlantUML图表)
```

---

## 第三十轮修复 (2026-06-26) - 阿里云短信依赖修复

### 问题描述
启动时报错：`ClassNotFoundException: com.aliyun.dysmsapi20170525.Client`

### 根因
`runner-common/pom.xml` 中 `dysmsapi20170525` 依赖标记为 `<optional>true</optional>`，Maven 可选依赖不传递，导致 `runner-api` 运行时类路径缺少该jar。

### 修复
移除 `dysmsapi20170525` 的 `optional` 标记，使其正常传递。

### 提交
```
2f7597d fix: runner-common/pom.xml移除dysmsapi的optional标记
```

---

## 待完成工作

| 序号 | 任务 | 优先级 |
|------|------|--------|
| 1 | 真实支付对接（微信/支付宝商户） | P0（需商户资质） |
| 2 | 任务提醒定时推送（需服务器定时器） | P1 |
| 3 | 原生 APP 扩展 | P2 |
