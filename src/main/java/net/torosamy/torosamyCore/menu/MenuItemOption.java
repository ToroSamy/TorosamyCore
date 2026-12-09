package net.torosamy.torosamyCore.menu;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuItemOption {
    private final List<String> leftScript = new ArrayList<>();

    private final List<String> rightScript = new ArrayList<>();

    private final Map<String, List<String>> denyScript = new HashMap<>();

    private final Map<String, String> holder = new HashMap<>();

    private final int slot;

    public MenuItemOption(ConfigurationSection config) {
        if (config == null) {
            slot = -1;
            return;
        }

        leftScript.addAll(config.getStringList("leftScript"));
        rightScript.addAll(config.getStringList("rightScript"));
        slot = config.getInt("slot", -1);

        ConfigurationSection section = config.getConfigurationSection("denyScript");
        if (section != null) {
            for (String denyScriptName : section.getKeys(false)) {
                denyScript.put(denyScriptName, section.getStringList(denyScriptName));
            }
        }

        ConfigurationSection holderSection = config.getConfigurationSection("holder");
        if (holderSection != null) {
            for (String holderKey : holderSection.getKeys(false)) {
                String value = holderSection.getString(holderKey, null);
                holder.put(holderKey, value);
            }
        }
    }

    public ConfigurationSection getConfig() {
        YamlConfiguration config = new YamlConfiguration();

        config.set("slot", slot);
        config.set("leftScript", leftScript);
        config.set("rightScript", rightScript);
        if (!denyScript.isEmpty()) {
            ConfigurationSection deny = config.createSection("denyScript");
            denyScript.forEach(deny::set);
        }
        if (!holder.isEmpty()) {
            ConfigurationSection holderSection = config.createSection("holder");
            holder.forEach(holderSection::set);
        }

        return config;
    }

    public List<String> getLeftScript() {
        return leftScript;
    }

    public List<String> getRightScript() {
        return rightScript;
    }

    public Map<String, List<String>> getDenyScript() {
        return denyScript;
    }

    public Map<String, String> getHolder() {
        return holder;
    }

    public int getSlot() {
        return slot;
    }
}
