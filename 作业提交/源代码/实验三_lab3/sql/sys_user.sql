-- 实验三：登录用户表（密码保存 SHA-256 摘要，不存明文）
USE lab_db;
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  username      VARCHAR(30) NOT NULL                COMMENT '登录名',
  password_hash CHAR(64)    NOT NULL                COMMENT 'SHA-256(密码) 十六进制',
  nickname      VARCHAR(30) NOT NULL                COMMENT '显示名',
  role          VARCHAR(10) NOT NULL DEFAULT 'USER' COMMENT 'ADMIN / AGENT / USER',
  create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

INSERT INTO sys_user (username, password_hash, nickname, role) VALUES
('admin',  SHA2('123456', 256), '系统管理员', 'ADMIN'),
('agent01', SHA2('123456', 256), '客服小李',  'AGENT');
