package net.torosamy.torosamyCore.script;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.script.type.*;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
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

    /**
     * 执行脚本。遇到 [delay] 时，剩余脚本会在调度成功后立即返回 true，
     * 延迟部分中的失败与 deny 脚本无法影响本次返回值；
     * 玩家在调度时或执行前离线会跳过剩余脚本。
     */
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
        for (int i = 0; i < scripts.size(); i++) {
            String line = scripts.get(i);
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

            if (result.isDelay()) {
                scheduleDelayed(new ArrayList<>(scripts.subList(i + 1, scripts.size())), result.getDelayTicks());
                return true;
            }

            if (result.isFailed()) {
                runDenyScripts(result);
                return false;
            }
        }

        return true;
    }

    private void scheduleDelayed(List<String> scripts, long delayTicks) {
        if (scripts.isEmpty() || !isPlayerOnline()) {
            return;
        }

        Bukkit.getScheduler().runTaskLater(TorosamyCore.Companion.getInstance(), () -> {
            if (!isPlayerOnline()) {
                return;
            }

            run(scripts);
        }, delayTicks);
    }

    private boolean isPlayerOnline() {
        return player == null || player.isOnline();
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
                if (content.isNegated() && !type.isCondition()) {
                    return null;
                }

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
            Delay.getInstance(),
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
            Item.getInstance(),
            Fly.getInstance(),
            Sprint.getInstance()
    );
}
