package net.torosamy.torosamyCore.script;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScriptOption {
    protected final List<String> scripts = new ArrayList<>();

    protected final Map<String, List<String>> denyScripts = new HashMap<>();

    protected final Map<String, String> holders = new HashMap<>();

    protected final String name;

    public ScriptOption(@NonNull String name) {
        this(new YamlConfiguration(), name);
    }

    public ScriptOption(@NonNull ConfigurationSection config, @NonNull String name) {
        this.name = name;
        this.scripts.addAll(config.getStringList("scripts"));

        initHolders(config);
        initDenyScripts(config);
    }

    public ConfigurationSection getConfig() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("scripts", this.scripts);
        if (!denyScripts.isEmpty()) {
            ConfigurationSection deny = config.createSection("denyScripts");
            denyScripts.forEach(deny::set);
        }
        if (!holders.isEmpty()) {
            ConfigurationSection holderSection = config.createSection("holders");
            holders.forEach(holderSection::set);
        }
        return config;
    }

    public boolean run(@Nullable Player player) {
        return TorosamyCoreAPI.runScripts(player, this.scripts, this.denyScripts, this.holders);
    }

    public boolean run(@Nullable Player player, Map<String, String> holders) {
        holders.putAll(this.holders);
        return TorosamyCoreAPI.runScripts(player, this.scripts, this.denyScripts, holders);
    }

    private void initHolders(ConfigurationSection config) {
        ConfigurationSection section = config.getConfigurationSection("holders");
        if (section == null) {
            return;
        }

        for (String name : section.getKeys(false)) {
            String value = section.getString(name);
            if (value == null) {
                continue;
            }

            this.holders.put(name, value);
        }
    }

    private void initDenyScripts(ConfigurationSection config) {
        ConfigurationSection section = config.getConfigurationSection("denyScripts");
        if (section == null) {
            return;
        }

        for (String denyScriptName : section.getKeys(false)) {
            this.denyScripts.put(denyScriptName, section.getStringList(denyScriptName));
        }
    }

    public String getName() {
        return this.name;
    }
}
