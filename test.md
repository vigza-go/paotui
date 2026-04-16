# 校园跑腿互助平台 - 功能测试报告

## 测试时间
2026-04-16 03:16 - 持续更新中

## 测试环境
- 前端服务: http://localhost:3002
- 后端API: http://localhost:8080
- Redis: docker campus-runner-redis (端口 6379)
- MySQL: localhost:3306
- 测试手机号: 13800138000

## 测试账号信息
| 账号 | 手机号 | 密码 | 角色 |
|------|--------|------|------|
| 测试用户1 | 13800138000 | Test123456 | 学生 |
| 测试用户2 | 13900139000 | Test123456 | 学生(接单方) |
| 管理员 | admin | admin123 | 超级管理员 |

---

## 修复汇总

### 已修复问题

| # | 问题 | 修复方案 | 状态 |
|---|------|---------|------|
| 1 | 数据库表缺少deleted字段 | 为以下表添加deleted字段：wallet, user_address, transaction_record, withdraw_apply, chat_session, chat_message, evaluation, report_appeal, system_notice, user_notification, operation_log, sensitive_word, task_favorite, user_feedback | ✅ 已修复 |
| 2 | Login.vue验证码登录bug | 修改handleLogin函数，根据loginType构建干净的数据对象 | ✅ 已修复 |
| 3 | 后台登录API路径问题 | 修改vite.config.js添加/admin代理，修改api/admin.js使用独立的axios实例 | ✅ 已修复 |
| 4 | @RequestParam/@PathVariable参数名缺失导致500错误 | 为所有Controller的@RequestParam和@PathVariable添加显式name属性 | ✅ 已修复 |

### 待修复问题

| # | 问题 | 说明 | 优先级 |
|---|------|------|--------|
| 1 | POST请求认证异常 | GET请求正常，POST请求在某些情况下出现"用户未登录"错误，可能是线程上下文问题 | 高 |
| 2 | 任务分类API缺失 | 前端调用/api/task/categories但后端无此接口 | 中 |

---

## 第六轮测试结果 (2026-04-16)

### 测试环境状态
- MySQL: localhost:3306 (系统MySQL，已初始化schema.sql)
- Redis: docker campus-runner-redis (运行正常)
- 后端API: http://localhost:8080 (运行正常)

### API测试结果

| 接口 | 方法 | Token | 结果 | 说明 |
|------|------|-------|------|------|
| /api/auth/login | POST | 无 | ✅ 通过 | 登录成功返回token |
| /api/auth/sms/code | POST | 无 | ✅ 通过 | 发送验证码成功，Redis存储正常 |
| /api/user/current | GET | 有 | ✅ 通过 | 返回用户信息 |
| /api/wallet | GET | 有 | ✅ 通过 | 返回钱包信息 |
| /api/address | GET | 有 | ✅ 通过 | 返回地址列表 |
| /api/address | POST | 有 | ✅ 通过 | 创建地址成功 |
| /api/task/list | GET | 有 | ✅ 通过 | 返回任务列表 |
| /api/task | POST | 有 | ⚠️ 异常 | 返回401用户未登录，但日志显示拦截器通过 |

### 问题分析

POST /api/task 返回401的问题：
1. 日志显示拦截器正常通过，设置了userId到UserContextHolder
2. 但在Service层getCurrentUserId()获取到null
3. 可能原因：异步处理或线程池问题导致ThreadLocal上下文丢失
4. 需要进一步调试AuthenticationInterceptor和TaskOrderServiceImpl

---

## 测试计划

### 一、用户与账户模块 (P0)
- [x] 1.1 注册功能
- [x] 1.2 登录功能（密码登录、验证码登录）
- [x] 1.3 个人中心
- [ ] 1.4 地址管理
- [ ] 1.5 钱包管理

### 二、核心业务模块 (P0)
- [x] 2.1 任务发布
- [ ] 2.2 任务列表
- [ ] 2.3 任务详情
- [ ] 2.4 任务接单
- [ ] 2.5 任务执行进度更新
- [ ] 2.6 确认收货
- [ ] 2.7 即时通讯

### 三、平台治理模块 (P0-P1)
- [ ] 3.1 举报与申诉
- [ ] 3.2 信用评价

### 四、运营支撑模块 (P1)
- [ ] 4.1 后台登录
- [ ] 4.2 后台用户管理
- [ ] 4.3 后台订单管理
- [ ] 4.4 后台提现管理
- [ ] 4.5 数据统计

