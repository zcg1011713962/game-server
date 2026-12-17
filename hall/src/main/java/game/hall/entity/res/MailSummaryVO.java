package game.hall.entity.res;

import lombok.Data;

@Data
public class MailSummaryVO {
    private Long inboxCount;
    private Long systemCount;
    private Long unreadCount;
    private Long unclaimedCount;
    private Boolean redDot;
}
