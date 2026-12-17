package game.hall.asset;

public enum HallAssetBizType {
    WITHDRAWAL(2), SIGN_IN(3), MAIL(4), REGISTRATION(7);

    private final int code;
    HallAssetBizType(int code) { this.code = code; }
    public int code() { return code; }
}
