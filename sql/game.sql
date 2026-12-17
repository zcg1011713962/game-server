-- game.db_config definition

DROP TABLE IF EXISTS `db_config`;
CREATE TABLE `db_config` (
  `id` int NOT NULL AUTO_INCREMENT,
  `config_key` varchar(255) DEFAULT NULL COMMENT '配置key',
  `value_str` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '字符串值',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='配置表';


-- game.db_game_info definition

DROP TABLE IF EXISTS `db_game_info`;
CREATE TABLE `db_game_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `game_id` int NOT NULL COMMENT '游戏ID，如1=牌九',
  `game_code` varchar(32) NOT NULL COMMENT '游戏编码，如paijiu',
  `game_name` varchar(64) NOT NULL COMMENT '游戏名称',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态: 0关闭 1开启 2敬请期待',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `game_type` tinyint DEFAULT '1' COMMENT '1普通 2竞技',
  `rank_enabled` tinyint DEFAULT '0' COMMENT '是否启用段位',
  `match_enabled` tinyint DEFAULT '0' COMMENT '是否启用匹配',
  `room_enabled` tinyint DEFAULT '0' COMMENT '是否启用房间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `game_id` (`game_id`),
  UNIQUE KEY `game_code` (`game_code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='游戏基础配置';


-- game.db_hall_banner definition

DROP TABLE IF EXISTS `db_hall_banner`;
CREATE TABLE `db_hall_banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `game_id` int DEFAULT NULL COMMENT '关联游戏ID',
  `title` varchar(64) NOT NULL,
  `subtitle` varchar(128) DEFAULT NULL,
  `tag_text` varchar(32) DEFAULT NULL,
  `bg_asset` varchar(128) NOT NULL COMMENT 'Banner背景资源名',
  `button_asset` varchar(128) DEFAULT NULL,
  `online_count` int DEFAULT '0',
  `enabled` tinyint NOT NULL DEFAULT '1',
  `sort` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='大厅Banner配置';


-- game.db_hall_game_entry definition

DROP TABLE IF EXISTS `db_hall_game_entry`;
CREATE TABLE `db_hall_game_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `game_id` int NOT NULL COMMENT '游戏ID',
  `title` varchar(64) NOT NULL COMMENT '大厅卡片标题',
  `subtitle` varchar(128) DEFAULT NULL COMMENT '大厅卡片描述',
  `tag` varchar(16) DEFAULT NULL COMMENT '标签: hot/new/空',
  `cover_asset` varchar(128) NOT NULL COMMENT '封面资源名，如hall_game_cover_paijiu',
  `bg_asset` varchar(128) DEFAULT NULL COMMENT '卡片背景资源名',
  `button_asset` varchar(128) DEFAULT NULL COMMENT '按钮资源名',
  `online_count` int NOT NULL DEFAULT '0' COMMENT '展示在线人数，可后续改实时',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否可点击进入',
  `match_enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否允许匹配',
  `room_enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否允许开房/房间模式',
  `sort` int NOT NULL DEFAULT '0' COMMENT '大厅排序',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_game_id` (`game_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='大厅游戏入口配置';


-- game.db_hall_payment_order definition

DROP TABLE IF EXISTS `db_hall_payment_order`;
CREATE TABLE `db_hall_payment_order` (
  `order_id` varchar(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '服务端订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID，对应db_user.id',
  `request_id` varchar(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '客户端幂等请求号',
  `amount` decimal(18,2) NOT NULL COMMENT '用户选择的基础充值金额，USDT',
  `pay_amount` decimal(18,6) NOT NULL COMMENT '实际应转金额，包含订单识别尾数',
  `coins` bigint NOT NULL COMMENT '该订单应发放金币数',
  `address` varchar(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '平台USDT-TRC20收款地址',
  `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING待到账，CREDITING待发币，PAID已完成',
  `created_at` bigint NOT NULL COMMENT '订单创建时间，毫秒时间戳',
  `expires_at` bigint NOT NULL COMMENT '付款展示截止时间，毫秒时间戳',
  `deposit_id` varchar(64) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL COMMENT 'OKX充值记录ID',
  `tx_id` varchar(128) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL COMMENT '链上交易哈希',
  `paid_at` bigint DEFAULT NULL COMMENT 'OKX充值记录时间，毫秒时间戳',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_payment_request` (`user_id`,`request_id`),
  UNIQUE KEY `uk_payment_quote` (`address`,`pay_amount`),
  UNIQUE KEY `uk_payment_deposit` (`deposit_id`),
  UNIQUE KEY `uk_payment_tx` (`tx_id`),
  KEY `idx_payment_user` (`user_id`,`created_at`),
  KEY `idx_payment_status` (`status`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OKX充值订单';




-- Mail tables. Run mail_drop_legacy.sql only during planned migration.

DROP TABLE IF EXISTS db_mail_user_state;
DROP TABLE IF EXISTS db_mail;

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


-- game.db_user definition

DROP TABLE IF EXISTS `db_user`;
CREATE TABLE `db_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(64) NOT NULL COMMENT '账号',
  `pwd` varchar(128) NOT NULL COMMENT '密码',
  `nickname` varchar(64) DEFAULT '' COMMENT '昵称',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像',
  `gold` bigint NOT NULL DEFAULT '0' COMMENT '金币',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 1正常 0禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=68949 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';



-- game.db_user_asset definition
DROP TABLE IF EXISTS `db_user_asset`;
CREATE TABLE `db_user_asset` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `asset_code` varchar(64) NOT NULL,
  `amount` bigint NOT NULL DEFAULT '0',
  `expire_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_asset` (`user_id`,`asset_code`),
  KEY `idx_user_asset_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Unified user assets and inventory';
