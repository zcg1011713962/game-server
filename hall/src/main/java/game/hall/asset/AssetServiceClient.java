package game.hall.asset;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class AssetServiceClient {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final String url;
    private final String key;

    public AssetServiceClient(@Value("${asset.service.url:http://127.0.0.1:18082}") String url,
                              @Value("${asset.service.key:}") String key) {
        this.url = url;
        this.key = key;
    }

    public long settle(HallAssetTask task) {
        if (key == null || key.isBlank()) throw new IllegalStateException("Asset service key is missing");
        JSONObject body = new JSONObject();
        body.put("userId", task.getUserId());
        body.put("bizType", task.getBizType());
        body.put("bizId", task.getBizId());
        body.put("debit", task.getDebit());
        body.put("credit", task.getCredit());
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/internal/assets/settle"))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .header("X-Internal-Key", key)
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.toJSONString(body)))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject result = JSON.parseObject(response.body());
            if (response.statusCode() == 409 && "Insufficient coins".equals(result.getString("error"))) {
                throw new InsufficientCoinsException();
            }
            if (response.statusCode() != 200 || result == null || !result.containsKey("balance")) {
                throw new IllegalStateException("Asset service returned HTTP " + response.statusCode());
            }
            return result.getLongValue("balance");
        } catch (InsufficientCoinsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Asset service request failed", ex);
        }
    }

    public static class InsufficientCoinsException extends RuntimeException {
        public InsufficientCoinsException() { super("Insufficient coins"); }
    }
}
