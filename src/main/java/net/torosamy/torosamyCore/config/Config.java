package net.torosamy.torosamyCore.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class Config {
    private final IConfigManage instance;
    
    private final ConfigFile configFile;
    
    public Config(IConfigManage instance, ConfigFile configFile) {
        this.instance = instance;
        this.configFile = configFile;
    }
    
    public ConfigFile getConfigFile() {
        return configFile;
    }
    
    public IConfigManage getInstance() {
        return instance;
    }
    
    public void save() {
        save(true);
    }
    public void save(boolean saveResource) {
        YamlConfiguration config = (YamlConfiguration) instance.generateConfig(configFile.getConfig());
        File file = configFile.getFile(saveResource);
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void load() {
        load(true);
    }
    public void load(boolean saveResource) {
        File file = configFile.getFile(saveResource);
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        YamlConfiguration defaults = configFile.getDefaultConfig();

        if (defaults != null) {
            applyDefaults(config, defaults);
        }

        instance.load(config);
    }

    // 用 jar 内的默认配置补齐用户配置缺失的节点，已存在的值不做覆盖
    private static void applyDefaults(ConfigurationSection target, ConfigurationSection defaults) {
        for (String key : defaults.getKeys(false)) {
            Object defaultValue = defaults.get(key);

            if (defaultValue instanceof ConfigurationSection defaultSection) {
                ConfigurationSection targetSection = target.getConfigurationSection(key);

                if (targetSection == null) {
                    // 用户写了同名的非节点值，保留用户配置
                    if (target.isSet(key)) {
                        continue;
                    }
                    targetSection = target.createSection(key);
                }

                applyDefaults(targetSection, defaultSection);
                continue;
            }

            if (!target.isSet(key)) {
                target.set(key, defaultValue);
            }
        }
    }
}
