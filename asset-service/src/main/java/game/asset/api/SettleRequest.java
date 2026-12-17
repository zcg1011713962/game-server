package game.asset.api;

public record SettleRequest(Long userId, Integer bizType, String bizId, Long debit, Long credit) {
}