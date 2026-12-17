package game.hall.entity.res;

import lombok.Data;

@Data
public class MailVO {
    private String mailId;
    private Integer category;
    private String title;
    private String content;
    private Long rewardCoins;
    private Long publishAt;
    private Long expireAt;
    private Long readAt;
    private Long claimedAt;
    private Boolean unread;
    private Boolean claimable;
}
