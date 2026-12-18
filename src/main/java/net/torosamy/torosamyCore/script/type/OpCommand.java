package net.torosamy.torosamyCore.script.type;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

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
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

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
