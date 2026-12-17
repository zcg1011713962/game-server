CREATE TABLE IF NOT EXISTS `db_hall_asset_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `biz_type` smallint NOT NULL COMMENT '资产业务类型：1充值，2提现，3签到，4邮件，5商城，6老虎机，7注册初始金币',
  `biz_id` varchar(128) NOT NULL COMMENT '业务唯一ID，与资产流水幂等键一致',
  `debit` bigint NOT NULL DEFAULT 0 COMMENT '扣除金币数',
  `credit` bigint NOT NULL DEFAULT 0 COMMENT '增加金币数',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '任务状态：0待处理，1已结算，2永久失败',
  `last_error` varchar(255) DEFAULT NULL COMMENT '最近一次失败原因',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hall_asset_biz` (`biz_type`,`biz_id`),
  KEY `idx_hall_asset_pending` (`status`,`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='大厅资产待处理任务';
