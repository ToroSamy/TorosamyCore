package net.torosamy.torosamyCore.menu;

import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class MenuHolder implements InventoryHolder {
    private static final ItemStack fillItem = TorosamyCoreAPI.generateItem(new ConfigFile(TorosamyCore.plugin, "config.yml").getConfig().getConfigurationSection("menu-default-item"));

    protected final Inventory inventory;

    protected final String menuName;

    private final Map<Integer, List<String>> rightScripts = new HashMap<>();

    private final Map<Integer, List<String>> leftScripts = new HashMap<>();

    private final Map<Integer, Map<String, List<String>>> denyScripts = new HashMap<>();

    private final Map<Integer, Map<String, String>> holder = new HashMap<>();

    public MenuHolder(String menuName, String title, int size, boolean fill) {
        this.menuName = menuName;

        size = formatSize(size);

        Inventory inventory = Bukkit.createInventory(this, size, MessageUtil.component(title));

        if (fill) {
            for (int i = 0; i < size; i++) {
                inventory.setItem(i, fillItem);
            }
        }

        this.inventory = inventory;
    }

    protected abstract void handleClick(InventoryClickEvent event, Player player);

    public boolean addItem(ItemStack item, ConfigurationSection config) {
        if (item == null || item.getType() == Material.AIR || config == null) {
            return false;
        }

        MenuItemOption option = new MenuItemOption(config);
        int slot = option.getSlot();
        if (slot < 0 || slot > 53 || slot > this.inventory.getSize() - 1) {
            return false;
        }

        this.inventory.setItem(slot, item);

        this.leftScripts.put(slot, option.getLeftScript());
        this.rightScripts.put(slot, option.getRightScript());
        this.denyScripts.put(slot, option.getDenyScript());
        this.holder.put(slot, option.getHolder());

        return true;
    }

    public boolean runLeftScript(Player player, int slot) {
        return TorosamyCoreAPI.runScripts(player,
                this.leftScripts.getOrDefault(slot, List.of()),
                this.denyScripts.getOrDefault(slot, Map.of()),
                this.holder.getOrDefault(slot, Map.of())
        );
    }

    public boolean runRightScript(Player player, int slot) {
        return TorosamyCoreAPI.runScripts(player,
                this.rightScripts.getOrDefault(slot, List.of()),
                this.denyScripts.getOrDefault(slot, Map.of()),
                this.holder.getOrDefault(slot, Map.of())
        );
    }

    public String getMenuName() {
        return menuName;
    }

    public static int formatSize(int size) {
        if (size < 9) {
            return 9;
        }
        if (size > 54) {
            return 54;
        }
        return (size + 8) / 9 * 9;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.inventory;
    }
}
