package net.torosamy.torosamyCore.item.meta;

import me.clip.placeholderapi.PAPIComponents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class DisplayName implements MetaManager {
    private static final String ITALIC_OFF_TAG = "<!italic>";

    private static final DisplayName instance = new DisplayName();

    private DisplayName() {}

    public static DisplayName getInstance() {
        return instance;
    }
    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.display;
        
        String displayString = config.getString(label, null);
        
        if (displayString == null) {
            return;
        }

        meta.displayName(itemStyle(MessageUtil.component(player, displayString)));
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String name = getValue(item);
        
        if ("空气".equals(name)) {
            return;
        }

        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.display;

        config.set(label, name);
    }

    public void setValue(@Nullable Player player, @NonNull ItemStack item, @NonNull Component name) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        meta.displayName(itemStyle(PAPIComponents.setPlaceholders(player, name)));
        item.setItemMeta(meta);
    }

    public void setValue(@Nullable Player player, @NonNull ItemStack item, String name) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        meta.displayName(itemStyle(MessageUtil.component(player, name)));

        item.setItemMeta(meta);
    }

    // 原版会给带自定义名字的物品强制加斜体，外层包一层关掉；名字里自己写的斜体作为子节点仍会生效
    private static Component itemStyle(@NonNull Component component) {
        return Component.empty()
                .decoration(TextDecoration.ITALIC, false)
                .append(component);
    }

    public String getValue(ItemStack item) {
        if (item == null) {
            return "空气";
        }
        String materialName = ConfigUtil.getMaterialChineseName(item.getType());

        if (!item.hasItemMeta()) {
            return materialName;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return materialName;
        }

        Component component = meta.displayName();

        if (component == null) {
            return materialName;
        }

        String miniMessage = MiniMessage.miniMessage().serialize(component);
        while (miniMessage.startsWith(ITALIC_OFF_TAG)) {
            miniMessage = miniMessage.substring(ITALIC_OFF_TAG.length());
        }
        return miniMessage;
    }
}
