package net.torosamy.torosamyCore.item.data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.config.MainConfig;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ConsumeData implements DataManager{
    private static final ConsumeData instance = new ConsumeData();

    private ConsumeData() {}

    public static ConsumeData getInstance() {
        return instance;
    }
    
    @Override
    public void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        String soundKey = config.getString(keys.consumeSound, null);
        
        if (soundKey == null) {
            return;
        }

        setValue(item,
            config.getString(keys.consumeAnimation, null),
            NamespacedKey.minecraft(soundKey.replace("_", ".")),
            config.getDouble(keys.consumeSeconds, -1),
            config.getBoolean(keys.consumeParticles, false)
        );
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
