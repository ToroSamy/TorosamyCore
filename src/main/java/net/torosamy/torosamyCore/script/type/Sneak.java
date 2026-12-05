package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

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
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        if (player.isSneaking()) {
            return ScriptResult.success();
        }

        if (!scriptContent.getModifier().isEmpty()) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        return ScriptResult.fail();
    }
}