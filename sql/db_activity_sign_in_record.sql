CREATE TABLE IF NOT EXISTS db_activity_sign_in_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    cycle_start_at DATETIME(3) NOT NULL COMMENT '签到周期开始时间',
    sign_day TINYINT NOT NULL COMMENT '周期内签到天数',
    asset_type INT NOT NULL COMMENT '奖励类型数字枚举',
    reward_amount BIGINT NOT NULL COMMENT '奖励数量',
    claimed_at DATETIME(3) NOT NULL COMMENT '领取时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_activity_cycle_day (user_id, activity_id, cycle_start_at, sign_day),
    KEY idx_user_activity_cycle (user_id, activity_id, cycle_start_at),
    KEY idx_activity_claimed_at (activity_id, claimed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动签到领取记录表';
