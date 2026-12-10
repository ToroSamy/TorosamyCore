package net.torosamy.torosamyCore.item.meta;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;

public interface MetaManager {
    void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config);
    
    void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config);
}
