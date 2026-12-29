package net.torosamy.torosamyCore.item.meta;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.config.MainConfig;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class SkullData implements MetaManager {
    private static final SkullData instance = new SkullData();
    private static final String TEXTURE_HTTP_URL_PREFIX = "http://textures.minecraft.net/texture/";
    private static final String TEXTURE_HTTPS_URL_PREFIX = "https://textures.minecraft.net/texture/";
    private static final String TEXTURES_PROPERTY = "textures";
    private static final String DEFAULT_OWNER = "TorosamyHead";

    private SkullData() {
    }

    public static SkullData getInstance() {
        return instance;
    }

    public boolean hasHeadConfig(@NonNull ConfigurationSection config) {
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;
        return config.isSet(keys.headTexture);
    }

    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        if (!(meta instanceof SkullMeta skullMeta)) {
            return;
        }

        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        String texture = config.getString(keys.headTexture, null);
        if (texture == null || texture.isBlank()) {
            return;
        }

        applyTexture(skullMeta, texture);
    }

    public void setValue(@NonNull ItemStack item, @NonNull Player player) {
        if (!(item.getItemMeta() instanceof SkullMeta meta)) {
            return;
        }

        meta.setOwningPlayer(player);

        item.setItemMeta(meta);
    }

    public void setValue(@NonNull ItemStack item, @NonNull String texture) {
        if (!(item.getItemMeta() instanceof SkullMeta meta)) {
            return;
        }

        applyTexture(meta, texture);

        item.setItemMeta(meta);
    }


    private void applyTexture(SkullMeta skullMeta, String texture) {
        try {
            JsonObject skin = new JsonObject();
            skin.addProperty("url", TEXTURE_HTTPS_URL_PREFIX + texture);
            JsonObject textures = new JsonObject();
            textures.add("SKIN", skin);
            JsonObject root = new JsonObject();
            root.add("textures", textures);

            String propertyValue = Base64.getEncoder().encodeToString(
                    root.toString().getBytes(StandardCharsets.UTF_8)
            );

            UUID uuid = UUID.nameUUIDFromBytes(("torosamycore:head:" + texture).getBytes(StandardCharsets.UTF_8));
            PlayerProfile profile = Bukkit.createProfile(uuid, DEFAULT_OWNER);

            profile.setProperty(new ProfileProperty(TEXTURES_PROPERTY, propertyValue));
            skullMeta.setPlayerProfile(profile);
        } catch (Exception ignored) {
        }
    }

    public @Nullable String getValue(@NonNull ItemStack item) {
        if (!(item.getItemMeta() instanceof SkullMeta skullMeta)) {
            return null;
        }

        PlayerProfile profile = skullMeta.getPlayerProfile();
        if (profile == null) {
            return null;
        }

        return extractTexture(findTexturesProperty(profile));
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String texture = getValue(item);

        if (texture == null) {
            return;
        }

        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;
        config.set(keys.headTexture, texture);
    }

    @Nullable
    private ProfileProperty findTexturesProperty(@NonNull PlayerProfile profile) {
        for (ProfileProperty property : profile.getProperties()) {
            if (TEXTURES_PROPERTY.equals(property.getName())) {
                return property;
            }
        }
        return null;
    }

    @Nullable
    private String extractTexture(@Nullable ProfileProperty property) {
        if (property == null || property.getValue().isBlank()) {
            return null;
        }

        try {
            String json = new String(Base64.getDecoder().decode(property.getValue()), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject textures = root.getAsJsonObject("textures");
            if (textures == null) {
                return null;
            }

            JsonObject skin = textures.getAsJsonObject("SKIN");
            if (skin == null) {
                return null;
            }

            JsonElement urlElement = skin.get("url");
            if (urlElement == null || !urlElement.isJsonPrimitive()) {
                return null;
            }

            return urlElement.getAsString()
                    .replace(TEXTURE_HTTPS_URL_PREFIX, "")
                    .replace(TEXTURE_HTTP_URL_PREFIX, "");
        } catch (Exception ignored) {
            return null;
        }
    }
}
