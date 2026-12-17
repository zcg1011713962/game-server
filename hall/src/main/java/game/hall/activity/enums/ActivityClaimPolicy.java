package game.hall.activity.enums;

/** Activity claim policies. */
public enum ActivityClaimPolicy {
    NO_MAKEUP(1);
    private final int code;
    ActivityClaimPolicy(int code) { this.code = code; }
    public int getCode() { return code; }
}
