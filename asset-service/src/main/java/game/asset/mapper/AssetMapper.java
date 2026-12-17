package game.asset.mapper;

import game.asset.model.AssetOperation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AssetMapper {
    @Select("SELECT gold FROM db_user WHERE id = #{userId}")
    Long balance(@Param("userId") Long userId);

    @Select("SELECT gold FROM db_user WHERE id = #{userId} FOR UPDATE")
    Long lockBalance(@Param("userId") Long userId);

    @Select("SELECT id, user_id, biz_type, biz_id, debit, credit, balance_after "
            + "FROM db_asset_operation WHERE biz_type = #{bizType} AND biz_id = #{bizId}")
    AssetOperation findOperation(@Param("bizType") Integer bizType, @Param("bizId") String bizId);

    @Update("UPDATE db_user SET gold = #{balance}, update_time = NOW() WHERE id = #{userId}")
    int setBalance(@Param("userId") Long userId, @Param("balance") Long balance);

    @Insert("INSERT INTO db_asset_operation (user_id, biz_type, biz_id, debit, credit, balance_after, created_at, updated_at) "
            + "VALUES (#{userId}, #{bizType}, #{bizId}, #{debit}, #{credit}, #{balanceAfter}, NOW(3), NOW(3))")
    int insertOperation(AssetOperation operation);
}