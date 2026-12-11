package net.torosamy.torosamyCore.script.type;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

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
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        String command = scriptContent.getContent().strip();
        if (command.isEmpty()) {
            return ScriptResult.fail();
        }

        Bukkit.dispatchCommand(player, PlaceholderAPI.setPlaceholders(player, command));

        return ScriptResult.success();
    }
}
