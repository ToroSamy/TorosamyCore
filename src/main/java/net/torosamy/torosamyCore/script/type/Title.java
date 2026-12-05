package net.torosamy.torosamyCore.script.type;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.entity.Player;

public class Title implements Script {
    private static final Title INSTANCE = new Title();

    private Title() {}

    public static Title getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "title";
    }

    // "[title] &6大标题 &e小标题"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        String[] messages = scriptContent.getContent().split(" ", 2);
        if (messages.length == 2) {
            Component bigLine = MessageUtil.component(player, messages[0]);

            Component smallLine = MessageUtil.component(player, messages[1]);

            player.showTitle(MessageUtil.title(bigLine, smallLine));
            return ScriptResult.success();
        }



        return ScriptResult.fail();
    }
}

