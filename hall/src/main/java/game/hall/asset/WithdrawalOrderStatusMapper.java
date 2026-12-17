package game.hall.asset;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WithdrawalOrderStatusMapper {
    @Update("UPDATE db_hall_withdrawal_order SET status = #{ready},updated_at = NOW(3) "
                + "WHERE id = #{id} AND status = #{pending}")
    int markReserved(@Param("id") Long id, @Param("pending") int pending, @Param("ready") int ready);

    @Update("UPDATE db_hall_withdrawal_order SET status = #{failed},updated_at = NOW(3) "
                + "WHERE id = #{id} AND status = #{pending}")
    int markFailed(@Param("id") Long id, @Param("pending") int pending, @Param("failed") int failed);
}
