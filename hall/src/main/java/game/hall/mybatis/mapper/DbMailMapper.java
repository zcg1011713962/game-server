package game.hall.mybatis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import game.hall.mybatis.domain.DbMail;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

public interface DbMailMapper extends BaseMapper<DbMail> {
    Long lockUser(@Param("userId") Long userId);
    List<DbMail> pageVisible(@Param("userId") Long userId, @Param("category") Integer category,
                             @Param("now") Date now, @Param("offset") long offset, @Param("size") int size);
    long countVisible(@Param("userId") Long userId, @Param("category") Integer category, @Param("now") Date now);
    long countUnread(@Param("userId") Long userId, @Param("now") Date now);
    long countUnclaimed(@Param("userId") Long userId, @Param("now") Date now);
    List<DbMail> listClaimable(@Param("userId") Long userId, @Param("now") Date now);
    List<DbMail> listDeletable(@Param("userId") Long userId, @Param("category") Integer category,
                               @Param("readOnly") boolean readOnly, @Param("now") Date now);
}
