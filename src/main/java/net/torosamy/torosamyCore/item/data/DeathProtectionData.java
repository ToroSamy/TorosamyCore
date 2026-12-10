package net.torosamy.torosamyCore.item.data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.DeathProtection;
import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class DeathProtectionData implements DataManager{
    private static final DeathProtectionData instance = new DeathProtectionData();

    private DeathProtectionData() {}

    public static DeathProtectionData getInstance() {
        return instance;
    }
    
    @Override
    public void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        if (!config.getBoolean(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.playAnimation, item.getType() == Material.TOTEM_OF_UNDYING)) {
            return;
        }

        setValue(item);
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.playAnimation, getValue(item));
    }

    public void setValue(@NonNull ItemStack item) {
        item.setData(DataComponentTypes.DEATH_PROTECTION, DeathProtection.deathProtection());
    }

    public boolean getValue(@NonNull ItemStack item) {
        return item.hasData(DataComponentTypes.DEATH_PROTECTION);
    }
}
