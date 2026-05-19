-- =============================================
-- 校园跑腿互助平台数据库设计
-- 数据库: campus_runner
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- =============================================

CREATE DATABASE IF NOT EXISTS campus_runner DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_runner;

-- =============================================
-- 1. 用户表 (sys_user)
-- 存储用户基本信息
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    user_no VARCHAR(32) NOT NULL COMMENT '用户编号(学号/工号)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    user_type TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型: 1-学生 2-教职工',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    auth_status TINYINT NOT NULL DEFAULT 0 COMMENT '认证状态: 0-未认证 1-认证中 2-已认证 3-认证失败',
    credit_score INT NOT NULL DEFAULT 100 COMMENT '信用分(初始100分)',
    credit_level TINYINT NOT NULL DEFAULT 1 COMMENT '信用等级: 1-5星',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态: 0-禁用 1-正常',
    wechat_openid VARCHAR(64) COMMENT '微信OpenID',
    wechat_unionid VARCHAR(64) COMMENT '微信UnionID',
    wechat_bind_time DATETIME COMMENT '微信绑定时间',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_user_no (user_no),
    UNIQUE KEY uk_phone (phone),
    UNIQUE KEY uk_wechat_openid (wechat_openid),
    KEY idx_credit_score (credit_score),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 用户认证表 (user_auth)
