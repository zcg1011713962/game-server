package game.hall.asset;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface HallAssetTaskMapper {
    @Insert("INSERT INTO db_hall_asset_task (user_id,biz_type,biz_id,debit,credit,status,created_at,updated_at) "
            + "VALUES (#{userId},#{bizType},#{bizId},#{debit},#{credit},0,NOW(3),NOW(3))")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HallAssetTask task);

    @Select("SELECT id,user_id,biz_type,biz_id,debit,credit,status,last_error "
            + "FROM db_hall_asset_task WHERE id = #{id}")
    HallAssetTask get(@Param("id") Long id);

    @Select("SELECT id,user_id,biz_type,biz_id,debit,credit,status,last_error "
            + "FROM db_hall_asset_task WHERE status = 0 ORDER BY id LIMIT 100")
    List<HallAssetTask> pending();

    @Update("UPDATE db_hall_asset_task SET status = 1,last_error = NULL,updated_at = NOW(3) "
            + "WHERE id = #{id} AND status = 0")
    int complete(@Param("id") Long id);

    @Update("UPDATE db_hall_asset_task SET status = 2,last_error = #{error},updated_at = NOW(3) "
            + "WHERE id = #{id} AND status = 0")
    int fail(@Param("id") Long id, @Param("error") String error);

    @Update("UPDATE db_hall_asset_task SET last_error = #{error},updated_at = NOW(3) "
            + "WHERE id = #{id} AND status = 0")
    int noteError(@Param("id") Long id, @Param("error") String error);
}
