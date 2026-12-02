-- 实验二：智服 AI 工单表（MySQL 8）
CREATE DATABASE IF NOT EXISTS lab_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE lab_db;

DROP TABLE IF EXISTS ticket;
CREATE TABLE ticket (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  title       VARCHAR(100) NOT NULL                COMMENT '工单标题',
  category    VARCHAR(20)  NOT NULL                COMMENT '问题分类：账号/支付/功能咨询/其他',
  priority    VARCHAR(10)  NOT NULL DEFAULT '中'   COMMENT '优先级：低/中/高',
  content     VARCHAR(500)     NULL                COMMENT '问题描述',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  CONSTRAINT ck_ticket_priority CHECK (priority IN ('低','中','高'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服工单';

-- 测试数据（2 组）
INSERT INTO ticket (title, category, priority, content, create_time) VALUES
('无法登录账号，提示密码错误', '账号问题', '高', '重置密码后仍然提示密码错误，请人工协助处理。', '2026-11-25 09:30:00'),
('订单已付款但显示未支付',   '支付问题', '中', '微信支付成功，订单状态仍为待支付。',           '2026-11-25 14:05:00');
