package game.hall.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;

import java.util.Date;

/**
 * @TableName db_user_asset
 */
@TableName("db_user_asset")
public class DbUserBag {
    private Long id;

    private Long userId;

    @TableField("asset_code")
    private String propCode;

    @TableField("amount")
    private Long propCount;

    @TableField("expire_at")
    private Date expireTime;

    @TableField("created_at")
    private Date createTime;

    @TableField("updated_at")
    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPropCode() {
        return propCode;
    }

    public void setPropCode(String propCode) {
        this.propCode = propCode;
    }

    public Long getPropCount() {
        return propCount;
    }

    public void setPropCount(Long propCount) {
        this.propCount = propCount;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}