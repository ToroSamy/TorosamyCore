package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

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
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        player.closeInventory();

        return ScriptResult.success();
    }
}
