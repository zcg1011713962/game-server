package game.asset.api;

public record SettleResponse(Long userId, Long balance, Long debit, Long credit, boolean replayed) {
}