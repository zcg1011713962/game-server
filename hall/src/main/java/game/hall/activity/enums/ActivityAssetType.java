package game.hall.activity.enums;

/** Activity reward asset types. */
public enum ActivityAssetType {
    COIN(1);
    private final int code;
    ActivityAssetType(int code) { this.code = code; }
    public int getCode() { return code; }
}
