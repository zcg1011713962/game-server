package game.royalslots.mybatis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import game.royalslots.mybatis.domain.DbSlotSpinRecord;
import game.royalslots.mybatis.mapper.DbSlotSpinRecordMapper;
import game.royalslots.mybatis.service.DbSlotSpinRecordService;
import org.springframework.stereotype.Service;

@Service
public class DbSlotSpinRecordServiceImpl extends ServiceImpl<DbSlotSpinRecordMapper, DbSlotSpinRecord>
        implements DbSlotSpinRecordService {
}
