package net.torosamy.torosamyCore.config;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.menu.MenuItemOption;
import net.torosamy.torosamyCore.script.ScriptOption;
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
import java.util.logging.Logger;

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

            String configKey = fieldToKey(declaredField.getName());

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

                if (o instanceof ScriptOption scriptOption) {
                    ConfigurationSection optionConfig = scriptOption.getConfig();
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
            String configKey = fieldToKey(declaredField.getName());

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

                if (ScriptOption.class.isAssignableFrom(declaredField.getType())) {
                    ConfigurationSection scriptOptionSection = config.getConfigurationSection(configKey);
                    if (scriptOptionSection != null) {
                        ScriptOption option = new ScriptOption(scriptOptionSection, configKey);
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
                    declaredField.set(this, coerce(declaredField, list));
                    continue;
                }

                // 普通字段：把读到的值赋回字段，类型不匹配时尽量转换
                declaredField.set(this, coerce(declaredField, o));

            } catch (IllegalAccessException | IllegalArgumentException exception) {
                // 类型无法转换时保留字段默认值，只记录日志，不中断插件启用
                Logger.getLogger("TorosamyCore").warning("[配置] " + configKey + " 的值类型不匹配，已保留默认值: "
                        + declaredField.getName() + " (" + exception.getClass().getSimpleName() + ")");
            }
        }
    }

    // 把配置里读到的值尽量转换成字段声明的类型，转换不了就返回原值交给赋值处抛错
    private static Object coerce(Field field, Object value) {
        Class<?> type = field.getType();

        if (value == null || type.isInstance(value)) {
            return value;
        }

        // List 字段收到单个值时包装成单元素列表
        if (List.class.isAssignableFrom(type)) {
            return List.of(value);
        }

        // String 字段收到列表时按行拼接
        if (type == String.class) {
            if (value instanceof List<?> list) {
                return String.join("\n", list.stream().map(String::valueOf).toList());
            }
            return String.valueOf(value);
        }

        if (value instanceof Number number) {
            if (type == int.class || type == Integer.class) {
                return number.intValue();
            }
            if (type == long.class || type == Long.class) {
                return number.longValue();
            }
            if (type == double.class || type == Double.class) {
                return number.doubleValue();
            }
            if (type == float.class || type == Float.class) {
                return number.floatValue();
            }
            if (type == short.class || type == Short.class) {
                return number.shortValue();
            }
            if (type == byte.class || type == Byte.class) {
                return number.byteValue();
            }
        }

        if (value instanceof String text) {
            String trimmed = text.trim();

            if (type == boolean.class || type == Boolean.class) {
                return Boolean.parseBoolean(trimmed);
            }

            if (type.isEnum()) {
                for (Object constant : type.getEnumConstants()) {
                    if (((Enum<?>) constant).name().equalsIgnoreCase(trimmed)) {
                        return constant;
                    }
                }
            }
        }

        return value;
    }

    private static String fieldToKey(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        StringBuilder kebabCase = new StringBuilder();
        char[] chars = camelCase.toCharArray();
        for (char c : chars) {
            if (Character.isUpperCase(c)) {
                if (!kebabCase.isEmpty()) {
                    kebabCase.append('-');
                }
                kebabCase.append(Character.toLowerCase(c));
            } else {
                kebabCase.append(c);
            }
        }
        return kebabCase.toString();
    }
}