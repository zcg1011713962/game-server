package game.common.slots;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.security.SecureRandom;
import java.util.Set;

/** Shared schema-v1 line-slot configuration. RNG weights stay on the server. */
public final class SlotMathConfig {
    private final JSONObject json;
    private final int gameId;
    private final int configVersion;

    private SlotMathConfig(JSONObject json, int gameId, int configVersion) {
        this.json = json;
        this.gameId = gameId;
        this.configVersion = configVersion;
    }

    public static SlotMathConfig parse(String text, int expectedGameId, int expectedVersion) {
        JSONObject root = JSON.parseObject(text);
        require(root != null, "Game configuration is empty");
        require(integer(root.get("schemaVersion")) == 1, "Unsupported slot configuration schema");
        require(integer(root.get("gameId")) == expectedGameId, "Game ID mismatch");
        require(integer(root.get("configVersion")) == expectedVersion, "Configuration version mismatch");
        int columns = integer(root.get("columns"));
        int rows = integer(root.get("rows"));
        require(columns >= 3 && columns <= 8 && rows >= 2 && rows <= 5, "Invalid reel dimensions");
        JSONArray lines = root.getJSONArray("paylines");
        require(lines != null && !lines.isEmpty() && lines.size() <= 100, "Invalid paylines");
        Set<String> uniqueLines = new HashSet<>();
        for (Object lineValue : lines) {
            require(lineValue instanceof JSONArray, "Invalid payline");
            JSONArray line = (JSONArray) lineValue;
            require(line.size() == columns, "Invalid payline length");
            for (Object row : line) require(integer(row) >= 0 && integer(row) < rows, "Invalid payline row");
            require(uniqueLines.add(line.toJSONString()), "Duplicate payline");
        }
        JSONArray bets = root.getJSONArray("betCoins");
        require(bets != null && !bets.isEmpty(), "Invalid bet levels");
        long previousBet = 0;
        for (Object value : bets) {
            long bet = natural(value);
            require(bet > previousBet && bet % lines.size() == 0, "Invalid bet level");
            previousBet = bet;
        }
        JSONArray symbols = root.getJSONArray("symbols");
        require(symbols != null && !symbols.isEmpty(), "Missing symbols");
        Set<Integer> symbolIds = new HashSet<>();
        long highestMultiplier = 0;
        for (Object value : symbols) {
            require(value instanceof JSONObject, "Invalid symbol");
            JSONObject symbol = (JSONObject) value;
            int id = integer(symbol.get("id"));
            require(id > 0 && symbolIds.add(id), "Duplicate or invalid symbol ID");
            JSONObject pays = symbol.getJSONObject("pays");
            require(pays != null && pays.size() == columns - 2, "Invalid paytable");
            long previousPay = 0;
            for (int count = 3; count <= columns; count++) {
                long pay = natural(pays.get(Integer.toString(count)));
                require(pay >= previousPay, "Paytable must be nondecreasing");
                previousPay = pay;
            }
            highestMultiplier = Math.max(highestMultiplier, previousPay);
        }
        JSONArray reels = root.getJSONArray("reelWeights");
        require(reels != null && reels.size() == columns, "Invalid reel weights");
        for (Object value : reels) {
            require(value instanceof JSONObject, "Invalid reel weights");
            JSONObject reel = (JSONObject) value;
            require(reel.size() == symbolIds.size(), "Reel symbol set mismatch");
            long total = 0;
            for (int id : symbolIds) total = Math.addExact(total, natural(reel.get(Integer.toString(id))));
            require(total > 0, "Reel has no symbols");
        }
        long maxPayout = natural(root.get("maxPayoutCoins"));
        require(maxPayout > 0, "Invalid maximum payout");
        Math.multiplyExact(previousBet, highestMultiplier);
        int target = integer(root.get("targetRtpBps"));
        int tolerance = integer(root.get("rtpToleranceBps"));
        require(target >= 0 && target <= 10000 && tolerance >= 0 && tolerance <= 10000, "Invalid RTP target");
        return new SlotMathConfig(root, expectedGameId, expectedVersion);
    }

    public int version() { return configVersion; }

