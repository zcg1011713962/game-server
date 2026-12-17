package game.hall.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.util.Date;

@Data
@TableName("db_mail_user_state")
public class DbMailUserState {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long mailId;
    private Date readAt;
    private Date claimedAt;
    private Date deletedAt;
    private Date createdAt;
    private Date updatedAt;
}
