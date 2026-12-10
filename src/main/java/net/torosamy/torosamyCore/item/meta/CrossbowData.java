package net.torosamy.torosamyCore.item.meta;

import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class CrossbowData implements MetaManager {
    private static final CrossbowData instance = new CrossbowData();

    private CrossbowData() {

    }

    public static CrossbowData getInstance() {
        return instance;
    }

    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        if (!(meta instanceof CrossbowMeta crossbowMeta)) {
            return;
        }

        if (!config.getBoolean(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.crossbowLoaded, true)) {
            return;
        }

        crossbowMeta.setChargedProjectiles(List.of(new ItemStack(Material.ARROW)));
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.crossbowLoaded, getValue(item));
    }

    public void setValue(@NonNull ItemStack item) {
        ItemMeta meta = item.getItemMeta();

        if (!(meta instanceof CrossbowMeta crossbowMeta)) {
            return;
        }

        crossbowMeta.setChargedProjectiles(List.of(new ItemStack(Material.ARROW)));
        item.setItemMeta(meta);
    }
    
    public boolean getValue(ItemStack item) {
        if (!item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        if (!(meta instanceof CrossbowMeta crossbowMeta)) {
            return false;
        }

        return crossbowMeta.hasChargedProjectiles();
    }
}
