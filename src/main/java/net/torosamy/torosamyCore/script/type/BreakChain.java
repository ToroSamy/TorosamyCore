package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.entity.Player;

public class BreakChain implements Script {
    private static final BreakChain INSTANCE = new BreakChain();

    private BreakChain() {}

    public static BreakChain getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "break";
    }

    // "[break]"
    @Override
    public ScriptResult handle(Player player, ScriptContent scriptContent) {
        return ScriptResult.breakChain();
    }
}