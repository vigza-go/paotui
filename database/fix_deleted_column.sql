-- 修复数据库表缺少deleted字段的问题
-- 执行日期: 2026-04-16
-- 注意: 请在MySQL客户端中逐条执行，或使用存储过程

-- 定义需要添加deleted字段的表列表
-- 这些表继承了BaseEntity，使用了@TableLogic注解

-- 使用存储过程来安全添加字段
DELIMITER //

DROP PROCEDURE IF EXISTS add_deleted_column//

CREATE PROCEDURE add_deleted_column(IN table_name VARCHAR(64), IN column_def VARCHAR(255))
BEGIN
    DECLARE column_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name
      AND COLUMN_NAME = 'deleted';

    IF column_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE ', table_name, ' ADD COLUMN ', column_def);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SELECT CONCAT('Added deleted column to ', table_name) AS result;
    ELSE
        SELECT CONCAT('Column deleted already exists in ', table_name) AS result;
    END IF;
END//

DELIMITER ;

-- 执行存储过程为各表添加deleted字段
CALL add_deleted_column('wallet', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('user_address', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('transaction_record', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('withdraw_apply', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('chat_session', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('chat_message', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('evaluation', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('report_appeal', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('system_notice', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('user_notification', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('operation_log', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('sensitive_word', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('task_favorite', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');
CALL add_deleted_column('user_feedback', 'deleted TINYINT NOT NULL DEFAULT 0 COMMENT \'删除标记: 0-未删除 1-已删除\'');

-- 清理存储过程
DROP PROCEDURE IF EXISTS add_deleted_column;
