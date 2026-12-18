package net.torosamy.torosamyCore.script.type;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class TitleEveryone implements Script {
    private static final TitleEveryone INSTANCE = new TitleEveryone();

    private TitleEveryone() {}

    public static TitleEveryone getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "title_everyone";
    }

    // "[title_everyone] [other|self] &6大标题 &e小标题"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        String[] messages = optionContent.getContent().split(" ", 2);
        if (messages.length == 2) {
            for (Player target : Bukkit.getOnlinePlayers()) {
                Player holder = optionContent.getTag().equals("other") ? player : target;

                Component bigLine = MessageUtil.component(holder, messages[0]);
                Component smallLine = MessageUtil.component(holder, messages[1]);

                Title title = MessageUtil.title(bigLine, smallLine);
                target.showTitle(title);
            }

            return  ScriptResult.success();
        }

        return ScriptResult.fail();
    }
}
