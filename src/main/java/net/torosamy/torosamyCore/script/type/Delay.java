package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class Delay implements Script {
    private static final Delay INSTANCE = new Delay();

    private static final long MAX_DELAY_TICKS = Integer.MAX_VALUE;

    private Delay() {}

    public static Delay getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "delay";
    }

    // "[delay] 20"（tick）
    // "[delay] 1s"（秒）
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        String[] values = scriptContent.getContent().strip().split("\\s+");
        if (values.length != 1 || values[0].isEmpty()) {
            return ScriptResult.fail();
        }

        long ticks = parseTicks(values[0]);
        if (ticks <= 0) {
            return ScriptResult.fail();
        }

        return ScriptResult.delay(ticks);
    }

    private long parseTicks(String value) {
        try {
            if (value.endsWith("s")) {
                double seconds = Double.parseDouble(value.substring(0, value.length() - 1));
                if (!Double.isFinite(seconds) || seconds <= 0) {
                    return -1;
                }

                double ticks = seconds * 20;
                if (ticks > MAX_DELAY_TICKS) {
                    return -1;
                }

                return Math.round(ticks);
            }

            long ticks = value.endsWith("t")
                    ? Long.parseLong(value.substring(0, value.length() - 1))
                    : Long.parseLong(value);
            return ticks <= MAX_DELAY_TICKS ? ticks : -1;
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
