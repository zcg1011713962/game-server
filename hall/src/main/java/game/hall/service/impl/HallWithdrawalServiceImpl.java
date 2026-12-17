package game.hall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import game.hall.asset.HallAssetBizType;
import game.hall.asset.HallAssetTaskService;
import game.hall.exception.HallException;
import game.hall.mybatis.domain.DbConfig;
import game.hall.mybatis.domain.DbHallWithdrawalOrder;
import game.hall.mybatis.domain.DbUser;
import game.hall.mybatis.mapper.DbConfigMapper;
import game.hall.mybatis.mapper.DbHallWithdrawalOrderMapper;
import game.hall.mybatis.mapper.DbUserMapper;
import game.hall.service.HallWithdrawalService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HallWithdrawalServiceImpl implements HallWithdrawalService {
    private static final String CONFIG_KEY = "withdrawal";
    private static final String NETWORK = "USDT-TRC20";
    private static final String BASE58 = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";

    private final DbConfigMapper configMapper;
    private final DbUserMapper userMapper;
    private final DbHallWithdrawalOrderMapper orderMapper;
    private final HallAssetTaskService assetTaskService;

    public HallWithdrawalServiceImpl(DbConfigMapper configMapper, DbUserMapper userMapper,
                                     DbHallWithdrawalOrderMapper orderMapper, HallAssetTaskService assetTaskService) {
        this.configMapper = configMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.assetTaskService = assetTaskService;
    }

    @Override
    public Map<String, Object> getConfig(Long userId) {
        Rules rules = loadRules();
        DbUser user = requireUser(userId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enabled", rules.enabled);
        result.put("network", NETWORK);
        result.put("balanceCoins", user.getGold() == null ? 0L : user.getGold());
        result.put("coinsPerUsdt", rules.coinsPerUsdt);
        result.put("minCoins", rules.minCoins);
        result.put("maxCoins", rules.maxCoins);
        result.put("feeUsdt", rules.feeUsdt.toPlainString());
        return result;
    }

    @Override
    public Map<String, Object> quote(Long userId, Long coins, String address) {
        Rules rules = loadRules();
        Amounts amounts = validateAndCalculate(userId, coins, address, rules);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("coins", coins);
        result.put("network", NETWORK);
        result.put("address", address);
        result.put("grossUsdt", amounts.gross.toPlainString());
        result.put("feeUsdt", rules.feeUsdt.toPlainString());
        result.put("netUsdt", amounts.net.toPlainString());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DbHallWithdrawalOrder create(Long userId, String requestId, Long coins, String address) {
        if (requestId == null || !requestId.matches("[A-Za-z0-9_-]{16,64}")) {
            throw new HallException("Invalid withdrawal request id");
        }
        if (userId == null) throw new HallException("User id is required");
        DbHallWithdrawalOrder prior = orderMapper.selectOne(new LambdaQueryWrapper<DbHallWithdrawalOrder>()
                .eq(DbHallWithdrawalOrder::getUserId, userId)
                .eq(DbHallWithdrawalOrder::getRequestId, requestId));
        if (prior != null) return sameRequest(prior, coins, address);

        Rules rules = loadRules();
        Amounts amounts = validateAndCalculate(userId, coins, address, rules);
        DbHallWithdrawalOrder order = new DbHallWithdrawalOrder();
        order.setUserId(userId);
        order.setRequestId(requestId);
        order.setCoins(coins);
        order.setCoinsPerUsdt(rules.coinsPerUsdt);
        order.setGrossUsdt(amounts.gross);
        order.setFeeUsdt(rules.feeUsdt);
        order.setNetUsdt(amounts.net);
        order.setToAddress(address);
        order.setStatus(WithdrawalStatus.PENDING_ASSET.getCode());
        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException exception) {
            DbHallWithdrawalOrder concurrent = orderMapper.selectOne(new LambdaQueryWrapper<DbHallWithdrawalOrder>()
                    .eq(DbHallWithdrawalOrder::getUserId, userId)
                    .eq(DbHallWithdrawalOrder::getRequestId, requestId));
            if (concurrent != null) return sameRequest(concurrent, coins, address);
            throw exception;
        }
        assetTaskService.enqueue(userId, HallAssetBizType.WITHDRAWAL,
                String.valueOf(order.getId()), coins, 0);
        return order;
    }

    @Override
    public List<DbHallWithdrawalOrder> history(Long userId, Integer page) {
        requireUser(userId);
        long current = page == null || page < 1 ? 1 : page;
        return orderMapper.selectPage(new Page<>(current, 20), new LambdaQueryWrapper<DbHallWithdrawalOrder>()
                .eq(DbHallWithdrawalOrder::getUserId, userId)
                .orderByDesc(DbHallWithdrawalOrder::getCreatedAt)).getRecords();
    }

    private DbHallWithdrawalOrder sameRequest(DbHallWithdrawalOrder order, Long coins, String address) {
        if (!order.getCoins().equals(coins) || !order.getToAddress().equals(address)) {
            throw new HallException("Withdrawal request id is already in use");
        }
        return order;
    }

    private Amounts validateAndCalculate(Long userId, Long coins, String address, Rules rules) {
        if (!rules.enabled) throw new HallException("Withdrawal service is disabled");
        if (coins == null || coins < rules.minCoins || coins > rules.maxCoins) {
            throw new HallException("Withdrawal amount is outside the allowed range");
        }
        if (!validTronAddress(address)) throw new HallException("Invalid TRC20 wallet address");
        DbUser user = requireUser(userId);
        if (user.getGold() == null || user.getGold() < coins) {
            throw new HallException("Insufficient coin balance");
        }
        BigDecimal gross = BigDecimal.valueOf(coins)
                .divide(BigDecimal.valueOf(rules.coinsPerUsdt), 6, RoundingMode.DOWN);
        BigDecimal net = gross.subtract(rules.feeUsdt);
        if (net.signum() <= 0) throw new HallException("Withdrawal amount must exceed the fee");
        return new Amounts(gross, net);
    }

    private DbUser requireUser(Long userId) {
        if (userId == null) throw new HallException("User id is required");
        DbUser user = userMapper.selectById(userId);
        if (user == null) throw new HallException("User not found");
        return user;
    }

    private Rules loadRules() {
        DbConfig row = configMapper.selectOne(new LambdaQueryWrapper<DbConfig>()
                .eq(DbConfig::getConfigKey, CONFIG_KEY));
        if (row == null || row.getValueStr() == null || row.getValueStr().isBlank()) {
            throw new HallException("Withdrawal configuration is missing");
        }
        try {
            JSONObject json = JSON.parseObject(row.getValueStr());
            JSONObject data = json.getJSONObject("withdrawal");
            if (data == null) throw new IllegalArgumentException();
            boolean enabled = data.getBooleanValue("enabled");
            long rate = data.getLongValue("coinsPerUsdt");
            long min = data.getLongValue("minCoins");
            long max = data.getLongValue("maxCoins");
            BigDecimal fee = new BigDecimal(data.getString("feeUsdt")).setScale(6, RoundingMode.UNNECESSARY);
            if (rate <= 0 || min <= 0 || max < min || fee.signum() < 0) throw new IllegalArgumentException();
            return new Rules(enabled, rate, min, max, fee);
        } catch (Exception exception) {
            throw new HallException("Withdrawal configuration is invalid");
        }
    }

    private boolean validTronAddress(String address) {
        if (address == null || !address.matches("T[1-9A-HJ-NP-Za-km-z]{33}")) return false;
        try {
            BigInteger value = BigInteger.ZERO;
            for (int i = 0; i < address.length(); i++) {
                value = value.multiply(BigInteger.valueOf(58)).add(BigInteger.valueOf(BASE58.indexOf(address.charAt(i))));
            }
            byte[] decoded = value.toByteArray();
            if (decoded.length == 26 && decoded[0] == 0) decoded = Arrays.copyOfRange(decoded, 1, 26);
            if (decoded.length != 25 || decoded[0] != 0x41) return false;
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] payload = Arrays.copyOf(decoded, 21);
            byte[] check = sha.digest(sha.digest(payload));
            return Arrays.equals(Arrays.copyOfRange(decoded, 21, 25), Arrays.copyOf(check, 4));
        } catch (Exception exception) {
            return false;
        }
    }

    private record Rules(boolean enabled, long coinsPerUsdt, long minCoins, long maxCoins, BigDecimal feeUsdt) { }
    private record Amounts(BigDecimal gross, BigDecimal net) { }
}
