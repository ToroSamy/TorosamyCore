package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.entity.Player;

public class Message implements Script {
    private static final Message INSTANCE = new Message();

    private Message() {}

    public static Message getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "message";
    }

    // "[message] &6发送一条 message"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        player.sendMessage(MessageUtil.component(player, scriptContent.getContent()));

        return ScriptResult.success();
    }
}
