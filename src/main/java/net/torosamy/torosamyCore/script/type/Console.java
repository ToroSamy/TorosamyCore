package net.torosamy.torosamyCore.script.type;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Console implements Script {
    private static final Console INSTANCE = new Console();

    private Console() {}

    public static Console getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "console";
    }

    // "[console] say 控制台执行"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        String command = scriptContent.getContent().strip();
        if (command.isEmpty()) {
            return ScriptResult.fail();
        }

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), PlaceholderAPI.setPlaceholders(player, command));

        return ScriptResult.success();
    }
}
