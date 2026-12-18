package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Log implements Script {
    private static final Log INSTANCE = new Log();

    private Log() {}

    public static Log getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "log";
    }

    // "[log] &e只输出到后台"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(player, scriptContent.getContent().strip()));

        return ScriptResult.success();
    }
}
