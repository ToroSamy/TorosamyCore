package net.torosamy.torosamyCore.script.type;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class MessageTargets implements Script {
    private static final MessageTargets INSTANCE = new MessageTargets();

    private MessageTargets() {}

    public static MessageTargets getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "message_targets";
    }

    // "[message_targets] [other|self] [player_1|player_2] &6给指定几个人发送一条关于该玩家变量的 message"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        ScriptContent playerContent = ScriptContent.spilt(optionContent.getContent());
        if (playerContent == null) {
            return ScriptResult.fail();
        }

        for (String playerName : playerContent.getTag().split("\\|")) {
            Player target = Bukkit.getPlayer(playerName);
            if (target == null || !target.isOnline()) {
                continue;
            }

            Player holder = optionContent.getTag().equals("other") ? player : target;
            Component component = MessageUtil.component(holder, playerContent.getContent());
            target.sendMessage(component);
        }

        return ScriptResult.success();
    }
}
