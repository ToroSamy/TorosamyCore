package net.torosamy.torosamyCore.script;

public final class ScriptResult {
    private static final ScriptResult SUCCESS = new ScriptResult(Status.SUCCESS, "", 0);

    private static final ScriptResult NOT_MATCHED = new ScriptResult(Status.NOT_MATCHED, "", 0);

    private static final ScriptResult BREAK = new ScriptResult(Status.BREAK, "", 0);

    private final Status status;

    private final String modifier;

    private final long delayTicks;

    private ScriptResult(Status status, String modifier, long delayTicks) {
        this.status = status;
        this.modifier = modifier;
        this.delayTicks = delayTicks;
    }

    public static ScriptResult success() {
        return SUCCESS;
    }

    public static ScriptResult fail() {
        return fail("");
    }

    public static ScriptResult fail(String modifier) {
        return new ScriptResult(Status.FAILED, modifier, 0);
    }

    public static ScriptResult notMatched() {
        return NOT_MATCHED;
    }

    public static ScriptResult breakChain() {
        return BREAK;
    }

    public static ScriptResult delay(long ticks) {
        return new ScriptResult(Status.DELAY, "", ticks);
    }

    public Status getStatus() {
        return status;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isFailed() {
        return status == Status.FAILED;
    }

    public boolean isNotMatched() {
        return status == Status.NOT_MATCHED;
    }

    public boolean isBreak() {
        return status == Status.BREAK;
    }

    public boolean isDelay() {
        return status == Status.DELAY;
    }

    public long getDelayTicks() {
        return delayTicks;
    }

    public String getModifier() {
        return modifier;
    }

    public enum Status {
        /** 条件满足或动作执行完成，继续执行下一行 */
        SUCCESS,
        /** 条件不满足，执行 deny 脚本并终止剩余脚本 */
        FAILED,
        /** 当前类型不处理这一行，跳过并继续 */
        NOT_MATCHED,
        /** 主动停止剩余脚本，视为成功 */
        BREAK,
        /** 延迟执行后续脚本，由 ScriptRunner 负责调度 */
        DELAY
    }

}
