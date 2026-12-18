package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Close implements Script {
    private static final Close INSTANCE = new Close();

    private Close() {}

    public static Close getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "close";
    }

    // "[close]"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        player.closeInventory();

        return ScriptResult.success();
    }
}
