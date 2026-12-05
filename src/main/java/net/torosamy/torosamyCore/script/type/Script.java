package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

public interface Script {
    String tagName();

    ScriptResult handle(Player player, ScriptContent scriptContent);

    default boolean match(ScriptContent content) {
        return tagName().equals(content.getTag());
    }
}
