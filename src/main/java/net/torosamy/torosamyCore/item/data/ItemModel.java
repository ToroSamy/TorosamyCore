package net.torosamy.torosamyCore.item.data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.regex.Pattern;

public class ItemModel implements DataManager {
    private static final Pattern MODEL_PATTERN = Pattern.compile("^(?:[a-z0-9_.-]+:)?[a-z0-9/._-]+$");

    private static final ItemModel instance = new ItemModel();

    private ItemModel() {}

    public static ItemModel getInstance() {
        return instance;
    }

    @Override
    public void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.itemModel;

        String model = config.getString(label);

        if (model == null || model.isBlank()) {
            return;
        }

        setValue(item, model);
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String model = getValue(item);

        if (model == null || model.startsWith(NamespacedKey.MINECRAFT_NAMESPACE + ":")) {
            return;
        }

        config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.itemModel, model);
    }

    public void setValue(@NonNull ItemStack item, @NonNull String model) {
        Key key = parse(model);

        if (key == null) {
            return;
        }

        item.setData(DataComponentTypes.ITEM_MODEL, key);
    }

    public @Nullable String getValue(@NonNull ItemStack item) {
        Key key = item.getData(DataComponentTypes.ITEM_MODEL);

        if (key == null) {
            return null;
        }

        return key.asString();
    }

    private @Nullable Key parse(@NonNull String model) {
        String trimmed = model.trim();

        if (!MODEL_PATTERN.matcher(trimmed).matches()) {
            Bukkit.getLogger().warning("TorosamyCore: 非法的 item-model 值 " + model);
            return null;
        }

        return Key.key(trimmed);
    }
}
