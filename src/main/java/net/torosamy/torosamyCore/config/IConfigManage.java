package net.torosamy.torosamyCore.config;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.menu.MenuItemOption;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public interface IConfigManage {
    default YamlConfiguration generateConfig() {
        return (YamlConfiguration) generateConfig(null);
    }
    
    default ConfigurationSection generateConfig(ConfigurationSection config) {
        if (config == null) {
            config = new YamlConfiguration();
        }
        
        for (Field declaredField : this.getClass().getDeclaredFields()) {
            if (declaredField.isAnnotationPresent(SkipLoad.class)) {
                continue;
            }
            // static 跳过
            if (Modifier.isStatic(declaredField.getModifiers())) {
                continue;
            }
            // final 跳过
            if (Modifier.isFinal(declaredField.getModifiers())) {
                continue;
            }

            declaredField.setAccessible(true);

            String configKey = MessageUtil.fieldToKey(declaredField.getName());

            try {
                // 若字段类型实现了 IConfigManage 则视为嵌套子配置 递归生成
                if (IConfigManage.class.isAssignableFrom(declaredField.getType())) {
                    IConfigManage sonConfig = (IConfigManage) declaredField.get(this);

                    config.set(configKey, sonConfig.generateConfig(config.getConfigurationSection(configKey)));
                    continue;
                }

                Object o = declaredField.get(this);
                if (o == null) {
                    continue;
                }

                if (o instanceof ItemStack itemStack) {
                    ConfigurationSection itemConfig = TorosamyCoreAPI.getConfig(itemStack);
                    config.set(configKey, itemConfig);
                    continue;
                }

                if (o instanceof Location location) {
                    ConfigurationSection locationConfig = TorosamyCoreAPI.getConfig(location);
                    config.set(configKey, locationConfig);
                    continue;
                }

                if (o instanceof MenuItemOption menuItemOption) {
                    ConfigurationSection optionConfig = menuItemOption.getConfig();
                    config.set(configKey, optionConfig);
                    continue;
                }

                if (o instanceof MemorySection section) {
                    List<List<Object>> list = (List<List<Object>>) declaredField.get(this);

                    List<String> keys = section.getKeys(false).stream().toList();
                    for (int i = 0; i < keys.size(); i++) {
                        section.set(keys.get(i), list.get(i));
                    }
                    continue;
                }

                config.set(configKey, o);

            } catch (IllegalAccessException exception) {
                exception.printStackTrace();
            }
        }

        return config;
        
    }

    default void load(ConfigurationSection config) {
        // 没有对应节点就什么都不做，保留字段默认值
        if (config == null) {
            return;
        }

        // 同样遍历本类声明的字段
        for (Field declaredField : this.getClass().getDeclaredFields()) {
            // @SkipLoad 标记的字段不加载
            if (declaredField.isAnnotationPresent(SkipLoad.class)) {
                continue;
            }
            // static 字段跳过
            if (Modifier.isStatic(declaredField.getModifiers())) {
                continue;
            }
            // final 字段无法赋值，跳过
            if (Modifier.isFinal(declaredField.getModifiers())) {
                continue;
            }

            // 允许访问 private 字段
            declaredField.setAccessible(true);
            String configKey = MessageUtil.fieldToKey(declaredField.getName());

            try {
                if (IConfigManage.class.isAssignableFrom(declaredField.getType())) {
                    IConfigManage sonConfig = (IConfigManage) declaredField.get(this);
                    ConfigurationSection sonSection = config.getConfigurationSection(configKey);
                    // 子对象和子节点都存在才递归，否则保留原值
                    if (sonConfig != null && sonSection != null) {
                        sonConfig.load(sonSection);
                    }
                    continue;
                }

                if (ItemStack.class.isAssignableFrom(declaredField.getType())) {
                    ConfigurationSection itemSection = config.getConfigurationSection(configKey);
                    if (itemSection != null) {
                        ItemStack item = TorosamyCoreAPI.generateItem(itemSection);
                        declaredField.set(this, item);
                    }
                    continue;
                }

                if (Location.class.isAssignableFrom(declaredField.getType())) {
                    ConfigurationSection section = config.getConfigurationSection(configKey);
                    Location location = TorosamyCoreAPI.getLocation(section);
                    if (location == null) {
                        continue;
                    }
                    declaredField.set(this, location);
                    continue;
                }

                if (MenuItemOption.class.isAssignableFrom(declaredField.getType())) {
                    ConfigurationSection menuItemOptionSection = config.getConfigurationSection(configKey);
                    if (menuItemOptionSection != null) {
                        MenuItemOption option = new MenuItemOption(menuItemOptionSection);
                        declaredField.set(this, option);
                    }
                    continue;
                }

                // 取配置里的值
                Object o = config.get(configKey);

                // key 不存在时直接跳过，保留字段默认值
                if (o == null && !config.contains(configKey)) {
                    continue;
                }

                if (o instanceof MemorySection section) {
                    List<Object> list = new ArrayList<>();
                    for (String key : section.getKeys(false)) {
                        list.add(section.get(key));
                    }
                    declaredField.set(this, list);
                    continue;
                }

                // 普通字段：把读到的值赋回字段
                declaredField.set(this, o);

            } catch (IllegalAccessException exception) {
                exception.printStackTrace();
            }
        }
    }
}