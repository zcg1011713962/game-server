CREATE TABLE IF NOT EXISTS db_activity_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    config_json JSON NOT NULL COMMENT '活动配置JSON',
    enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：1是，0否',
    start_time DATETIME NULL COMMENT '开始时间',
    end_time DATETIME NULL COMMENT '结束时间',
    remark VARCHAR(255) NULL COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_id (activity_id),
    KEY idx_activity_enabled (activity_id, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用活动配置表';

INSERT INTO db_activity_config
    (activity_id, config_json, enabled, remark)
VALUES
    (1001,
     '{"cycleDays":7,"claimPolicy":1,"cyclePolicy":1,"rewards":[{"day":1,"assetType":1,"amount":100},{"day":2,"assetType":1,"amount":200},{"day":3,"assetType":1,"amount":300},{"day":4,"assetType":1,"amount":500},{"day":5,"assetType":1,"amount":800},{"day":6,"assetType":1,"amount":1200},{"day":7,"assetType":1,"amount":2000}]}',
     1, 'Slots大厅七天签到配置')
ON DUPLICATE KEY UPDATE
    config_json = VALUES(config_json),
    enabled = VALUES(enabled),
    remark = VALUES(remark);
