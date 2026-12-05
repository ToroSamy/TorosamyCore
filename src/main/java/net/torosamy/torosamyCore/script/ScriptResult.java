package net.torosamy.torosamyCore.script;

public class ScriptResult {
    private final boolean breakChain;

    private final String modifier;

    private ScriptResult(boolean breakChain, String modifier) {
        this.breakChain = breakChain;
        this.modifier = modifier;
    }

    public static ScriptResult success() {
        return new ScriptResult(false, "");
    }

    public static ScriptResult fail() {
        return fail("");
    }

    public static ScriptResult fail(String modifier) {
        return new ScriptResult(true, modifier);
    }

    public boolean breakChain() {
        return breakChain;
    }

    public String getModifier() {
        return modifier;
    }
}