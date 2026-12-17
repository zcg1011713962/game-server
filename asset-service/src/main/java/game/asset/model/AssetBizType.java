package game.asset.model;

public enum AssetBizType {
    DEPOSIT(1),
    WITHDRAWAL(2),
    SIGN_IN(3),
    MAIL(4),
    ROYAL_SLOTS(6),
    REGISTRATION(7);

    private final int code;

    AssetBizType(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static boolean valid(int code) {
        for (AssetBizType type : values()) {
            if (type.code == code) return true;
        }
        return false;
    }
}