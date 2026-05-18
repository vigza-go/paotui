# 校园跑腿互助平台

校园跑腿互助平台是一个服务于本校师生的、集任务发布、接单执行、即时沟通、担保支付与信用评价于一体的校园内生活服务互助平台。

## 项目介绍

本系统旨在通过构建校园专属、安全可信、便捷高效的数字化互助平台，将校内有服务需求的师生与希望利用空闲时间创收的师生精准连接，优化校内资源配置，降低生活时间成本，营造互助友爱的校园氛围。

### 核心功能

- **任务发布与接单**: 支持多种跑腿类型（代取快递、代买商品、代排队等）
- **即时通讯**: WebSocket实时聊天，保护隐私
- **担保交易**: 资金由平台托管，服务完成确认后划转
- **信用评价体系**: 双向评价，信用分与等级影响接单优先级
- **后台管理系统**: 用户管理、订单管理、数据统计

## 技术栈说明

### 后端技术栈

| 技术 | 说明 | 版本 |
|------|------|------|
| Spring Boot | 应用框架 | 3.2.0 |
| MyBatis Plus | ORM框架 | 3.5.5 |
| MySQL | 数据库 | 8.0+ |
| Redis | 缓存/会话存储 | 7+ |
| Redisson | 分布式锁 | 3.24.3 |
| JWT | 身份认证 | 0.12.3 |
| WebSocket | 即时通讯 | - |
| Knife4j | API文档 | 4.4.0 |

### 前端技术栈

| 技术 | 说明 | 版本 |
|------|------|------|
| Vue 3 | 渐进式框架 | 3.4+ |
| Vite | 构建工具 | 5.0+ |
| Element Plus | UI组件库 | 2.4+ |
| Pinia | 状态管理 | 2.1+ |
| Axios | HTTP客户端 | 1.6+ |
| Vue Router | 路由管理 | 4.2+ |

## 功能模块列表

### 用户与账户模块 (P0)

| 功能 | 说明 |
|------|------|
| 注册登录 | 手机号验证码、密码登录 |
| 身份认证 | 学号/工号认证，审核流程 |
| 个人中心 | 信息修改、密码修改 |
| 钱包管理 | 余额查询、交易记录、提现申请 |
| 地址管理 | 常用地址增删改查 |

### 核心业务模块 (P0)

| 功能 | 说明 |
|------|------|
| 任务发布 | 类型选择、详情填写、赏金设置、预付担保 |
| 任务接单 | 抢单、防重复抢单、执行进度更新 |
| 即时沟通 | WebSocket聊天、消息记录、隐私保护 |
| 订单管理 | 全生命周期状态管理、自动确认 |
| 支付结算 | 钱包冻结/解冻、收入划转 |

### 平台治理模块 (P0-P1)

| 功能 | 说明 |
|------|------|
| 安全风控 | 敏感词过滤、举报申诉、人工审核 |
| 信用评价 | 双向评价、信用分计算 |

### 运营支撑模块 (P1)

| 功能 | 说明 |
|------|------|
| 系统管理后台 | 管理员登录、用户管理、订单管理 |
| 数据统计 | 运营数据看板、数据导出 |

## 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (Vue 3)                          │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐           │
│  │  首页   │ │ 发布任务 │ │ 订单管理 │ │ 我的    │           │
│  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘           │
└───────┼───────────┼───────────┼───────────┼────────────────┘
        │           │           │           │
        └───────────┴─────┬─────┴───────────┘
                          │ HTTP/WebSocket
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                    用户端 API (8080)                         │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐    │
│  │ 认证   │ │ 用户   │ │ 任务   │ │ 钱包   │ │ 聊天   │    │
│  └────────┘ └────────┘ └────────┘ └────────┘ └────────┘    │
└───────────────────────────┬─────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ▼                   ▼                   ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│    MySQL       │  │    Redis      │  │   MinIO       │
│   (主数据库)    │  │   (缓存/会话)  │  │   (文件存储)   │
└───────────────┘  └───────────────┘  └───────────────┘
        │
        ▼
┌─────────────────────────────────────────────────────────────┐
│                   管理后台 API (8081)                       │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐    │
│  │ 用户管理 │ │ 订单管理 │ │ 提现管理 │ │ 数据统计 │ │ 内容审核 │    │
│  └────────┘ └────────┘ └────────┘ └────────┘ └────────┘    │
└─────────────────────────────────────────────────────────────┘
```

## 快速开始指南

### 环境要求

| 组件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | 后端运行环境 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 7+ | 缓存与会话存储 |
| Node.js | 18+ | 前端构建工具 |
| Maven | 3.8+ | 后端构建工具 |

### 数据库初始化步骤

1. 创建数据库并导入初始数据:

```bash
# 登录MySQL
mysql -u root -p

# 执行SQL脚本创建数据库和表
source /home/vigza/school/paotui/database/schema.sql;
```

2. 确认数据库配置（application.yml）:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_runner
    username: root
    password: root
```

### 后端启动步骤

#### 1. 编译后端项目

