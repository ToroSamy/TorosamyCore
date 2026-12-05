package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.entity.Player;

public class ActionBar implements Script {
    private static final ActionBar INSTANCE = new ActionBar();

    private ActionBar() {}

    public static ActionBar getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "action_bar";
    }

    // "[action_bar] &6发送一条 action_bar"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        player.sendActionBar(MessageUtil.component(player, scriptContent.getContent()));

        return ScriptResult.success();
    }
}

