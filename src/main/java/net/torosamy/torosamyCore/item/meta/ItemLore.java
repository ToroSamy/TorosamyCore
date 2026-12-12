package net.torosamy.torosamyCore.item.meta;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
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

    private ItemLore() {}

    public static ItemLore getInstance() {
        return instance;
    }
    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        List<Component> list = config.getStringList(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.lore).stream()
                .map(line -> loreStyle(MessageUtil.component(player, line)))
                .toList();

        meta.lore(list);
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

        List<Component> components = lore.stream()
                .map(line -> loreStyle(MessageUtil.component(line)))
                .toList();

        meta.lore(components);
        item.setItemMeta(meta);
    }

    // 原版给 lore 行的默认样式是"暗紫 + 斜体"，外层包一层只屏蔽继承来的斜体；行内自己写的斜体仍会生效
    private static Component loreStyle(@NonNull Component component) {
        return Component.empty()
                .decoration(TextDecoration.ITALIC, false)
                .append(component);
    }

    public List<String> getValue(ItemStack item) {
        if (!item.hasItemMeta()) {
            return List.of();
        }

        List<Component> loreComponents = item.getItemMeta().lore();

        if (loreComponents == null) {
            return List.of();
        }

        return loreComponents.stream()
                .map(component -> LegacyComponentSerializer.legacyAmpersand().serialize(component))
                .toList();
    }
}
