package game.royalslots.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import game.common.slots.SlotMathConfig;
import game.royalslots.mybatis.domain.DbSlotGameConfig;
import game.royalslots.mybatis.service.DbSlotGameConfigService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RoyalSlotsConfigService {
    public static final int GAME_ID = 1001;
    private final DbSlotGameConfigService configService;

    public RoyalSlotsConfigService(DbSlotGameConfigService configService) {
        this.configService = configService;
    }

    public SlotMathConfig activeConfig() {
        DbSlotGameConfig row = findConfig();
        if (!Integer.valueOf(1).equals(row.getEnabled())) {
            throw new IllegalStateException("Game is not enabled");
        }
        return SlotMathConfig.parse(row.getConfigJson(), row.getGameId(), row.getConfigVersion());
    }

    private DbSlotGameConfig findConfig() {
        DbSlotGameConfig row = configService.getOne(new LambdaQueryWrapper<DbSlotGameConfig>()
                .eq(DbSlotGameConfig::getGameId, GAME_ID), false);
        if (row == null) throw new IllegalStateException("Game configuration is missing");
        return row;
    }

    public Map<String, Object> paytable() {
        DbSlotGameConfig row = findConfig();
        SlotMathConfig config = SlotMathConfig.parse(row.getConfigJson(), row.getGameId(), row.getConfigVersion());
        return config.publicPaytable(Integer.valueOf(1).equals(row.getEnabled()));
    }
}