    public List<Long> betOptions() {
        List<Long> options = new ArrayList<>();
        for (Object value : json.getJSONArray("betCoins")) options.add(((Number) value).longValue());
        return options;
    }

    public boolean allowsBet(long betCoins) {
        for (Object value : json.getJSONArray("betCoins")) {
            if (((Number) value).longValue() == betCoins) return true;
        }
        return false;
    }

    public SpinOutcome draw(SecureRandom random, long betCoins) {
        require(allowsBet(betCoins), "Invalid bet level");
        JSONArray reels = json.getJSONArray("reelWeights");
        int rows = json.getIntValue("rows");
        List<List<Integer>> matrix = new ArrayList<>();
        for (Object reelValue : reels) {
            JSONObject reel = (JSONObject) reelValue;
            List<Integer> cells = new ArrayList<>();
            long totalWeight = 0;
            for (Object weight : reel.values()) totalWeight = Math.addExact(totalWeight, ((Number) weight).longValue());
            for (int row = 0; row < rows; row++) {
                long pick = random.nextLong(totalWeight);
                int chosen = 0;
                for (Map.Entry<String, Object> entry : reel.entrySet()) {
                    pick -= ((Number) entry.getValue()).longValue();
                    if (pick < 0) {
                        chosen = Integer.parseInt(entry.getKey());
                        break;
                    }
                }
                cells.add(chosen);
            }
            matrix.add(cells);
        }
        Map<Integer, JSONObject> symbols = new LinkedHashMap<>();
        for (Object value : json.getJSONArray("symbols")) {
            JSONObject symbol = (JSONObject) value;
            symbols.put(symbol.getIntValue("id"), symbol);
        }
        JSONArray paylines = json.getJSONArray("paylines");
        long lineBet = betCoins / paylines.size();
        long rawWin = 0;
        List<Map<String, Object>> wins = new ArrayList<>();
        for (int index = 0; index < paylines.size(); index++) {
            JSONArray line = (JSONArray) paylines.get(index);
            int symbolId = matrix.get(0).get(line.getIntValue(0));
            int matched = 1;
            while (matched < matrix.size() && matrix.get(matched).get(line.getIntValue(matched)) == symbolId) matched++;
            if (matched < 3) continue;
            long multiplier = symbols.get(symbolId).getJSONObject("pays").getLongValue(Integer.toString(matched));
            long amount = Math.multiplyExact(lineBet, multiplier);
            rawWin = Math.addExact(rawWin, amount);
            wins.add(Map.of("lineIndex", index, "symbolId", symbolId, "count", matched, "winCoins", amount));
        }
        long maxPayout = json.getLongValue("maxPayoutCoins");
        return new SpinOutcome(matrix, wins, Math.min(rawWin, maxPayout), rawWin > maxPayout);
    }

    public record SpinOutcome(List<List<Integer>> matrix, List<Map<String, Object>> winLines,
                              long winCoins, boolean capped) {
    }

    public Map<String, Object> publicPaytable(boolean enabled) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("gameId", gameId);
        result.put("configVersion", configVersion);
        result.put("enabled", enabled);
        result.put("columns", json.getIntValue("columns"));
        result.put("rows", json.getIntValue("rows"));
        result.put("betCoins", new ArrayList<>(json.getJSONArray("betCoins")));
        result.put("paylines", new ArrayList<>(json.getJSONArray("paylines")));
        List<Map<String, Object>> visibleSymbols = new ArrayList<>();
        for (Object value : json.getJSONArray("symbols")) {
            JSONObject symbol = (JSONObject) value;
            visibleSymbols.add(Map.of("id", symbol.getIntValue("id"), "name", symbol.getString("name"),
                    "pays", new LinkedHashMap<>(symbol.getJSONObject("pays"))));
        }
        result.put("symbols", visibleSymbols);
        return result;
    }

    private static int integer(Object value) {
        long number = natural(value);
        require(number <= Integer.MAX_VALUE, "Integer out of range");
        return (int) number;
    }

    private static long natural(Object value) {
        require(value instanceof Number, "Expected numeric configuration value");
        Number number = (Number) value;
        long result = number.longValue();
        require(result >= 0 && String.valueOf(value).equals(Long.toString(result)), "Invalid integer configuration value");
        return result;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