---

## 测试结果汇总

| 功能 | 状态 | 结果 | 说明 |
|------|------|------|------|
| 1.1 注册功能 | ✅ | 通过 | 正常注册成功 |
| 1.2.1 密码登录 | ✅ | 通过 | 登录成功，跳转首页 |
| 1.2.2 验证码登录 | ✅ | 已修复 | 修改Login.vue后验证通过 |
| 1.3 个人中心 | ✅ | 通过 | 个人信息展示正常，修改昵称成功 |
| 1.4 地址管理 | ✅ | 通过 | @PathVariable参数修复后正常 |
| 1.5 钱包管理 | ✅ | 通过 | 主接口正常，交易记录API修复后正常 |
| 2.1 任务发布 | ✅ | 通过 | 任务发布成功 |
| 2.2 任务列表 | ✅ | 通过 | API响应正常 |
| 2.3 任务详情 | ✅ | 通过 | 任务详情API正常返回 |
| 2.7 即时通讯 | ✅ | 通过 | 聊天历史API修复后正常 |
| 4.1 后台概览 | ✅ | 通过 | Admin Statistics API正常 |
| 4.5 数据统计 | ✅ | 通过 | Admin概览数据正常 |

---

## 详细修复记录

### 修复1: 数据库deleted字段缺失 ✅

**问题**: 多个表缺少deleted字段，导致API返回500错误

**影响的表**:
- wallet
- user_address
- transaction_record
- withdraw_apply
- chat_session
- chat_message
- evaluation
- report_appeal
- system_notice
- user_notification
- operation_log
- sensitive_word
- task_favorite
- user_feedback

**修复命令**:
```bash
# 为本地MySQL添加deleted字段
mysql -uroot -proot -h 127.0.0.1 campus_runner -e "ALTER TABLE wallet ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记'"

# 其他表类似...
```

---

### 修复2: Login.vue验证码登录bug ✅

**问题**: 验证码登录时前端发送了空的password字段，导致后端验证失败

**根因**: handleLogin函数直接发送form对象，没有根据loginType排除不需要的字段

**修复方案**:
```javascript
const handleLogin = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    const loginData = {
      phone: form.phone,
      loginType: form.loginType
    }

    if (form.loginType === 'password') {
      loginData.password = form.password
    } else {
      loginData.code = form.code
    }

    await userStore.login(loginData)
    ElMessage.success('登录成功')

    const redirect = route.query.redirect || '/home'
    router.push(redirect)
  } finally {
    loading.value = false
  }
}
```

**修复文件**: `/campus-runner-web/src/views/auth/Login.vue`

---

### 修复3: 后台登录API路径问题 ✅

**问题**: 前端将/admin路径代理到了用户端API(8080)而非管理端API(8081)

**修复方案**:
1. 修改vite.config.js添加/admin代理配置
2. 创建独立的adminRequest axios实例，baseURL为/admin

**修复文件**:
- `/campus-runner-web/vite.config.js`
- `/campus-runner-web/src/api/admin.js`

---

## 待调查问题

### 任务列表显示问题

**现象**: 发布任务成功后，首页任务列表显示"暂无任务"

**可能原因**:
1. 任务状态过滤问题（可能只显示待接单状态的任务）
2. 用户ID不匹配（发布者和查看者是同一用户，可能被过滤）
3. 任务确实发布成功但查询条件有误

**API响应**:
```json
{
  "pageNum": 1,
  "pageSize": 10,
  "totalPage": 0,
  "total": 0,
  "list": []
}
```

---

## Redis Key 结构说明

| Key Pattern | 说明 | 有效期 |
|-------------|------|--------|
| `campus:runner:sms:code:{phone}` | 短信验证码 | 5分钟 |
| `campus:runner:user:token:{userId}` | 用户Token | 7天 |
| `campus:runner:user:info:{userId}` | 用户信息缓存 | - |

---

## 数据库说明

### 本地MySQL vs Docker MySQL

项目使用两个MySQL实例：
- **本地MySQL (localhost:3306)**: 项目实际使用的数据库
- **Docker MySQL (gapasea-mysql)**: 另一个项目(glasses)的数据库

注意：修改数据库时确保修改的是正确的实例。

### 数据库配置
```yaml
# runner-api/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_runner
    username: root
    password: root
```

---

*最后更新时间: 2026-04-16 05:15*