```bash
cd /home/vigza/school/paotui/campus-runner-backend
mvn clean package -DskipTests
```

#### 2. 启动用户端API（端口8080）

```bash
cd /home/vigza/school/paotui/campus-runner-backend/runner-api
java -jar target/runner-api-1.0.0.jar
```

#### 3. 启动管理后台API（端口8081）

```bash
cd /home/vigza/school/paotui/campus-runner-backend/runner-admin
java -jar target/runner-admin-1.0.0.jar
```

#### 4. 使用Docker启动Redis（可选）

```bash
cd /home/vigza/school/paotui
docker compose up -d redis
```

### 前端启动步骤

1. 安装依赖:

```bash
cd /home/vigza/school/paotui/campus-runner-web
npm install
```

2. 启动开发服务器:

```bash
npm run dev
```

前端默认运行在 `http://localhost:3000`

### 使用一键启动脚本

```bash
cd /home/vigza/school/paotui
./start.sh
```

## 配置说明

### 数据库配置

文件位置: `campus-runner-backend/runner-api/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_runner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
```

### Redis配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
```

### 支付配置

支付相关配置位于 `runner-api/src/main/resources/application.yml`:

```yaml
# 微信支付配置（需填写实际参数）
wechat:
  app-id: your-app-id
  mch-id: your-mch-id
  api-key: your-api-key

# 支付宝配置（需填写实际参数）
alipay:
  app-id: your-app-id
  private-key: your-private-key
  public-key: alipay-public-key
```

### 文件上传配置

```yaml
file:
  upload-path: /data/upload/
  allowed-types: jpg,jpeg,png,gif,bmp,webp
  max-size: 10485760  # 10MB
```

## 目录结构说明

```
/home/vigza/school/paotui/
├── campus-runner-backend/          # 后端项目
│   ├── runner-common/             # 公共模块
│   │   ├── annotation/           # 自定义注解
│   │   ├── aspect/               # 切面类
│   │   ├── exception/            # 异常处理
│   │   ├── interceptor/          # 拦截器
│   │   ├── result/               # 统一返回结果
│   │   └── utils/                # 工具类
│   ├── runner-service/           # 业务服务模块
│   │   ├── dto/                  # 数据传输对象
│   │   ├── entity/               # 实体类
│   │   ├── mapper/               # MyBatis Mapper
│   │   ├── service/              # 业务服务类
│   │   ├── task/                 # 定时任务
│   │   └── vo/                   # 视图对象
│   ├── runner-api/               # 用户端API (端口8080)
│   │   └── src/main/java/com/campus/runner/api/controller/
│   └── runner-admin/              # 后台管理API (端口8081)
│       └── src/main/java/com/campus/runner/admin/controller/
├── campus-runner-web/            # 前端项目
│   ├── src/
│   │   ├── api/                  # API请求封装
│   │   ├── assets/               # 静态资源
│   │   ├── components/           # 公共组件
│   │   ├── composables/          # 组合式函数
│   │   ├── layouts/              # 布局组件
│   │   ├── router/               # 路由配置
│   │   ├── stores/               # Pinia状态管理
│   │   ├── utils/                # 工具函数
│   │   └── views/                # 页面组件
│   │       ├── admin/            # 后台管理页面
│   │       ├── auth/             # 登录注册
│   │       ├── chat/             # 聊天页面
│   │       ├── task/             # 任务相关页面
│   │       ├── user/             # 用户中心
│   │       └── wallet/           # 钱包页面
│   └── vite.config.js            # Vite配置
├── database/                     # 数据库脚本
│   ├── schema.sql                # 数据库表结构
│   └── fix_deleted_column.sql    # 数据修复脚本
├── docker-compose.yml            # Docker编排文件
├── start.sh                      # 一键启动脚本
└── README.md                     # 项目说明文档
```

## API接口说明

### 用户端API (端口8080)

#### 认证模块 `/api/auth`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/auth/sms/code` | POST | 发送验证码 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/wechat/login` | POST | 微信登录 |
| `/api/auth/logout` | POST | 用户登出 |

#### 用户模块 `/api/user`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/user/current` | GET | 获取当前用户信息 |
| `/api/user` | PUT | 更新用户信息 |
| `/api/user/password` | PUT | 修改密码 |
| `/api/user/phone` | PUT | 修改手机号 |
| `/api/user/{userId}` | GET | 获取用户信息 |
| `/api/user/auth/info` | GET | 认证信息 |
| `/api/user/auth/apply` | POST | 申请认证 |

#### 任务模块 `/api/task`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/task` | POST | 发布任务 |
| `/api/task/list` | GET | 任务列表 |
| `/api/task/{id}` | GET | 任务详情 |
| `/api/task/{id}/accept` | POST | 接单 |
| `/api/task/{id}/pickup` | POST | 确认取件 |
| `/api/task/{id}/complete` | POST | 确认送达 |
| `/api/task/{id}/confirm` | POST | 确认收货 |
| `/api/task/{id}/cancel` | POST | 取消任务 |
| `/api/task/my/published` | GET | 我发布的任务 |
| `/api/task/my/accepted` | GET | 我接的任务 |

