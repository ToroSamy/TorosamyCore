package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

public class StringCompare implements Script {
    private static final StringCompare INSTANCE = new StringCompare();

    private StringCompare() {}

    public static StringCompare getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "string_compare";
    }
    // "[string_compare|denyScriptKey] [equals|contains|start_with] left right"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        String[] values = optionContent.getContent().split(" ");
        if (values.length != 2) {
            return ScriptResult.fail();
        }


        if (compare(optionContent.getTag(), values[0], values[1])) {
            return ScriptResult.success();
        }

        if (!scriptContent.getModifier().isEmpty()) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        return ScriptResult.fail();
    }

    private boolean compare(String option, String left, String right) {
        return switch (option) {
            case "equals" -> left.equals(right);
            case "contains" -> left.contains(right);
            case "start_with" -> left.startsWith(right);
            default -> false;
        };
    }
}