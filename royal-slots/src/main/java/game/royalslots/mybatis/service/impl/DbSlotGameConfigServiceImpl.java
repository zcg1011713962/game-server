package game.royalslots.mybatis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import game.royalslots.mybatis.domain.DbSlotGameConfig;
import game.royalslots.mybatis.mapper.DbSlotGameConfigMapper;
import game.royalslots.mybatis.service.DbSlotGameConfigService;
import org.springframework.stereotype.Service;

@Service
public class DbSlotGameConfigServiceImpl extends ServiceImpl<DbSlotGameConfigMapper, DbSlotGameConfig>
        implements DbSlotGameConfigService {
}
