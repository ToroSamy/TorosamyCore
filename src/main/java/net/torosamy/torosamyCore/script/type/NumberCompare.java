package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class NumberCompare implements Script {
    private static final NumberCompare INSTANCE = new NumberCompare();

    private NumberCompare() {}

    public static NumberCompare getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "number_compare";
    }
    // "[number_compare|denyScriptKey] [<|>|==|!=|<=|>=] leftNumber rightNumber"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        String[] values = optionContent.getContent().split(" ");
        if (values.length != 2) {
            return ScriptResult.fail();
        }

        int left = TorosamyCoreAPI.parseInt(values[0]);
        int right = TorosamyCoreAPI.parseInt(values[1]);
        if (left == -1 || right == -1) {
            return ScriptResult.fail();
        }

        if (compare(optionContent.getTag(), left, right)) {
            return ScriptResult.success();
        }

        if (!scriptContent.getModifier().isEmpty()) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        return ScriptResult.fail();
    }

    private boolean compare(String option, int left, int right) {
        return switch (option) {
            case "<" -> left < right;
            case ">" -> left > right;
            case "==" -> left == right;
            case "!=" -> left != right;
            case "<=" -> left <= right;
            case ">=" -> left >= right;
            default -> false;
        };
    }
}