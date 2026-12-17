package game.hall.mybatis.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("db_hall_withdrawal_order")
public class DbHallWithdrawalOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String requestId;
    private Long coins;
    private Long coinsPerUsdt;
    private BigDecimal grossUsdt;
    private BigDecimal feeUsdt;
    private BigDecimal netUsdt;
    private String toAddress;
    private Integer status;
    private String reviewRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
