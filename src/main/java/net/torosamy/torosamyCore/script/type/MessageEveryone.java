package net.torosamy.torosamyCore.script.type;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class MessageEveryone implements Script {
    private static final MessageEveryone INSTANCE = new MessageEveryone();

    private MessageEveryone() {}

    public static MessageEveryone getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "message_everyone";
    }

    // "[message_everyone] [other|self] &6给所有人发送一条关于[自己|该玩家]变量的 message"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        Bukkit.getOnlinePlayers().forEach(it->{
            Player holder = optionContent.getTag().equals("other") ? player : it;

            Component component = MessageUtil.component(holder, optionContent.getContent());

            it.sendMessage(component);
        });
        return ScriptResult.success();
    }


}