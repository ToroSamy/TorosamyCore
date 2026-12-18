package net.torosamy.torosamyCore.script.type;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class TitleTargets implements Script {
    private static final TitleTargets INSTANCE = new TitleTargets();

    private TitleTargets() {}

    public static TitleTargets getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "title_targets";
    }

    // "[title_targets] [other|self] [player_1|player_2] &6大标题 &e小标题"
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


        String[] messages = playerContent.getContent().split(" ", 2);
        if (messages.length == 2) {
            for (String playerName : playerContent.getTag().split("\\|")) {
                Player target = Bukkit.getPlayer(playerName);
                if (target == null || !target.isOnline()) {
                    continue;
                }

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
