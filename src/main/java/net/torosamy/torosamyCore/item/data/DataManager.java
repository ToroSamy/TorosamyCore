package net.torosamy.torosamyCore.item.data;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

public interface DataManager {
    void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config);

    void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config);
}
