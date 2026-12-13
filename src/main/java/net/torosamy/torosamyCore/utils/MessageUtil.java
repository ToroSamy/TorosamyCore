package net.torosamy.torosamyCore.utils;

import me.clip.placeholderapi.PAPIComponents;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public abstract class MessageUtil {
    private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
            Map.entry('0', "<black>"),
            Map.entry('1', "<dark_blue>"),
            Map.entry('2', "<dark_green>"),
            Map.entry('3', "<dark_aqua>"),
            Map.entry('4', "<dark_red>"),
            Map.entry('5', "<dark_purple>"),
            Map.entry('6', "<gold>"),
            Map.entry('7', "<gray>"),
            Map.entry('8', "<dark_gray>"),
            Map.entry('9', "<blue>"),
            Map.entry('a', "<green>"),
            Map.entry('b', "<aqua>"),
            Map.entry('c', "<red>"),
            Map.entry('d', "<light_purple>"),
            Map.entry('e', "<yellow>"),
            Map.entry('f', "<white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<b>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<u>"),
            Map.entry('o', "<i>"),
            Map.entry('r', "<reset>")
    );

    private static final int HEX_COLOR_LENGTH = 6;

    private static final DateTimeFormatter DEFAULT_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String pareTimestamp(long timestamp) {
        return DEFAULT_TIMESTAMP_FORMATTER.format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()));
    }

    public static @NonNull Component component(@Nullable Player player, @NonNull String message, @Nullable String hover, @Nullable String command) {
        Component component = MessageUtil.component(player, message);
        if (hover != null) {
            component = component.hoverEvent(HoverEvent.showText(MessageUtil.component(hover)));
        }
        if (player != null && command != null) {
            component = component.clickEvent(ClickEvent.runCommand(PlaceholderAPI.setPlaceholders(player, command)));
        }
        return component;
    }

    public static String pareTimestamp(@NonNull String message, long timestamp) {
        Duration duration = Duration.ofMillis(timestamp);

        String days = String.valueOf(duration.toDays());
        String hours = String.valueOf(duration.toHours() % 24);
        String minutes = String.valueOf(duration.toMinutes() % 60);
        String seconds = String.valueOf(duration.getSeconds() % 60);

        return message.replace("%s%", seconds)
                .replace("%d%", days)
                .replace("%h%", hours)
                .replace("%m%", minutes);
    }


    public static Title smallTitle(String text) {
        return title(Component.empty(), MessageUtil.component(text));
    }

    public static Title bigTitle(String text) {
        return title(MessageUtil.component(text), Component.empty());
    }

    public static Title title(Component big, Component small) {
        return Title.title(big, small);
    }

    public static Component deserialize(Player player, String message) {
        return LegacyComponentSerializer.legacySection().deserialize(ampersandToSection(placeholders(player, message)));
    }

    public static Component component(List<Component> components) {
        if (components == null || components.isEmpty()) {
            return Component.empty();
        }

        return Component.join(JoinConfiguration.noSeparators(), components);
    }

    public static Component component(String message) {
        return component(null, message);
    }

    public static Component component(Player player, Component message) {
        return PAPIComponents.setPlaceholders(player, message);
    }

    public static String serialize(String message) {
        return serialize(null, message);
    }

    public static String serialize(Player player, String message) {
        return legacyToMiniMessage(placeholders(player, message));
    }

    public static Component component(Player player, String message) {
        return MiniMessage.miniMessage().deserialize(serialize(player, message));
    }

    public static String placeholders(Player player, String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }
        if (player == null || message.indexOf('%') < 0 || !Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return message;
        }

        try {
            return PlaceholderAPI.setPlaceholders(player, message);
        } catch (NoClassDefFoundError ignored) {
            return message;
        }
    }

    public static @NonNull String permission(@NonNull String permission) {
        return ConfigUtil.MAIN_CONFIG.lackPermission.replace("%permission%", permission);
    }


    public static @NonNull String playerNotFound() {
        return ConfigUtil.MAIN_CONFIG.playerNotFound;
    }

    public static @NonNull String invalidPage() {
        return ConfigUtil.MAIN_CONFIG.invalidPage;
    }

    public static @NonNull String invalidAmount() {
        return ConfigUtil.MAIN_CONFIG.invalidAmount;
    }

    public static @NonNull String invalidTarget() {
        return ConfigUtil.MAIN_CONFIG.invalidTarget;
    }

    public static @NonNull String invalidName() {
        return ConfigUtil.MAIN_CONFIG.invalidName;
    }

    private static String legacyToMiniMessage(String message) {
        StringBuilder result = new StringBuilder(message.length() + 16);

        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);
            if (!isLegacyPrefix(current) || i + 1 >= message.length()) {
                result.append(current);
                continue;
            }

            char next = message.charAt(i + 1);
            if (next == '#') {
                String hex = readHexDigits(message, i + 2);
                if (hex != null) {
                    result.append("<#").append(hex).append('>');
                    i += 7;
                    continue;
                }
                result.append(current);
                continue;
            }

            if (Character.toLowerCase(next) == 'x') {
                String hex = readLegacyHex(message, i + 2);
                if (hex != null) {
                    result.append("<#").append(hex).append('>');
                    i += 13;
                    continue;
                }
                result.append(current);
                continue;
            }

            String tag = LEGACY_TAGS.get(Character.toLowerCase(next));
            if (tag == null) {
                result.append(current);
                continue;
            }

            result.append(tag);
            i++;
        }

        return result.toString();
    }

    private static String ampersandToSection(String message) {
        StringBuilder result = new StringBuilder(message.length() + 8);

        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);
            if (current != '&' || i + 1 >= message.length()) {
                result.append(current);
                continue;
            }

            char next = message.charAt(i + 1);
            if (next == '#') {
                String hex = readHexDigits(message, i + 2);
                if (hex != null) {
                    appendLegacyHex(result, hex);
                    i += 7;
                    continue;
                }
                result.append(current);
                continue;
            }

            if (Character.toLowerCase(next) == 'x') {
                String hex = readLegacyHex(message, i + 2);
                if (hex != null) {
                    appendLegacyHex(result, hex);
                    i += 13;
                    continue;
                }
                result.append(current);
                continue;
            }

            char code = Character.toLowerCase(next);
            if (LEGACY_TAGS.containsKey(code)) {
                result.append('§').append(code);
                i++;
                continue;
            }

            result.append(current);
        }

        return result.toString();
    }

    private static boolean isLegacyPrefix(char character) {
        return character == '&' || character == '§';
    }

    private static String readHexDigits(String message, int start) {
        if (start + HEX_COLOR_LENGTH > message.length()) {
            return null;
        }

        for (int i = start; i < start + HEX_COLOR_LENGTH; i++) {
            if (Character.digit(message.charAt(i), 16) < 0) {
                return null;
            }
        }

        return message.substring(start, start + HEX_COLOR_LENGTH).toLowerCase(Locale.ROOT);
    }

    private static String readLegacyHex(String message, int start) {
        StringBuilder hex = new StringBuilder(HEX_COLOR_LENGTH);

        for (int i = 0; i < HEX_COLOR_LENGTH; i++) {
            int index = start + i * 2;
            if (index + 1 >= message.length() || !isLegacyPrefix(message.charAt(index))) {
                return null;
            }

            char digit = message.charAt(index + 1);
            if (Character.digit(digit, 16) < 0) {
                return null;
            }
            hex.append(Character.toLowerCase(digit));
        }

        return hex.toString();
    }

    private static void appendLegacyHex(StringBuilder target, String hex) {
        target.append('§').append('x');
        for (int i = 0; i < hex.length(); i++) {
            target.append('§').append(hex.charAt(i));
        }
    }
}
