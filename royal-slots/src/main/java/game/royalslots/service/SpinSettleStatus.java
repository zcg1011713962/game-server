package game.royalslots.service;

public enum SpinSettleStatus {
    PENDING(0), SETTLED(1), INSUFFICIENT_COINS(2);

    private final int code;
    SpinSettleStatus(int code) { this.code = code; }
    public int code() { return code; }
}
