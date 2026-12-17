package net.torosamy.torosamyCore.menu;

import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.*;

public abstract class MenuHolder implements InventoryHolder {
    private static final Map<String, MenuHolder> MENUS = new HashMap<>();

    protected final Inventory inventory;

    protected final String menuName;

    protected final String title;

    protected final Sound sound;

    protected final Map<Integer, List<String>> rightScripts = new HashMap<>();

    protected final Map<Integer, List<String>> leftScripts = new HashMap<>();

    protected final Map<Integer, Map<String, List<String>>> denyScripts = new HashMap<>();

    protected final Map<Integer, Map<String, String>> holder = new HashMap<>();

    protected abstract void handleClick(@NonNull InventoryClickEvent event, @NonNull Player player);

    protected abstract void handleCloseGUI(@NonNull InventoryCloseEvent event, @NonNull Player player);

    public MenuHolder(String menuName, String title, int size, boolean fill) {
        this(menuName, title, size, fill, List.of());
    }

    public MenuHolder(String menuName, String title, int size, boolean fill, List<Integer> fillSlots) {
        this(menuName, title, size, fill, fillSlots, TorosamyCoreAPI.DEFAULT_SOUND);
    }

    public MenuHolder(String menuName, String title, int size, boolean fill, List<Integer> fillSlots, @NonNull Sound sound) {
        this.menuName = menuName;

        this.title = title;

        this.sound = sound;

        size = formatSize(size);

        this.inventory = Bukkit.createInventory(this, size, MessageUtil.component(title));

        fill(fill, fillSlots);
    }


    public static <T extends MenuHolder> T getMenu(String menuName, Class<T> type) {
        Objects.requireNonNull(type, "type");
        MenuHolder menuHolder = MENUS.get(menuName);

        if (!type.isInstance(menuHolder)) {
            return null;
        }

        return type.cast(menuHolder);
    }

    public static <T extends MenuHolder> void clearMenus(Class<T> type) {
        Objects.requireNonNull(type, "type");
        MENUS.entrySet().removeIf(entry -> type.isInstance(entry.getValue()));
    }

    public static <T extends MenuHolder> List<String> getMenuNames(Class<T> type) {
        List<String> names = new ArrayList<>();
        MENUS.forEach((menuName, menu)-> {
            if (type.isInstance(menu)) {
                names.add(menuName);
            }
        });
        return names;
    }

    public static MenuHolder removeMenu(String menuName) {
        return MENUS.remove(menuName);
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

    protected final void register(boolean force) {
        if (!force && MENUS.containsKey(this.menuName)) {
            throw new IllegalStateException("Duplicate menu name: " + this.menuName);
        }
        MENUS.put(this.menuName, this);
    }
    public boolean addItem(ItemStack item, MenuItemOption option) {
        if (item == null || item.getType() == Material.AIR || option == null) {
            return false;
        }

        int slot = option.getSlot();
        if (slot >= 0 && slot <= this.inventory.getSize() - 1) {
            this.inventory.setItem(slot, item);
        }

        this.leftScripts.put(slot, option.getLeftScript());
        this.rightScripts.put(slot, option.getRightScript());
        this.denyScripts.put(slot, option.getDenyScript());
        this.holder.put(slot, option.getHolder());

        return true;
    }

    public boolean addItem(ItemStack item, ConfigurationSection config) {
        return addItem(item, new MenuItemOption(config));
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

    public String getTitle() {
        return title;
    }

    private void fill(boolean fill, List<Integer> slots) {
        if (!fill) {
            return;
        }

        if (slots.isEmpty()) {
            for (int i = 0; i < inventory.getSize(); i++) {
                inventory.setItem(i, ConfigUtil.MAIN_CONFIG.menuDefaultItem);
            }
            return;
        }

        for (Integer slot : slots) {
            inventory.setItem(slot, ConfigUtil.MAIN_CONFIG.menuDefaultItem);
        }
    }

    @Override
    public @NonNull Inventory getInventory() {
        return this.inventory;
    }
}
