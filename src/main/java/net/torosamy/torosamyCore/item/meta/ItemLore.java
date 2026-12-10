package net.torosamy.torosamyCore.item.meta;

import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class ItemLore implements MetaManager {
    private static final ItemLore instance = new ItemLore();

    private ItemLore() {

    }

    public static ItemLore getInstance() {
        return instance;
    }
    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        if (meta == null) {
            return;
        }
        
        List<String> lore = new ArrayList<>();
        
        config.getStringList(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.lore).forEach(it-> {
            String line = player == null ?
                    MessageUtil.format(it) :
                    MessageUtil.format(player, it);
            lore.add(line);
        });
        
        meta.setLore(lore);
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        List<String> value = getValue(item);
        
        if (value.isEmpty()) {
            return;
        }
        
        config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.lore, value);
    }
    
    public void setValue(@NonNull ItemStack item, @NonNull List<String> lore) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        List<String> lines = new ArrayList<>();

        lore.forEach(it -> lines.add(MessageUtil.format(it)));

        meta.setLore(lines);
        item.setItemMeta(meta);
    }

    public List<String> getValue(ItemStack item) {
        if (!item.hasItemMeta()) {
            return List.of();
        }

        List<String> lore = item.getItemMeta().getLore();

        if (lore == null) {
            return List.of();
        }

        List<String> result = new ArrayList<>();

        lore.forEach(it-> result.add(it.replace("§", "&")));

        return result;
    }
}
