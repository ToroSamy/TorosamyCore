package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Fly implements Script {
    private static final Fly INSTANCE = new Fly();

    private Fly() {}

    public static Fly getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "fly";
    }

    @Override
    public boolean isCondition() {
        return true;
    }

    @Override
    // "[fly]"
    // "[fly|denyScriptKey]"
    // "[!fly]"
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        return conditionResult(scriptContent, player.isFlying());
    }
}