package game.hall.entity.req;

import lombok.Data;

@Data
public class WithdrawalCreateReq {
    private String requestId;
    private Long coins;
    private String address;
}
