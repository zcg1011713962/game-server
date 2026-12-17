package game.hall.mybatis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import game.hall.mybatis.domain.DbActivityConfig;
import game.hall.mybatis.mapper.DbActivityConfigMapper;
import game.hall.mybatis.service.DbActivityConfigService;
import org.springframework.stereotype.Service;

/** Basic persistence service implementation for db_activity_config. */
@Service
public class DbActivityConfigServiceImpl extends ServiceImpl<DbActivityConfigMapper, DbActivityConfig>
        implements DbActivityConfigService {
}
