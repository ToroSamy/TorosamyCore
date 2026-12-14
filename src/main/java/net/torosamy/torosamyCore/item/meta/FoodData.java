package net.torosamy.torosamyCore.item.meta;

import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.config.MainConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class FoodData implements MetaManager {
    private static final FoodData instance = new FoodData();

    private FoodData() {}

    public static FoodData getInstance() {
        return instance;
    }
    
    @Override
    public void setMeta(@NonNull Player player, @NonNull ItemMeta meta, @NonNull ConfigurationSection config) {
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        if (!hasFoodConfig(config, keys)) {
            return;
        }

        FoodComponent foodComponent = meta.getFood();

        if (config.contains(keys.consumeFood)) {
            int nutrition = config.getInt(keys.consumeFood, 0);
            if (nutrition >= 0) {
                foodComponent.setNutrition(nutrition);
            }
        }

        if (config.contains(keys.consumeSaturation)) {
            double saturation = config.getDouble(keys.consumeSaturation, 0);
            if (saturation >= 0) {
                foodComponent.setSaturation((float) saturation);
            }
        }

        if (config.contains(keys.consumeIgnoreLimit)) {
            foodComponent.setCanAlwaysEat(config.getBoolean(keys.consumeIgnoreLimit, false));
        }

        meta.setFood(foodComponent);
    }

    private boolean hasFoodConfig(@NonNull ConfigurationSection config, MainConfig.ItemAttributeKeys keys) {
        return config.contains(keys.consumeFood)
                || config.contains(keys.consumeSaturation)
                || config.contains(keys.consumeIgnoreLimit);
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        if (!item.hasItemMeta()) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (!meta.hasFood()) {
            return;
        }
        
        MainConfig.ItemAttributeKeys keys = ConfigUtil.MAIN_CONFIG.itemAttributeKeys;

        int nutrition = getNutrition(item);
        if (nutrition != 0) {
            config.set(keys.consumeFood, nutrition);
        }

        float saturation = getSaturation(item);
        if (saturation != 0) {
            config.set(keys.consumeSaturation, saturation);
        }

        if (canAlwaysEat(item)) {
            config.set(keys.consumeIgnoreLimit, true);
        }
    }
    
    public float getSaturation(ItemStack item) {
        if (!item.hasItemMeta()) {
            return 0;
        }

        ItemMeta meta = item.getItemMeta();

        FoodComponent food = meta.getFood();

        return food.getSaturation();
    }

    public int getNutrition(ItemStack item) {
        if (!item.hasItemMeta()) {
            return 0;
        }

        ItemMeta meta = item.getItemMeta();

        FoodComponent food = meta.getFood();

        return food.getNutrition();
    }
    
    private static List<String> canAlwaysEatKeywords = List.of(
            "POTION", "MILK", "HONEY_BOTTLE"
    );

    public boolean canAlwaysEat(ItemStack item) {
        if (!item.hasItemMeta()) {
            for (String keyword : canAlwaysEatKeywords) {
                if (item.getType().name().equals(keyword)) {
                    return true;
                }
            }
            
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        FoodComponent food = meta.getFood();

        return food.canAlwaysEat();
    }

    public void setValue(@NonNull ItemStack item, int nutrition, float saturation, boolean canAlwaysEat) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        FoodComponent foodComponent = meta.getFood();

        foodComponent.setCanAlwaysEat(canAlwaysEat);

        if (nutrition >= 0) {
            foodComponent.setNutrition(nutrition);
        }

        if (saturation >= 0) {
            foodComponent.setSaturation(saturation);
        }

        meta.setFood(foodComponent);
        item.setItemMeta(meta);
    }

    public @Nullable FoodComponent getValue(@NonNull ItemStack item) {
        if (!item.hasItemMeta()) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();

        if (!meta.hasFood()) {
            return null;
        }

        return meta.getFood();
    }
}
