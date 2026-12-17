package game.hall.asset;

import game.common.constant.RedisKeyConstants;
import game.common.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HallAssetTaskProcessor {
    private final HallAssetTaskMapper taskMapper;
    private final AssetServiceClient client;
    private final HallAssetTaskCompletionService completionService;
    private final RedisUtil redisUtil;

    public HallAssetTaskProcessor(HallAssetTaskMapper taskMapper, AssetServiceClient client,
                                  RedisUtil redisUtil, HallAssetTaskCompletionService completionService) {
        this.taskMapper = taskMapper;
        this.client = client;
        this.redisUtil = redisUtil;
        this.completionService = completionService;
    }

    @Scheduled(fixedDelay = 5000)
    public void retryPending() {
        for (HallAssetTask task : taskMapper.pending()) process(task.getId());
    }

    public void process(Long id) {
        HallAssetTask task = null;
        try {
            task = taskMapper.get(id);
            if (task == null || task.getStatus() != 0) return;
            client.settle(task);
            completionService.complete(task);
            redisUtil.del(RedisKeyConstants.player(task.getUserId()));
        } catch (AssetServiceClient.InsufficientCoinsException ex) {
            try {
                completionService.insufficient(task);
            } catch (Exception failure) {
                log.warn("Asset task {} failure state is pending retry: {}", id, failure.getMessage());
            }
        } catch (Exception ex) {
            log.warn("Asset task {} is pending retry: {}", id, ex.getMessage());
            // The scheduled retry will process the still-pending task.
        }
    }

}
