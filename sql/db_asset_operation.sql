-- Existing db_user.gold remains the balance source. Do not drop or reset it.
CREATE TABLE IF NOT EXISTS `db_asset_operation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资产流水ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `biz_type` smallint NOT NULL COMMENT '业务类型数字枚举：1充值，2提现，3签到，4邮件，5商城，6老虎机，7注册初始金币',
  `biz_id` varchar(128) NOT NULL COMMENT '业务唯一ID，同类型业务内唯一',
  `debit` bigint NOT NULL DEFAULT 0 COMMENT '本次扣除金币数',
  `credit` bigint NOT NULL DEFAULT 0 COMMENT '本次增加金币数',
  `balance_after` bigint NOT NULL COMMENT '操作后的金币余额',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_biz` (`biz_type`, `biz_id`),
  KEY `idx_asset_user_time` (`user_id`, `created_at`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='金币资产流水及幂等记录';