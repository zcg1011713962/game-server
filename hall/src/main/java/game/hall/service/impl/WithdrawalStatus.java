package game.hall.service.impl;

public enum WithdrawalStatus {
    PENDING_REVIEW(1),
    APPROVED(2),
    REJECTED(3),
    COMPLETED(4),
    FAILED(5),
    PENDING_ASSET(6);

    private final int code;

    WithdrawalStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
