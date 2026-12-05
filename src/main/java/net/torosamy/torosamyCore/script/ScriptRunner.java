package net.torosamy.torosamyCore.script;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.script.type.*;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScriptRunner {
    private final Player player;

    private final Map<String, String> holders = new HashMap<>();

    private final Map<String, List<String>> denyScripts = new HashMap<>();

    private int depth = 0;

    public ScriptRunner(Player player, Map<String, List<String>> denyScripts, Map<String, String> holders) {
        this.player = player;
        this.denyScripts.putAll(denyScripts);
        this.holders.putAll(holders);
    }

    public boolean run(List<String> scripts) {
        if (depth >= ConfigUtil.MAIN_CONFIG.scriptMaxDepth) {
            Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.MAIN_CONFIG.scriptMaxDepthMessage));
            return false;
        }

        depth++;

        try {
            return runScripts(scripts);
        } finally {
            depth--;
        }
    }

    private boolean runScripts(List<String> scripts) {
        for (String line : scripts) {
            if (line == null || line.isBlank()) {
                continue;
            }

            ScriptContent content = ScriptContent.parse(replaceHolder(line));

            if (content == null) {
                warnChainBreak(line);
                continue;
            }

            Script type = matchType(content);

            if (type == null) {
                warnChainBreak(line);
                continue;
            }

            ScriptResult result = type.handle(player, content);

            if (result.isNotMatched()) {
                continue;
            }

            if (result.isBreak()) {
                return true;
            }

            if (result.isFailed()) {
                runDenyScripts(result);
                return false;
            }
        }

        return true;
    }

    private void warnChainBreak(String line) {
        String message = ConfigUtil.MAIN_CONFIG.scriptChainBreakMessage;

        if (message == null || message.isEmpty()) {
            return;
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(message + " &7(" + line + ")"));
    }

    private Script matchType(ScriptContent content) {
        for (Script type : SCRIPT_TYPES) {
            if (type.match(content)) {
                return type;
            }
        }

        return null;
    }

    private void runDenyScripts(ScriptResult result) {
        if (result.getModifier().isEmpty()) {
            return;
        }

        List<String> denyScripts = this.denyScripts.get(result.getModifier());

        if (denyScripts == null) {
            return;
        }

        run(denyScripts);
    }


    private String replaceHolder(String scriptLine) {
        if (scriptLine == null) {
            return null;
        }

        for (String key : holders.keySet()) {
            scriptLine = scriptLine.replace(key, holders.get(key));
        }

        return PlaceholderAPI.setPlaceholders(player, scriptLine);
    }

    private static final List<Script> SCRIPT_TYPES = List.of(
            BreakChain.getInstance(),
            Permission.getInstance(),
            Sneak.getInstance(),
            ActionBar.getInstance(),
            ActionBarEveryone.getInstance(),
            ActionBarTargets.getInstance(),
            Message.getInstance(),
            MessageEveryone.getInstance(),
            MessageTargets.getInstance(),
            Title.getInstance(),
            TitleEveryone.getInstance(),
            TitleTargets.getInstance(),
            Console.getInstance(),
            Log.getInstance(),
            PlayerCommand.getInstance(),
            OpCommand.getInstance(),
            PlaySound.getInstance(),
            Close.getInstance(),
            NumberCompare.getInstance(),
            StringCompare.getInstance(),
            CustomItem.getInstance(),
            Item.getInstance()
    );
}
