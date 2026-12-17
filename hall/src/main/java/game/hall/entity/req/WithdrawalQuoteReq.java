package game.hall.entity.req;

import lombok.Data;

@Data
public class WithdrawalQuoteReq {
    private Long coins;
    private String address;
}
