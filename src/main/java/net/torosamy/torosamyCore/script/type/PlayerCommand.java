package net.torosamy.torosamyCore.script.type;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class PlayerCommand implements Script {
    private static final PlayerCommand INSTANCE = new PlayerCommand();

    private PlayerCommand() {}

    public static PlayerCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "player";
    }

    // "[player] me 以玩家身份执行"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        String command = scriptContent.getContent().strip();
        if (command.isEmpty()) {
            return ScriptResult.fail();
        }

        Bukkit.dispatchCommand(player, PlaceholderAPI.setPlaceholders(player, command));

        return ScriptResult.success();
    }
}
