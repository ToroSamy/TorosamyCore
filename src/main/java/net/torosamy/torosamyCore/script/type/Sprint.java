package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Sprint implements Script {
    private static final Sprint INSTANCE = new Sprint();

    private Sprint() {}

    public static Sprint getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "sprint";
    }

    @Override
    public boolean isCondition() {
        return true;
    }

    @Override
    // "[sprint]"
    // "[sprint|denyScriptKey]"
    // "[!sprint]"
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        return conditionResult(scriptContent, player.isSprinting());
    }
}