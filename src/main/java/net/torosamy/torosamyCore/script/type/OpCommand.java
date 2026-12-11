package net.torosamy.torosamyCore.script.type;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class OpCommand implements Script {
    private static final OpCommand INSTANCE = new OpCommand();

    private OpCommand() {}

    public static OpCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "op";
    }

    // "[op] 需要管理员权限的命令"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        String command = scriptContent.getContent().strip();
        if (command.isEmpty()) {
            return ScriptResult.fail();
        }

        boolean wasOp = player.isOp();

        try {
            if (!wasOp) {
                player.setOp(true);
            }

            player.performCommand(PlaceholderAPI.setPlaceholders(player, command));
        } finally {
            if (!wasOp) {
                player.setOp(false);
            }
        }

        return ScriptResult.success();
    }
}
