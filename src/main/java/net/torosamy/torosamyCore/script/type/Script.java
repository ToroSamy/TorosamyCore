package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public interface Script {
    String tagName();

    ScriptResult handle(@Nullable Player player, ScriptContent scriptContent);

    default boolean match(ScriptContent content) {
        return tagName().equals(content.getTag());
    }

    default boolean isCondition() {
        return false;
    }

    default ScriptResult conditionResult(ScriptContent content, boolean matched) {
        if (content.isNegated()) {
            matched = !matched;
        }

        return matched ? ScriptResult.success() : ScriptResult.fail(content.getModifier());
    }
}
