package game.royalslots.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import game.common.slots.SlotMathConfig;
import game.royalslots.asset.RoyalSlotsAssetClient;
import game.royalslots.mybatis.domain.DbSlotSpinRecord;
import game.royalslots.mybatis.service.DbSlotSpinRecordService;
import game.royalslots.web.SpinRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class RoyalSlotsSpinService {
    private final DbSlotSpinRecordService records;
    private final RoyalSlotsConfigService configs;
    private final RoyalSlotsAssetClient assets;
    private final SecureRandom random = new SecureRandom();

    public RoyalSlotsSpinService(DbSlotSpinRecordService records, RoyalSlotsConfigService configs,
                                 RoyalSlotsAssetClient assets) {
        this.records = records;
        this.configs = configs;
        this.assets = assets;
    }

    public Map<String, Object> spin(Long userId, SpinRequest request) {
        if (request == null || request.requestId() == null || request.betCoins() == null) {
            throw new IllegalArgumentException("Invalid spin request");
        }
        String requestId = request.requestId();
        validateRequestId(requestId);
        long bet = request.betCoins();
        DbSlotSpinRecord record = find(userId, requestId);
        if (record == null) {
            SlotMathConfig config = configs.activeConfig();
            if (!config.allowsBet(bet)) throw new IllegalArgumentException("Invalid bet level");
            SlotMathConfig.SpinOutcome outcome = config.draw(random, bet);
            record = new DbSlotSpinRecord();
            record.setGameId(RoyalSlotsConfigService.GAME_ID);
            record.setUserId(userId);
            record.setRequestId(requestId);
            record.setBetCoins(bet);
            record.setWinCoins(outcome.winCoins());
            record.setSettleStatus(SpinSettleStatus.PENDING.code());
            record.setConfigVersion(config.version());
            record.setResultJson(JSON.toJSONString(Map.of("matrix", outcome.matrix(),
                    "winLines", outcome.winLines(), "capped", outcome.capped())));
            try {
                if (!records.save(record)) throw new IllegalStateException("Spin record was not saved");
            } catch (DuplicateKeyException duplicate) {
                record = find(userId, requestId);
                if (record == null) throw new IllegalStateException("Spin request is in progress", duplicate);
            }
        }
        if (!Integer.valueOf(RoyalSlotsConfigService.GAME_ID).equals(record.getGameId())) {
            throw new IllegalArgumentException("Request ID belongs to another game");
        }
        if (!record.getBetCoins().equals(bet)) throw new IllegalArgumentException("Request ID was used with a different bet");
        if (record.getSettleStatus() == SpinSettleStatus.PENDING.code()) settle(record);
        record = find(userId, requestId);
        return response(record);
    }

    public Map<String, Object> getRound(Long userId, String requestId) {
        validateRequestId(requestId);
        DbSlotSpinRecord record = find(userId, requestId);
        if (record == null || !Integer.valueOf(RoyalSlotsConfigService.GAME_ID).equals(record.getGameId())) {
            throw new IllegalArgumentException("Spin does not exist");
        }
        if (record.getSettleStatus() == SpinSettleStatus.PENDING.code()) settle(record);
        return response(find(userId, requestId));
    }

    public Map<String, Object> state(Long userId) {
        SlotMathConfig config = configs.activeConfig();
        long balance = assets.balance(userId);
        DbSlotSpinRecord last = records.getOne(new LambdaQueryWrapper<DbSlotSpinRecord>()
                .eq(DbSlotSpinRecord::getUserId, userId)
                .eq(DbSlotSpinRecord::getGameId, RoyalSlotsConfigService.GAME_ID)
                .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.SETTLED.code())
                .orderByDesc(DbSlotSpinRecord::getId).last("LIMIT 1"), false);
        DbSlotSpinRecord pending = records.getOne(new LambdaQueryWrapper<DbSlotSpinRecord>()
                .eq(DbSlotSpinRecord::getUserId, userId)
                .eq(DbSlotSpinRecord::getGameId, RoyalSlotsConfigService.GAME_ID)
                .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.PENDING.code())
                .orderByDesc(DbSlotSpinRecord::getId).last("LIMIT 1"), false);
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("gameId", RoyalSlotsConfigService.GAME_ID);
        state.put("configVersion", config.version());
        state.put("betCoins", config.betOptions());
        state.put("balance", balance);
        state.put("lastRoundId", last == null ? null : last.getId());
        state.put("pendingRequestId", pending == null ? null : pending.getRequestId());
        return state;
    }

    public Map<String, Object> history(Long userId, int current, int size) {
        if (current < 1 || size < 1 || size > 50) throw new IllegalArgumentException("Invalid pagination");
        Page<DbSlotSpinRecord> page = records.page(new Page<>(current, size),
                new LambdaQueryWrapper<DbSlotSpinRecord>()
                        .eq(DbSlotSpinRecord::getUserId, userId)
                        .eq(DbSlotSpinRecord::getGameId, RoyalSlotsConfigService.GAME_ID)
                        .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.SETTLED.code())
                        .orderByDesc(DbSlotSpinRecord::getId));
        List<Map<String, Object>> items = page.getRecords().stream().map(this::response).toList();
        return Map.of("records", items, "total", page.getTotal(), "current", current,
                "size", size, "pages", page.getPages());
    }

    @Scheduled(fixedDelay = 5000)
    public void recoverPending() {
        List<DbSlotSpinRecord> pending = records.list(new LambdaQueryWrapper<DbSlotSpinRecord>()
                .eq(DbSlotSpinRecord::getGameId, RoyalSlotsConfigService.GAME_ID)
                .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.PENDING.code())
                .orderByAsc(DbSlotSpinRecord::getId).last("LIMIT 100"));
        for (DbSlotSpinRecord record : pending) settle(record);
    }

    private void settle(DbSlotSpinRecord record) {
        try {
            long balance = assets.settle(record.getUserId(), record.getId(),
                    record.getBetCoins(), record.getWinCoins());
            records.update(new LambdaUpdateWrapper<DbSlotSpinRecord>()
                    .eq(DbSlotSpinRecord::getId, record.getId())
                    .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.PENDING.code())
                    .set(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.SETTLED.code())
                    .set(DbSlotSpinRecord::getBalanceAfter, balance));
        } catch (RoyalSlotsAssetClient.InsufficientCoinsException insufficient) {
            records.update(new LambdaUpdateWrapper<DbSlotSpinRecord>()
                    .eq(DbSlotSpinRecord::getId, record.getId())
                    .eq(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.PENDING.code())
                    .set(DbSlotSpinRecord::getSettleStatus, SpinSettleStatus.INSUFFICIENT_COINS.code()));
        } catch (RuntimeException exception) {
            log.warn("Royal Slots settlement pending, roundId={}", record.getId(), exception);
        }
    }

    private DbSlotSpinRecord find(Long userId, String requestId) {
        return records.getOne(new LambdaQueryWrapper<DbSlotSpinRecord>()
                .eq(DbSlotSpinRecord::getUserId, userId)
                .eq(DbSlotSpinRecord::getRequestId, requestId), false);
    }

    private Map<String, Object> response(DbSlotSpinRecord record) {
        if (record == null) throw new IllegalStateException("Spin record is missing");
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("requestId", record.getRequestId());
        response.put("roundId", record.getId());
        response.put("status", record.getSettleStatus());
        response.put("betCoins", record.getBetCoins());
        response.put("configVersion", record.getConfigVersion());
        if (record.getSettleStatus() == SpinSettleStatus.SETTLED.code()) {
            JSONObject result = JSON.parseObject(record.getResultJson());
            response.put("winCoins", record.getWinCoins());
            response.put("balanceAfter", record.getBalanceAfter());
            response.put("matrix", result.get("matrix"));
            response.put("winLines", result.get("winLines"));
            response.put("capped", result.getBooleanValue("capped"));
        }
        return response;
    }

    private void validateRequestId(String requestId) {
        if (requestId == null || requestId.length() > 64) throw new IllegalArgumentException("Invalid request ID");
        try { UUID.fromString(requestId); }
        catch (IllegalArgumentException exception) { throw new IllegalArgumentException("Invalid request ID"); }
    }
}
