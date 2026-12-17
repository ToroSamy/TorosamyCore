package net.torosamy.torosamyCore.item.meta;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.config.MainConfig;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerTextures;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class SkullData implements MetaManager {
    private static final SkullData instance = new SkullData();
    private static final String TEXTURE_URL = "https://textures.minecraft.net/texture/";
    private static final String TEXTURES_PROPERTY = "textures";
    private static final String DEFAULT_OWNER = "TorosamyHead";

    private SkullData() {
    }

    public static SkullData getInstance() {
        return instance;
    }

    public boolean hasHeadConfig(@NonNull ConfigurationSection config) {
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;
        return config.isSet(keys.headTexture) || config.isSet(keys.headOwner) || config.isSet(keys.headValue);
    }

    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        if (!(meta instanceof SkullMeta skullMeta)) {
            return;
        }

        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        String value = resolve(player, config.getString(keys.headValue, null));
        if (value != null && !value.isBlank()) {
            String signature = resolve(player, config.getString(keys.headSignature, ""));
            applyProfileProperty(skullMeta, value, signature);
            return;
        }

        String texture = resolve(player, config.getString(keys.headTexture, null));
        if (texture != null && !texture.isBlank()) {
            applyTexture(skullMeta, texture);
            return;
        }

        String owner = resolve(player, config.getString(keys.headOwner, null));
        if (owner != null && !owner.isBlank()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(owner);
            skullMeta.setOwningPlayer(offlinePlayer);
        }
    }

    @Nullable
    private static String resolve(Player player, @Nullable String value) {
        if (value == null || value.isBlank() || player == null) {
            return value;
        }
        return PlaceholderAPI.setPlaceholders(player, value);
    }

    private static void applyTexture(SkullMeta skullMeta, String texture) {
        String urlString = texture.startsWith("http://") || texture.startsWith("https://")
                ? texture
                : TEXTURE_URL + texture;

        try {
            URL skin = URI.create(urlString).toURL();
            PlayerProfile profile = Bukkit.createProfile(
                    UUID.nameUUIDFromBytes(("torosamycore:head:" + texture).getBytes(StandardCharsets.UTF_8)),
                    DEFAULT_OWNER
            );
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(skin);
            profile.setTextures(textures);
            skullMeta.setOwnerProfile(profile);
        } catch (Exception ignored) {
        }
    }

    private static void applyProfileProperty(SkullMeta skullMeta, String value, String signature) {
        try {
            PlayerProfile profile = Bukkit.createProfile(
                    UUID.nameUUIDFromBytes(("torosamycore:head:" + value).getBytes(StandardCharsets.UTF_8)),
                    DEFAULT_OWNER
            );
            profile.setProperty(new ProfileProperty(TEXTURES_PROPERTY, value, signature == null ? "" : signature));
            skullMeta.setOwnerProfile(profile);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        if (!(item.getItemMeta() instanceof SkullMeta skullMeta)) {
            return;
        }

        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        org.bukkit.profile.PlayerProfile profile = skullMeta.getOwnerProfile();
        if (profile == null) {
            return;
        }

        PlayerTextures textures = profile.getTextures();
        if (textures != null) {
            URL skin = textures.getSkin();
            if (skin != null) {
                String url = skin.toString();
                config.set(keys.headTexture, url.startsWith(TEXTURE_URL) ? url.substring(TEXTURE_URL.length()) : url);
                return;
            }
        }

        OfflinePlayer owner = skullMeta.getOwningPlayer();
        if (owner != null && owner.getName() != null) {
            config.set(keys.headOwner, owner.getName());
        }
    }
}