#### 钱包模块 `/api/wallet`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/wallet` | GET | 钱包信息 |
| `/api/wallet/transactions` | GET | 交易记录 |
| `/api/wallet/withdraw` | POST | 申请提现 |

#### 支付模块 `/api/pay`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/pay/recharge` | POST | 充值 |
| `/api/pay/status/{orderNo}` | GET | 支付状态查询 |
| `/api/pay/callback/{channel}` | POST | 支付回调 |

#### 聊天模块 `/api/chat`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/chat/session/{orderId}` | GET | 获取/创建会话 |
| `/api/chat/send` | POST | 发送消息 |
| `/api/chat/history/{sessionId}` | GET | 消息历史 |
| `/api/chat/read/{sessionId}` | POST | 标记已读 |
| `/api/chat/unread` | GET | 未读消息数 |

#### 评价模块 `/api/evaluation`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/evaluation` | POST | 提交评价 |
| `/api/evaluation/reply` | POST | 回复评价 |
| `/api/evaluation/order/{orderId}` | GET | 订单评价 |
| `/api/evaluation/user/{userId}` | GET | 用户评价 |

#### 地址模块 `/api/address`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/address` | GET/POST | 获取/创建地址 |
| `/api/address/{id}` | GET/PUT/DELETE | 地址详情/更新/删除 |
| `/api/address/{id}/default` | POST | 设置默认地址 |

#### 收藏模块 `/api/favorite`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/favorite/list` | GET | 我的收藏 |
| `/api/favorite/{taskId}` | POST | 添加收藏 |
| `/api/favorite/{taskId}` | DELETE | 取消收藏 |
| `/api/favorite/{taskId}/check` | GET | 检查是否收藏 |

#### 通知模块 `/api/notification`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/notification/list` | GET | 通知列表 |
| `/api/notification/{id}/read` | POST | 标记已读 |
| `/api/notification/read-all` | POST | 全部已读 |

#### 其他接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/notice/list` | GET | 公告列表 |
| `/api/notice/{id}` | GET | 公告详情 |
| `/api/report` | POST | 提交举报 |
| `/api/feedback` | POST | 提交反馈 |

### 管理后台API (端口8081)

#### 管理员认证 `/admin/auth`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/auth/login` | POST | 管理员登录 |

#### 用户管理 `/admin/user`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/user/list` | GET | 用户列表 |
| `/admin/user/detail/{id}` | GET | 用户详情 |
| `/admin/user/ban/{id}` | PUT | 封禁用户 |

#### 订单管理 `/admin/order`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/order/list` | GET | 订单列表 |
| `/admin/order/detail/{id}` | GET | 订单详情 |

#### 提现管理 `/admin/withdraw`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/withdraw/list` | GET | 提现列表 |
| `/admin/withdraw/audit` | PUT | 审核提现 |

#### 数据统计 `/admin/statistics`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/statistics/overview` | GET | 数据概览 |
| `/admin/statistics/user` | GET | 用户统计 |
| `/admin/statistics/order` | GET | 订单统计 |

## 测试账号说明

### 普通用户账号

| 手机号 | 密码 | 说明 |
|--------|------|------|
| 13800138000 | 123456 | 测试用户（已认证） |
| 13391893942 | 123456 | 测试跑腿侠 |

### 管理员账号

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | admin123 | 超级管理员 |

## 部署注意事项

### 生产环境配置

1. **数据库安全**: 生产环境务必修改MySQL root密码，并创建专用数据库用户
2. **JWT密钥**: 生产环境请修改 `jwt.secret` 配置，使用足够长度且随机的密钥
3. **支付配置**: 生产环境需填写真实的微信支付/支付宝商户参数
4. **Redis密码**: 生产环境建议配置Redis密码认证
5. **文件存储**: 生产环境建议使用MinIO或阿里云OSS存储文件

### Docker部署Redis

```bash
# 使用docker-compose启动Redis
cd /home/vigza/school/paotui
docker compose up -d redis

# 验证Redis运行状态
docker exec campus-runner-redis redis-cli ping
```

### 防火墙配置

确保以下端口已开放:

| 端口 | 服务 | 说明 |
|------|------|------|
| 3306 | MySQL | 数据库（仅本地访问） |
| 6379 | Redis | 缓存（仅本地访问） |
| 8080 | runner-api | 用户端API |
| 8081 | runner-admin | 管理后台API |
| 3000 | 前端 | 前端开发服务器 |

### 日志查看

```bash
# 后端日志
tail -f /home/vigza/school/paotui/logs/backend.log

# 前端日志
tail -f /home/vigza/school/paotui/logs/frontend.log
```

### API文档

启动后端服务后，可通过以下地址访问API文档:

- 用户端API文档: http://localhost:8080/doc.html
- 管理后台API文档: http://localhost:8081/doc.html

## 许可证

本项目仅供学习交流使用。
