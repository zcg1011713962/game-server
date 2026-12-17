CREATE TABLE `db_mail` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '邮件ID',
  `biz_key` VARCHAR(100) DEFAULT NULL COMMENT '业务幂等号',
  `category` TINYINT NOT NULL COMMENT '分类：1收件箱，2系统',
  `scope_type` TINYINT NOT NULL COMMENT '投递范围：1指定用户，2全服',
  `target_user_id` BIGINT DEFAULT NULL COMMENT '指定用户ID，全服邮件为空',
  `content_json` JSON NOT NULL COMMENT '多语言标题和正文',
  `reward_coins` BIGINT NOT NULL DEFAULT 0 COMMENT '金币奖励数量',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1有效，0停用',
  `publish_at` DATETIME(3) NOT NULL COMMENT '生效时间',
  `expire_at` DATETIME(3) DEFAULT NULL COMMENT '过期时间，为空表示不过期',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mail_biz_key` (`biz_key`),
  KEY `idx_mail_user_list` (`target_user_id`, `category`, `status`, `publish_at`, `id`),
  KEY `idx_mail_global_list` (`scope_type`, `category`, `status`, `publish_at`, `id`),
  CONSTRAINT `chk_mail_reward_coins` CHECK (`reward_coins` >= 0),
  CONSTRAINT `chk_mail_scope_target` CHECK (
    (`scope_type` = 1 AND `target_user_id` IS NOT NULL)
    OR (`scope_type` = 2 AND `target_user_id` IS NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='邮件内容与投递规则';

CREATE TABLE `db_mail_user_state` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户邮件状态ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `mail_id` BIGINT NOT NULL COMMENT '邮件ID',
  `read_at` DATETIME(3) DEFAULT NULL COMMENT '阅读时间，为空表示未读',
  `claimed_at` DATETIME(3) DEFAULT NULL COMMENT '金币领取时间，为空表示未领取',
  `deleted_at` DATETIME(3) DEFAULT NULL COMMENT '用户删除时间，为空表示未删除',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '状态创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '状态最后修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mail_state_user_mail` (`user_id`, `mail_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户邮件阅读领取删除状态';
