package game.royalslots.mybatis.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("db_slot_game_config")
public class DbSlotGameConfig {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Integer gameId;
    private Integer configVersion;
    private String configJson;
    private Integer enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
