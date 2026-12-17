package game.hall.mybatis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import game.hall.mybatis.domain.DbMailUserState;
import org.apache.ibatis.annotations.Param;

public interface DbMailUserStateMapper extends BaseMapper<DbMailUserState> {
    DbMailUserState selectForUpdate(@Param("userId") Long userId, @Param("mailId") Long mailId);
}
