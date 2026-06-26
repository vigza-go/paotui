# 项目进度

## 2026-05-08 凌晨

### 已完成修复

#### 1. 充值回调用户ID错误 - 已修复
- **文件**: `WalletServiceImpl.java` (line 287-303)
- **问题**: `extractUserIdFromOrderNo` 方法返回硬编码的1L
- **修复**: 实现正确的订单号解析逻辑，订单号格式为 `RC{userId}{timestamp}`，正确提取用户ID

#### 2. 支付状态查询占位实现 - 已修复
- **文件**: `PaymentController.java` (line 117-127)
- **问题**: `queryPayStatus` 方法直接返回true
- **修复**: 实现真正的状态查询逻辑，查询 TransactionRecord 表确认充值是否成功

#### 3. 申诉功能 - 已实现
- **文件**: `TaskOrderService.java` 和 `TaskOrderServiceImpl.java`
- **新增**: `createAppeal` 方法
- **功能**:
  - 验证用户是否为订单发布者或接单者
  - 验证订单状态（仅允许执行中或待确认状态发起申诉）
  - 创建申诉记录（ReportAppeal）
  - 将订单状态流转至 APPEALING(6)

#### 4. 站内通知触发机制 - 已完成
- **文件**: `TaskOrderServiceImpl.java`, `WalletServiceImpl.java`, `EvaluationServiceImpl.java`, `AdminReportController.java`
- **实现场景**:
  - 订单被接单时 → 通知发布者
  - 订单完成时 → 通知发布者确认收货
  - 订单确认完成 → 通知跑腿侠获得收入
  - 提现申请通过/拒绝 → 通知申请人
  - 评价完成后 → 通知被评价方
  - 举报处理结果 → 通知举报人

#### 5. 任务提醒推送 - 已完成
- **文件**: `OrderTaskScheduler.java`
- **实现**:
  - 新增 `pushTaskReminders` 定时任务，每5分钟扫描最近1小时内的待接单任务
  - 向符合条件的跑腿用户（信用分>=60，状态正常）推送新任务通知
  - 避免重复通知同一用户

#### 6. 并发抢单竞态条件 - 已修复
- **文件**: `TaskOrderServiceImpl.java` (acceptTask 方法)
- **问题**: 多个用户同时抢单时，由于 Read-Modify-Write 不是原子操作，可能出现多人同时抢到同一单
- **修复**: 使用悲观锁 `SELECT ... FOR UPDATE` 锁定订单行，保证同一时刻只有一个事务能修改订单状态
- **原理**: InnoDB 行锁在事务提交/回滚前阻塞其他事务对同一行的 `FOR UPDATE` 查询

#### 7. 举报功能 reason 字段报错 - 已修复
- **文件**: `ReportServiceImpl.java`
- **问题**: 数据库 `reason` 字段为 NOT NULL 且无默认值，前端只传 description 导致插入失败
- **修复**: `reason` 为空时使用 `description` 填充，两者都为空则抛校验异常

#### 8. 订单详情页按钮角色校验缺失 - 已修复
- **文件**: `TaskDetail.vue`
- **问题**: 按钮仅按订单状态显示，未校验用户角色，导致发布者能看到"确认取件"等按钮
- **修复**: 添加 `isPublisher`/`isRunner` computed 判断，按钮严格按角色显示
- **附加修复**: `联系对方` 按钮改为只要订单被接单就显示（不再嵌入角色分支），双方均可联系

### 待完成功能

- [x] 站内通知触发机制
- [x] 任务提醒推送
- [ ] 评价功能实现
- [ ] 消息推送功能（极光推送等第三方推送）
- [ ] 地图定位与距离计算
- [ ] 微信/支付宝支付集成
- [ ] 后台管理系统完善