-- 存储用户身份认证信息
-- =============================================
DROP TABLE IF EXISTS user_auth;
CREATE TABLE user_auth (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '认证ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_no VARCHAR(32) NOT NULL COMMENT '学号/工号',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    id_card VARCHAR(18) COMMENT '身份证号(加密存储)',
    college VARCHAR(100) COMMENT '学院',
    major VARCHAR(100) COMMENT '专业',
    grade VARCHAR(20) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    edu_email VARCHAR(100) COMMENT '教育邮箱',
    id_card_front VARCHAR(255) COMMENT '身份证正面照',
    id_card_back VARCHAR(255) COMMENT '身份证背面照',
    student_card VARCHAR(255) COMMENT '学生证照片',
    auth_status TINYINT NOT NULL DEFAULT 0 COMMENT '认证状态: 0-待审核 1-审核通过 2-审核拒绝',
    reject_reason VARCHAR(255) COMMENT '拒绝原因',
    auditor_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_auth_status (auth_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户认证表';

-- =============================================
-- 3. 任务类型表 (task_category)
-- 存储任务分类信息
-- =============================================
DROP TABLE IF EXISTS task_category;
CREATE TABLE task_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) COMMENT '分类图标',
    description VARCHAR(255) COMMENT '分类描述',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务类型表';

-- 初始化任务类型数据
INSERT INTO task_category (name, icon, description, sort_order) VALUES
('代取快递', 'package', '代取快递、代寄快递', 1),
('代买商品', 'shopping', '代买食品、日用品等', 2),
('代排队', 'queue', '代排队办事、挂号等', 3),
('代送物品', 'delivery', '代送文件、物品等', 4),
('代打印', 'print', '代打印、复印资料', 5),
('其他跑腿', 'other', '其他跑腿服务', 99);

-- =============================================
-- 4. 用户地址表 (user_address)
-- 存储用户常用地址
-- =============================================
DROP TABLE IF EXISTS user_address;
CREATE TABLE user_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '收件人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区县',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    longitude DECIMAL(10, 7) COMMENT '经度',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    tag VARCHAR(20) COMMENT '地址标签: 家/学校/公司',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户地址表';

-- =============================================
-- 5. 任务/订单表 (task_order)
-- 存储任务和订单信息
-- =============================================
DROP TABLE IF EXISTS task_order;
CREATE TABLE task_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    category_id BIGINT NOT NULL COMMENT '任务类型ID',
    publisher_id BIGINT NOT NULL COMMENT '发布者ID',
    runner_id BIGINT COMMENT '接单者ID',
    title VARCHAR(100) NOT NULL COMMENT '任务标题',
    description TEXT COMMENT '任务描述',

    -- 取件/起始地址信息
    pickup_name VARCHAR(50) COMMENT '取件联系人',
    pickup_phone VARCHAR(20) COMMENT '取件联系电话',
    pickup_address VARCHAR(255) NOT NULL COMMENT '取件地址',
    pickup_longitude DECIMAL(10, 7) COMMENT '取件经度',
    pickup_latitude DECIMAL(10, 7) COMMENT '取件纬度',
    pickup_code VARCHAR(50) COMMENT '取件码',

    -- 送达/目的地址信息
    delivery_name VARCHAR(50) COMMENT '收件人姓名',
    delivery_phone VARCHAR(20) COMMENT '收件人电话',
    delivery_address VARCHAR(255) NOT NULL COMMENT '送达地址',
    delivery_longitude DECIMAL(10, 7) COMMENT '送达经度',
    delivery_latitude DECIMAL(10, 7) COMMENT '送达纬度',

    -- 物品信息
    item_name VARCHAR(100) COMMENT '物品名称',
    item_description TEXT COMMENT '物品描述',
    item_weight DECIMAL(10, 2) COMMENT '物品重量(kg)',
    item_image VARCHAR(255) COMMENT '物品图片',

    -- 时间信息
    expect_time DATETIME COMMENT '期望送达时间',
    pickup_time DATETIME COMMENT '实际取件时间',
    delivery_time DATETIME COMMENT '实际送达时间',
    complete_time DATETIME COMMENT '完成时间',
    cancel_time DATETIME COMMENT '取消时间',

    -- 金额信息
    reward DECIMAL(10, 2) NOT NULL COMMENT '赏金金额',
    platform_fee DECIMAL(10, 2) DEFAULT 0 COMMENT '平台服务费',
    actual_amount DECIMAL(10, 2) COMMENT '实际到账金额',

    -- 状态信息
    status TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态: 0-待接单 1-已接单 2-执行中 3-待确认 4-已完成 5-已取消 6-申诉中',
    cancel_reason VARCHAR(255) COMMENT '取消原因',
    cancel_by BIGINT COMMENT '取消操作人ID',

    -- 凭证信息
    pickup_image VARCHAR(255) COMMENT '取件凭证图片',
    delivery_image VARCHAR(255) COMMENT '送达凭证图片',

    -- 其他
    remark TEXT COMMENT '备注',
    distance DECIMAL(10, 2) COMMENT '预估距离(米)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',

    UNIQUE KEY uk_order_no (order_no),
    KEY idx_publisher_id (publisher_id),
    KEY idx_runner_id (runner_id),
    KEY idx_category_id (category_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_expect_time (expect_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务订单表';

-- =============================================
-- 6. 钱包表 (wallet)
-- 存储用户钱包信息
-- =============================================
DROP TABLE IF EXISTS wallet;
CREATE TABLE wallet (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '钱包ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    balance DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '余额',
    frozen_amount DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '冻结金额',
    total_income DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '累计收入',
    total_withdraw DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '累计提现',
    version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='钱包表';

-- =============================================
-- 7. 交易记录表 (transaction_record)
-- 存储所有交易流水
-- =============================================
DROP TABLE IF EXISTS transaction_record;
CREATE TABLE transaction_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '交易ID',
    transaction_no VARCHAR(32) NOT NULL COMMENT '交易流水号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    order_id BIGINT COMMENT '关联订单ID',
    type TINYINT NOT NULL COMMENT '交易类型: 1-充值 2-支付 3-收入 4-提现 5-退款',
    amount DECIMAL(10, 2) NOT NULL COMMENT '交易金额',
    balance_before DECIMAL(10, 2) NOT NULL COMMENT '交易前余额',
    balance_after DECIMAL(10, 2) NOT NULL COMMENT '交易后余额',
    payment_method VARCHAR(20) COMMENT '支付方式: wechat/alipay/balance',
    payment_no VARCHAR(64) COMMENT '第三方支付流水号',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-处理中 1-成功 2-失败',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_transaction_no (transaction_no),
    KEY idx_user_id (user_id),
    KEY idx_order_id (order_id),
    KEY idx_type (type),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='交易记录表';

-- =============================================
-- 8. 提现申请表 (withdraw_apply)
-- 存储提现申请记录
-- =============================================
DROP TABLE IF EXISTS withdraw_apply;
CREATE TABLE withdraw_apply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提现ID',
    apply_no VARCHAR(32) NOT NULL COMMENT '提现单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '提现金额',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    account_type TINYINT NOT NULL COMMENT '账户类型: 1-微信 2-支付宝 3-银行卡',
    account_no VARCHAR(100) NOT NULL COMMENT '账号',
    bank_name VARCHAR(50) COMMENT '开户行(银行卡)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-审核通过 2-审核拒绝 3-已打款 4-打款失败',
    reject_reason VARCHAR(255) COMMENT '拒绝原因',
    auditor_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    transfer_time DATETIME COMMENT '打款时间',
    transfer_no VARCHAR(64) COMMENT '打款流水号',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_apply_no (apply_no),
    KEY idx_user_id (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提现申请表';

-- =============================================
-- 9. 聊天会话表 (chat_session)
-- 存储聊天会话信息
-- =============================================
DROP TABLE IF EXISTS chat_session;
CREATE TABLE chat_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    session_no VARCHAR(32) NOT NULL COMMENT '会话编号',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    user1_id BIGINT NOT NULL COMMENT '用户1 ID(发布者)',
    user2_id BIGINT NOT NULL COMMENT '用户2 ID(接单者)',
    last_message TEXT COMMENT '最后一条消息',
    last_message_time DATETIME COMMENT '最后消息时间',
    user1_unread INT NOT NULL DEFAULT 0 COMMENT '用户1未读数',
    user2_unread INT NOT NULL DEFAULT 0 COMMENT '用户2未读数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-已关闭 1-进行中',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_session_no (session_no),
    KEY idx_order_id (order_id),
    KEY idx_user1_id (user1_id),
    KEY idx_user2_id (user2_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天会话表';

-- =============================================
-- 10. 聊天消息表 (chat_message)
-- 存储聊天消息记录
-- =============================================
DROP TABLE IF EXISTS chat_message;
CREATE TABLE chat_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    message_no VARCHAR(32) NOT NULL COMMENT '消息编号',
    session_id BIGINT NOT NULL COMMENT '会话ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '消息类型: 1-文本 2-图片 3-语音 4-位置 5-系统消息',
    content TEXT COMMENT '消息内容',
    media_url VARCHAR(255) COMMENT '媒体文件URL',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_message_no (message_no),
    KEY idx_session_id (session_id),
    KEY idx_order_id (order_id),
    KEY idx_sender_id (sender_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';

-- =============================================
-- 11. 评价表 (evaluation)
-- 存储订单评价信息
-- =============================================
DROP TABLE IF EXISTS evaluation;
CREATE TABLE evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    evaluator_id BIGINT NOT NULL COMMENT '评价人ID',
    evaluated_id BIGINT NOT NULL COMMENT '被评价人ID',
    evaluator_type TINYINT NOT NULL COMMENT '评价人类型: 1-发布者 2-接单者',
    score TINYINT NOT NULL COMMENT '评分: 1-5分',
    speed_score TINYINT COMMENT '速度评分',
    attitude_score TINYINT COMMENT '态度评分',
    quality_score TINYINT COMMENT '质量评分',
    tags VARCHAR(255) COMMENT '评价标签(JSON数组)',
    content TEXT COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '评价图片(JSON数组)',
    is_anonymous TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名: 0-否 1-是',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_order_evaluator (order_id, evaluator_id),
    KEY idx_evaluated_id (evaluated_id),
    KEY idx_score (score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- =============================================
-- 12. 举报申诉表 (report_appeal)
-- 存储举报和申诉记录
-- =============================================
DROP TABLE IF EXISTS report_appeal;
CREATE TABLE report_appeal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报/申诉ID',
    report_no VARCHAR(32) NOT NULL COMMENT '举报/申诉单号',
    type TINYINT NOT NULL COMMENT '类型: 1-举报用户 2-举报任务 3-订单申诉',
    order_id BIGINT COMMENT '关联订单ID',
    reporter_id BIGINT NOT NULL COMMENT '举报/申诉人ID',
    reported_id BIGINT COMMENT '被举报人ID',
    reason VARCHAR(255) NOT NULL COMMENT '举报/申诉原因',
    description TEXT COMMENT '详细描述',
    images VARCHAR(1000) COMMENT '证据图片(JSON数组)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理 1-处理中 2-已处理 3-已驳回',
    handler_id BIGINT COMMENT '处理人ID',
    handle_result TEXT COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_report_no (report_no),
    KEY idx_order_id (order_id),
    KEY idx_reporter_id (reporter_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报申诉表';

-- =============================================
-- 13. 系统公告表 (system_notice)
-- 存储系统公告和通知
-- =============================================
DROP TABLE IF EXISTS system_notice;
CREATE TABLE system_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(100) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '类型: 1-系统公告 2-活动通知 3-维护通知',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-发布',
    is_top TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶: 0-否 1-是',
    publisher_id BIGINT COMMENT '发布人ID',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_status (status),
    KEY idx_is_top (is_top)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告表';

-- =============================================
-- 14. 消息通知表 (user_notification)
-- 存储用户消息通知
-- =============================================
DROP TABLE IF EXISTS user_notification;
CREATE TABLE user_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type TINYINT NOT NULL COMMENT '类型: 1-订单通知 2-系统通知 3-活动通知',
    related_id BIGINT COMMENT '关联ID(订单ID等)',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    extra_data VARCHAR(500) COMMENT '扩展数据',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- =============================================
-- 15. 操作日志表 (operation_log)
-- 存储用户操作日志
-- =============================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    operation VARCHAR(50) NOT NULL COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT '操作IP',
    user_agent VARCHAR(500) COMMENT '用户代理',
    result TEXT COMMENT '操作结果',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
    error_msg TEXT COMMENT '错误信息',
    duration BIGINT COMMENT '执行时长(ms)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_operation (operation),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- =============================================
-- 16. 敏感词表 (sensitive_word)
-- 存储敏感词过滤词库
-- =============================================
DROP TABLE IF EXISTS sensitive_word;
CREATE TABLE sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '敏感词ID',
    word VARCHAR(100) NOT NULL COMMENT '敏感词',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '类型: 1-违禁词 2-敏感词 3-替换词',
    replacement VARCHAR(100) COMMENT '替换词',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_word (word),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- 初始化敏感词数据
INSERT INTO sensitive_word (word, type) VALUES
('代考', 1),
('代课', 1),
('代写作业', 1),
('作弊', 1),
('枪手', 1);

-- =============================================
-- 17. 管理员表 (sys_admin)
-- 存储后台管理员信息
-- =============================================
DROP TABLE IF EXISTS sys_admin;
CREATE TABLE sys_admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    role TINYINT NOT NULL DEFAULT 2 COMMENT '角色: 1-超级管理员 2-运营管理员 3-客服',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 初始化超级管理员(密码: admin123)
INSERT INTO sys_admin (username, password, real_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '超级管理员', 1);

-- =============================================
-- 18. 系统配置表 (sys_config)
-- 存储系统配置参数
-- =============================================
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(100) COMMENT '配置名称',
    description VARCHAR(255) COMMENT '配置描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 初始化系统配置
INSERT INTO sys_config (config_key, config_value, config_name, description) VALUES
('platform_fee_rate', '0.05', '平台服务费率', '平台收取的服务费比例'),
('min_withdraw_amount', '10', '最低提现金额', '用户最低提现金额(元)'),
('auto_confirm_hours', '24', '自动确认时间', '订单自动确认时间(小时)'),
('order_timeout_minutes', '30', '订单超时时间', '订单无人接单自动取消时间(分钟)'),
('max_running_orders', '3', '最大进行中订单数', '接单者同时进行中的最大订单数');

-- =============================================
-- 19. 任务收藏表 (task_favorite)
-- 存储用户收藏的任务
-- =============================================
DROP TABLE IF EXISTS task_favorite;
CREATE TABLE task_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    UNIQUE KEY uk_user_task (user_id, task_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务收藏表';

-- =============================================
-- 20. 用户反馈表 (user_feedback)
-- 存储用户反馈意见
-- =============================================
DROP TABLE IF EXISTS user_feedback;
CREATE TABLE user_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '反馈ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '类型: 1-功能建议 2-问题反馈 3-投诉举报',
    content TEXT NOT NULL COMMENT '反馈内容',
    images VARCHAR(1000) COMMENT '反馈图片(JSON数组)',
    contact VARCHAR(100) COMMENT '联系方式',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理 1-已处理',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    handler_id BIGINT COMMENT '处理人ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户反馈表';