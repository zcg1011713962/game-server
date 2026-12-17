package game.hall.asset;

import lombok.Data;

@Data
public class HallAssetTask {
    private Long id;
    private Long userId;
    private Integer bizType;
    private String bizId;
    private Long debit;
    private Long credit;
    private Integer status;
    private String lastError;
}
