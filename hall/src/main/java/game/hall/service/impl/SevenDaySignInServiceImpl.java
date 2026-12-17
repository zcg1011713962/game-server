package game.hall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import game.common.constant.AssetType;
import game.hall.asset.HallAssetBizType;
import game.hall.asset.HallAssetTaskService;
import game.hall.exception.HallException;
import game.hall.mybatis.domain.DbActivityConfig;
import game.hall.mybatis.domain.DbActivitySignInRecord;
import game.hall.mybatis.service.DbActivityConfigService;
import game.hall.mybatis.service.DbActivitySignInRecordService;
import game.hall.service.SevenDaySignInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SevenDaySignInServiceImpl implements SevenDaySignInService {
    private static final long DEFAULT_ACTIVITY_ID = 1001L;
    private static final int ENABLED = 1;
    private static final int COIN = 1;
    private static final int CYCLE_DAYS = 7;

    @Autowired
    private DbActivityConfigService configService;
    @Autowired
    private DbActivitySignInRecordService recordService;
    @Autowired
    private HallAssetTaskService assetTaskService;

    @Override
    public Map<String, Object> getStatus(Long userId, Long activityId) {
        if (userId == null) {
            throw new HallException("User is not logged in");
        }
        ActivityConfig config = loadConfig(activityId);
        Date cycleStart = findCycleStart(userId, config.activityId);
        int currentDay = cycleStart == null ? 1 : calculateDay(cycleStart);
        List<DbActivitySignInRecord> records = cycleStart == null ? List.of() : listRecords(userId, config.activityId, cycleStart);
        return buildStatus(config, cycleStart, currentDay, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claim(Long userId, Long activityId) {
        if (userId == null) {
            throw new HallException("User is not logged in");
        }
        ActivityConfig config = loadConfig(activityId);
        Date cycleStart = findCycleStart(userId, config.activityId);
        if (cycleStart == null || calculateDay(cycleStart) > CYCLE_DAYS) {
            cycleStart = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
        int signDay = calculateDay(cycleStart);
        if (signDay > config.cycleDays) {
            cycleStart = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
            signDay = 1;
        }
        DbActivitySignInRecord existing = recordService.getOne(new LambdaQueryWrapper<DbActivitySignInRecord>()
                .eq(DbActivitySignInRecord::getUserId, userId)
                .eq(DbActivitySignInRecord::getActivityId, config.activityId)
                .eq(DbActivitySignInRecord::getCycleStartAt, cycleStart)
                .eq(DbActivitySignInRecord::getSignDay, signDay));
        if (existing != null) {
            throw new HallException("Today's reward has already been claimed");
        }
        Reward reward = config.reward(signDay);
        if (reward == null) {
            throw new HallException("Reward configuration is missing");
        }
        if (reward.assetType != COIN) {
            throw new HallException("Unsupported reward asset type");
        }
        DbActivitySignInRecord record = new DbActivitySignInRecord();
        Date now = new Date();
        record.setUserId(userId);
        record.setActivityId(config.activityId);
        record.setCycleStartAt(cycleStart);
        record.setSignDay(signDay);
        record.setAssetType(reward.assetType);
        record.setRewardAmount(reward.amount);
        record.setClaimedAt(now);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        if (!recordService.save(record)) throw new HallException("Could not save sign-in record");
        assetTaskService.enqueue(userId, HallAssetBizType.SIGN_IN,
                userId + ":" + config.activityId + ":" + cycleStart.getTime() + ":" + signDay,
                0, reward.amount);
        return getStatus(userId, config.activityId);
    }

    private ActivityConfig loadConfig(Long activityId) {
        long id = activityId == null ? DEFAULT_ACTIVITY_ID : activityId;
        DbActivityConfig entity = configService.getOne(new LambdaQueryWrapper<DbActivityConfig>()
                .eq(DbActivityConfig::getActivityId, id)
                .eq(DbActivityConfig::getEnabled, ENABLED));
        if (entity == null) {
            throw new HallException("Activity is not available");
        }
        return ActivityConfig.parse(entity);
    }

    private Date findCycleStart(Long userId, Long activityId) {
        DbActivitySignInRecord record = recordService.getOne(new LambdaQueryWrapper<DbActivitySignInRecord>()
                .eq(DbActivitySignInRecord::getUserId, userId)
                .eq(DbActivitySignInRecord::getActivityId, activityId)
                .orderByDesc(DbActivitySignInRecord::getCycleStartAt)
                .last("LIMIT 1"));
        return record == null ? null : record.getCycleStartAt();
    }

    private List<DbActivitySignInRecord> listRecords(Long userId, Long activityId, Date cycleStart) {
        return recordService.list(new LambdaQueryWrapper<DbActivitySignInRecord>()
                .eq(DbActivitySignInRecord::getUserId, userId)
                .eq(DbActivitySignInRecord::getActivityId, activityId)
                .eq(DbActivitySignInRecord::getCycleStartAt, cycleStart)
                .orderByAsc(DbActivitySignInRecord::getSignDay));
    }

    private int calculateDay(Date cycleStart) {
        LocalDate start = cycleStart.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return (int) (java.time.temporal.ChronoUnit.DAYS.between(start, LocalDate.now()) + 1);
    }

    private Map<String, Object> buildStatus(ActivityConfig config, Date cycleStart, int currentDay,
                                             List<DbActivitySignInRecord> records) {
        Map<Integer, DbActivitySignInRecord> claimed = new HashMap<>();
        records.forEach(record -> claimed.put(record.getSignDay(), record));
        List<Map<String, Object>> rewards = new ArrayList<>();
        for (Reward reward : config.rewards) {
            Map<String, Object> item = new HashMap<>();
            item.put("day", reward.day);
            item.put("assetType", reward.assetType);
            item.put("amount", reward.amount);
            item.put("claimed", claimed.containsKey(reward.day));
            rewards.add(item);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("activityId", config.activityId);
        result.put("cycleStartAt", cycleStart);
        result.put("currentDay", Math.min(currentDay, config.cycleDays));
        result.put("canClaim", !claimed.containsKey(Math.min(currentDay, config.cycleDays)) && currentDay <= config.cycleDays);
        result.put("claimedDays", new ArrayList<>(claimed.keySet()));
        result.put("rewards", rewards);
        return result;
    }

    private static final class ActivityConfig {
        private final long activityId;
        private final int cycleDays;
        private final List<Reward> rewards;

        private ActivityConfig(long activityId, int cycleDays, List<Reward> rewards) {
            this.activityId = activityId;
            this.cycleDays = cycleDays;
            this.rewards = rewards;
        }

        private static ActivityConfig parse(DbActivityConfig entity) {
            JSONObject json = JSON.parseObject(entity.getConfigJson());
            int days = json.getIntValue("cycleDays", CYCLE_DAYS);
            JSONArray array = json.getJSONArray("rewards");
            List<Reward> rewards = new ArrayList<>();
            if (array != null) {
                for (int i = 0; i < array.size(); i++) {
                    JSONObject item = array.getJSONObject(i);
                    rewards.add(new Reward(item.getIntValue("day"), item.getIntValue("assetType"), item.getLongValue("amount")));
                }
            }
            return new ActivityConfig(entity.getActivityId(), days, rewards);
        }

        private Reward reward(int day) {
            return rewards.stream().filter(item -> item.day == day).findFirst().orElse(null);
        }
    }

    private record Reward(int day, int assetType, long amount) {
    }
}
