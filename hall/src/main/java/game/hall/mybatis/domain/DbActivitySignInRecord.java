package game.hall.mybatis.domain;

import java.util.Date;

/**
 * @TableName db_activity_sign_in_record
 */
public class DbActivitySignInRecord {
    private Long id;
    private Long userId;
    private Long activityId;
    private Date cycleStartAt;
    private Integer signDay;
    private Integer assetType;
    private Long rewardAmount;
    private Date claimedAt;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public Date getCycleStartAt() { return cycleStartAt; }
    public void setCycleStartAt(Date cycleStartAt) { this.cycleStartAt = cycleStartAt; }
    public Integer getSignDay() { return signDay; }
    public void setSignDay(Integer signDay) { this.signDay = signDay; }
    public Integer getAssetType() { return assetType; }
    public void setAssetType(Integer assetType) { this.assetType = assetType; }
    public Long getRewardAmount() { return rewardAmount; }
    public void setRewardAmount(Long rewardAmount) { this.rewardAmount = rewardAmount; }
    public Date getClaimedAt() { return claimedAt; }
    public void setClaimedAt(Date claimedAt) { this.claimedAt = claimedAt; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
