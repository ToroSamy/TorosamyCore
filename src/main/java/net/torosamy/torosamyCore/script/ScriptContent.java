package net.torosamy.torosamyCore.script;

public final class ScriptContent {
    private final String tag;
    private final String modifier;
    private final String content;
    private final boolean negated;

    private ScriptContent(String tag, String modifier, String content, boolean negated) {
        this.tag = tag;
        this.modifier = modifier;
        this.content = content;
        this.negated = negated;
    }

    public static ScriptContent parse(String text) {
        ScriptContent scriptContent = spilt(text);
        if (scriptContent == null) {
            return null;
        }

        String tagPart = scriptContent.tag;
        String content = scriptContent.content;

        int hash = tagPart.indexOf('|');
        String tag = hash >= 0 ? tagPart.substring(0, hash) : tagPart;
        String modifier = hash >= 0 ? tagPart.substring(hash + 1) : "";

        boolean negated = tag.startsWith("!");
        if (negated) {
            tag = tag.substring(1);
        }

        if (tag.isEmpty()) {
            return null;
        }

        return new ScriptContent(tag, modifier, content, negated);
    }

    public static ScriptContent spilt(String text) {
        if (text == null || !text.startsWith("[")) {
            return null;
        }

        int close = text.indexOf(']');
        if (close < 0) {
            return null;
        }

        return new ScriptContent(text.substring(1, close), "", text.substring(close + 1).stripLeading(), false);
    }

    public String getTag() {
        return tag;
    }

    public String getModifier() {
        return modifier;
    }

    public String getContent() {
        return content;
    }

    public boolean isNegated() {
        return negated;
    }
}