package net.torosamy.torosamyCore.item.data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import net.kyori.adventure.key.Key;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.config.MainConfig;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ConsumeData implements DataManager{
    private static final ConsumeData instance = new ConsumeData();

    private static final Key DEFAULT_SOUND = NamespacedKey.minecraft("entity.generic.eat");
    private static final float DEFAULT_CONSUME_SECONDS = 1.6F;

    private ConsumeData() {}

    public static ConsumeData getInstance() {
        return instance;
    }
    
    @Override
    public void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        if (!hasConsumeConfig(config, keys)) {
            return;
        }

        Consumable existing = item.getData(DataComponentTypes.CONSUMABLE);

        float seconds = existing != null ? existing.consumeSeconds() : DEFAULT_CONSUME_SECONDS;
        double configuredSeconds = config.getDouble(keys.consumeSeconds, -1);
        if (configuredSeconds >= 0) {
            seconds = (float) configuredSeconds;
        }

        ItemUseAnimation animation = getAnimation(
                config.getString(keys.consumeAnimation),
                existing != null ? existing.animation() : ItemUseAnimation.EAT
        );

        Key sound = getSound(
                config.getString(keys.consumeSound),
                existing != null ? existing.sound() : DEFAULT_SOUND
        );

        boolean particles = config.contains(keys.consumeParticles)
                ? config.getBoolean(keys.consumeParticles)
                : existing != null && existing.hasConsumeParticles();

        Consumable.Builder builder = Consumable.consumable()
                .consumeSeconds(seconds)
                .animation(animation)
                .sound(sound)
                .hasConsumeParticles(particles);

        if (existing != null) {
            builder.effects(existing.consumeEffects());
        }

        item.setData(DataComponentTypes.CONSUMABLE, builder.build());
    }

    private boolean hasConsumeConfig(@NonNull ConfigurationSection config, MainConfig.ItemAttributeKeys keys) {
        return config.contains(keys.consumeFood)
                || config.contains(keys.consumeSaturation)
                || config.contains(keys.consumeIgnoreLimit)
                || config.contains(keys.consumeSeconds)
                || config.contains(keys.consumeAnimation)
                || config.contains(keys.consumeSound)
                || config.contains(keys.consumeParticles);
    }

    private ItemUseAnimation getAnimation(@Nullable String name, ItemUseAnimation fallback) {
        if (name == null) {
            return fallback;
        }

        try {
            return ItemUseAnimation.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private Key getSound(@Nullable String name, Key fallback) {
        if (name == null) {
            return fallback;
        }

        try {
            return NamespacedKey.minecraft(name.toLowerCase().replace("_", "."));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        if (!item.hasData(DataComponentTypes.CONSUMABLE)) {
            return;
        }

        Consumable data = item.getData(DataComponentTypes.CONSUMABLE);

        if (data == null) {
            return;
        }

        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        config.set(keys.consumeSeconds, data.consumeSeconds());
        config.set(keys.consumeAnimation, data.animation().name());
        config.set(keys.consumeSound, data.sound().value());
        config.set(keys.consumeParticles, data.hasConsumeParticles());
    }

    public void setValue(@NonNull ItemStack item, String animation, @NonNull NamespacedKey soundKey, double seconds, boolean particles) {
        Consumable.Builder builder = Consumable.consumable();

        if (seconds != -1) {
            builder.consumeSeconds((float) seconds);
        }

        if (animation != null) {
            ItemUseAnimation itemUseAnimation = ItemUseAnimation.valueOf(animation.toUpperCase());
            builder.animation(itemUseAnimation);
        }


        builder.sound(soundKey);
        builder.hasConsumeParticles(particles);
        item.setData(DataComponentTypes.CONSUMABLE, builder.build());
    }

    public @Nullable Consumable getValue(@NonNull ItemStack item) {
        return item.getData(DataComponentTypes.CONSUMABLE);
    }
}
