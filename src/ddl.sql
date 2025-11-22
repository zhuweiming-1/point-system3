-- src/main/resources/schema.sql
-- 创建积分账户表
CREATE TABLE point_account (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               user_id BIGINT NOT NULL COMMENT '用户ID',
                               balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '积分余额',
                               version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
                               create_time BIGINT NOT NULL COMMENT '创建时间',
                               update_time BIGINT NOT NULL COMMENT '更新时间',
                               INDEX idx_user_id (user_id)
) COMMENT='积分账户表';

-- 创建积分流水表
CREATE TABLE point_ledger (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              transaction_id VARCHAR(64) NOT NULL COMMENT '交易ID',
                              user_id BIGINT NOT NULL COMMENT '用户ID',
                              amount DECIMAL(10,2) NOT NULL COMMENT '变动金额，正为赚取，负为消费',
                              type VARCHAR(32) NOT NULL COMMENT '交易类型',
                              source_id VARCHAR(64) NOT NULL COMMENT '业务来源ID',
                              description VARCHAR(255) COMMENT '描述',
                              create_time BIGINT NOT NULL COMMENT '创建时间',
                              update_time BIGINT NOT NULL COMMENT '更新时间',
                              INDEX idx_user_id (user_id),
                              INDEX idx_source_id_type (source_id, type),
                              INDEX idx_create_time (create_time)
) COMMENT='积分流水表';

-- 创建积分明细表（用于过期管理）
CREATE TABLE point_detail (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              user_id BIGINT NOT NULL COMMENT '用户ID',
                              amount DECIMAL(10,2) NOT NULL COMMENT '积分金额',
                              expired_at DATETIME NOT NULL COMMENT '过期时间',
                              is_expired TINYINT NOT NULL DEFAULT 0 COMMENT '是否已过期',
                              create_time BIGINT NOT NULL COMMENT '创建时间',
                              update_time BIGINT NOT NULL COMMENT '更新时间',
                              INDEX idx_user_id (user_id),
                              INDEX idx_expired_at (expired_at),
                              INDEX idx_is_expired (is_expired)
) COMMENT='积分明细表';