package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class PlaySound implements Script {
    private static final PlaySound INSTANCE = new PlaySound();

    private PlaySound() {}

    public static PlaySound getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "sound";
    }

    // "[sound] block.note_block.pling"
    // "[sound] block.note_block.pling 1.0 1.2"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        String[] values = scriptContent.getContent().strip().split("\\s+");
        if (values.length == 0 || values[0].isEmpty()) {
            return ScriptResult.fail();
        }

        float volume = values.length > 1 ? parseFloat(values[1]) : 1.0f;
        float pitch = values.length > 2 ? parseFloat(values[2]) : 1.0f;

        player.playSound(player.getLocation(), TorosamyCoreAPI.getSound(values[0]), SoundCategory.VOICE, volume, pitch);

        return ScriptResult.success();
    }

    private float parseFloat(String value) {
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException exception) {
            return (float) 1.0;
        }
    }
}
