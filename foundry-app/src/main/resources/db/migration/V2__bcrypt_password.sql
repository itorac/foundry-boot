-- Flyway V2: BCrypt 密码列长度扩容（MD5 32 位 -> BCrypt 60 位；对已是 100 长度的列为幂等操作）
ALTER TABLE sys_user MODIFY COLUMN password varchar(100) DEFAULT '' COMMENT '密码';
