package net.torosamy.torosamyCore.item.meta;

import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class DurabilityData implements MetaManager{
    private static final DurabilityData instance = new DurabilityData();

    private DurabilityData() {}

    public static DurabilityData getInstance() {
        return instance;
    }
    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        if (!(meta instanceof Damageable damageable)) {
            return;
        }

        applyDurability(damageable,
                config.getInt(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.durability, 0),
                config.getInt(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.maxDurability, 0)
        );
    }

    private void applyDurability(@NonNull Damageable damageable, int damage, int maxDamage) {
        if (damage != 0) {
            damageable.setDamage(damage);
        }

        if (maxDamage != 0) {
            damageable.setMaxDamage(maxDamage);
        }
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        ItemMeta meta = item.getItemMeta();
        
        if (!(meta instanceof Damageable damageable)) {
            return;
        }

        if (damageable.hasDamage()) {
            config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.durability, damageable.getDamage());
        }
        
        if (damageable.hasMaxDamage()) {
            config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.maxDurability, damageable.getMaxDamage());
        }
    }

    public void setValue(@NonNull ItemStack item, int damage, int maxDamage) {
        ItemMeta meta = item.getItemMeta();

        if (!(meta instanceof Damageable damageable)) {
            return;
        }

        applyDurability(damageable, damage, maxDamage);
        item.setItemMeta(meta);
    }

    public @Nullable Damageable getValue(@NonNull ItemStack item) {
        if (!(item.getItemMeta() instanceof Damageable damageable)) {
            return null;
        }

        return damageable;
    }
}
