package game.hall.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.util.Date;

@Data
@TableName("db_mail")
public class DbMail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String bizKey;
    private Integer category;
    private Integer scopeType;
    private Long targetUserId;
    private String contentJson;
    private Long rewardCoins;
    private Integer status;
    private Date publishAt;
    private Date expireAt;
    private Date createdAt;
    private Date updatedAt;
}
