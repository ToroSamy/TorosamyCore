package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

public class Permission implements Script {
    private static final Permission INSTANCE = new Permission();

    private Permission() {}

    public static Permission getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "permission";
    }

    @Override
    // "[permission] custom.permission.test"
    // "[permission|denyScriptKey] custom.permission.test"
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        if (player.hasPermission(scriptContent.getContent())) {
            return ScriptResult.success();
        }

        if (!scriptContent.getModifier().isEmpty()) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        return ScriptResult.fail();
    }
}
