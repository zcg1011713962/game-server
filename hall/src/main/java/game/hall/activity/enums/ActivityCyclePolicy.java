package game.hall.activity.enums;

/** Activity cycle policies. */
public enum ActivityCyclePolicy {
    USER_FIRST_CLAIM(1);
    private final int code;
    ActivityCyclePolicy(int code) { this.code = code; }
    public int getCode() { return code; }
}
