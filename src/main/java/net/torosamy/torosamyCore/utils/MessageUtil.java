package net.torosamy.torosamyCore.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public abstract class MessageUtil {
    private static final JoinConfiguration JOIN_CONFIGURATION = JoinConfiguration.noSeparators();
    
    private static final LegacyComponentSerializer LEGACY_COMPONENT_SERIALIZER = LegacyComponentSerializer.legacySection();

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private static final GsonComponentSerializer GSON_COMPONENT_SERIALIZER = GsonComponentSerializer.gson();

    public static Title smallTitle(String text) {
        return title(MessageUtil.component("§r"), MessageUtil.component(text));
    }

    public static Title bigTitle(String text) {
        return title(MessageUtil.component(text), MessageUtil.component("§r"));
    }

    public static Title title(Component big, Component small) {
        return Title.title(big, small);
    }

    public static Component deserialize(Player player, String message) {
        if (player != null) {
            message = PlaceholderAPI.setPlaceholders(player, message);
        }
        
        return LEGACY_COMPONENT_SERIALIZER.deserialize(message.replace("&", "§"));
    }
    
    public static Component component(List<Component> components) {
        return  Component.join(JOIN_CONFIGURATION, components);
    }
    
    public static Component component(String message) {
        return component(null, message);
    }
    
    public static String serialize(String message) {
        return serialize(null, message);
    }
    
    public static String serialize(Player player, String message) {
        if (player != null) {
            message = PlaceholderAPI.setPlaceholders(player, message);
        }
        
        message = message.replace("&", "§");
        
        return message
                .replace("§0", "<black>")
                .replace("§1", "<dark_blue>")
                .replace("§2", "<dark_green>")
                .replace("§3", "<dark_aqua>")
                .replace("§4", "<dark_red>")
                .replace("§5", "<dark_purple>")
                .replace("§6", "<gold>")
                .replace("§7", "<gray>")
                .replace("§8", "<dark_gray>")
                .replace("§9", "<blue>")
                .replace("§a", "<green>")
                .replace("§b", "<aqua>")
                .replace("§c", "<red>")
                .replace("§d", "<light_purple>")
                .replace("§e", "<yellow>")
                .replace("§f", "<white>")
                .replace("§k", "<obfuscated>")
                .replace("§l", "<b>")
                .replace("§m", "<strikethrough>")
                .replace("§n", "<u>")
                .replace("§o", "<i>")
                .replace("§r", "<reset>");
    }
    
    public static Component component(Player player, String message) {
        return MiniMessage.miniMessage().deserialize(serialize(player, message));
    }

    public static String format(String text) {
        return LEGACY_COMPONENT_SERIALIZER.serialize(MessageUtil.component(text));
    }

    public static String format(Player player, String text) {
        return LEGACY_COMPONENT_SERIALIZER.serialize(MessageUtil.component(player, text));
    }

    public static String fieldToKey(String camelCase) {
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

    public static String formatTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);

        LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ConfigUtil.MAIN_CONFIG.timestampFormat);
        return dateTime.format(formatter);
    }
    
    
    public static String keyToField(String kebabCase) {
        if (kebabCase == null || kebabCase.isEmpty()) {
            return kebabCase;
        }
        StringBuilder camelCase = new StringBuilder();
        boolean nextUpperCase = false;
        char[] chars = kebabCase.toCharArray();
        for (char c : chars) {
            if (c == '-') {
                nextUpperCase = true;
            } else {
                if (nextUpperCase) {
                    camelCase.append(Character.toUpperCase(c));
                    nextUpperCase = false;
                } else {
                    camelCase.append(c);
                }
            }
        }
        return camelCase.toString();
    }
}
