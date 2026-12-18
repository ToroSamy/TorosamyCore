package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Sneak implements Script {
    private static final Sneak INSTANCE = new Sneak();

    private Sneak() {}

    public static Sneak getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "sneak";
    }

    @Override
    // "[sneak]"
    // "[sneak|denyScriptKey]"
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        if (player.isSneaking()) {
            return ScriptResult.success();
        }

        if (!scriptContent.getModifier().isEmpty()) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        return ScriptResult.fail();
    }
}