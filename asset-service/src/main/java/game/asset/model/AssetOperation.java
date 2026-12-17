package game.asset.model;

import lombok.Data;

@Data
public class AssetOperation {
    private Long id;
    private Long userId;
    private Integer bizType;
    private String bizId;
    private Long debit;
    private Long credit;
    private Long balanceAfter;
}