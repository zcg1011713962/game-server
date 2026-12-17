package game.hall.mybatis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import game.hall.mybatis.domain.DbActivitySignInRecord;
import game.hall.mybatis.mapper.DbActivitySignInRecordMapper;
import game.hall.mybatis.service.DbActivitySignInRecordService;
import org.springframework.stereotype.Service;

/** Basic persistence service implementation for db_activity_sign_in_record. */
@Service
public class DbActivitySignInRecordServiceImpl extends ServiceImpl<DbActivitySignInRecordMapper, DbActivitySignInRecord>
        implements DbActivitySignInRecordService {
}
