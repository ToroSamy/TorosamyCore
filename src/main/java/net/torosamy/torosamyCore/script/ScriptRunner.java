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

        for (String it : scripts) {
            ScriptContent scriptContent = ScriptContent.parse(replaceHolder(it));
            if (scriptContent == null) {
                break;
            }

            Script script = matchType(scriptContent);
            if (script == null) {
                break;
            }

            if (!handleScriptResult(script.handle(player, scriptContent))) {
                break;
            }
        }

        depth++;
        return true;
    }

    private Script matchType(ScriptContent scriptContent) {
        for (Script type : SCRIPT_TYPES) {
            if (type.match(scriptContent)) {
                return type;
            }
        }

        return null;
    }

    private boolean handleScriptResult(ScriptResult scriptResult) {
        if (!scriptResult.breakChain()) {
            return true;
        }

        if (scriptResult.getModifier().isEmpty()) {
            return false;
        }

        List<String> denyScripts = this.denyScripts.get(scriptResult.getModifier());
        if (denyScripts == null) {
            return false;
        }

        run(denyScripts);
        return false;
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
//            BreakChain.getInstance(),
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
