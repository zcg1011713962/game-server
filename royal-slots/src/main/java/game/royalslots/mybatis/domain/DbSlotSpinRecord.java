package game.royalslots.mybatis.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("db_slot_spin_record")
public class DbSlotSpinRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Integer gameId;
    private Long userId;
    private String requestId;
    private Long betCoins;
    private Long winCoins;
    private Long balanceAfter;
    private Integer settleStatus;
    private String resultJson;
    private Integer configVersion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
