package net.torosamy.torosamyCore.item.meta;

import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;

public class UnbreakableData implements MetaManager {
    private static final UnbreakableData instance = new UnbreakableData();

    private UnbreakableData() {

    }

    public static UnbreakableData getInstance() {
        return instance;
    }

    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.unbreakable;

        meta.setUnbreakable(config.getBoolean(label, false));
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.unbreakable;

        config.set(label, getValue(item));
    }

    public void setValue(@NonNull ItemStack item, boolean unbreakable) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        meta.setUnbreakable(unbreakable);
        item.setItemMeta(meta);
    }

    public boolean getValue(ItemStack item) {
        if (!item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        return meta.isUnbreakable();
    }
}
