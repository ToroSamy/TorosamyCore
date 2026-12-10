package net.torosamy.torosamyCore.item.data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.torosamy.torosamyCore.config.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.CustomModelData.Builder;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class CustomModel implements DataManager{
    private static final CustomModel instance = new CustomModel();

    private CustomModel() {}

    public static CustomModel getInstance() {
        return instance;
    }

    @Override
    public void setItem(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        String label = ConfigUtil.MAIN_CONFIG.itemAttributeKeys.customModelData;

        int customModelData = config.getInt(label, -1);

        if (customModelData == -1) {
            return;
        }

        Builder builder = CustomModelData.customModelData().addFloat(customModelData);

        item.setData(DataComponentTypes.CUSTOM_MODEL_DATA, builder.build());
    }

    @Override
    public void setConfig(@NonNull ItemStack item, @NonNull ConfigurationSection config) {
        CustomModelData customModelData = item.getData(DataComponentTypes.CUSTOM_MODEL_DATA);
        if (customModelData == null) {
            return;
        }

        List<Float> floats = customModelData.floats();
        if (floats.isEmpty()) {
            return;
        }

        config.set(ConfigUtil.MAIN_CONFIG.itemAttributeKeys.customModelData, floats.getFirst().intValue());
    }

    public void setValue(@NonNull ItemStack item, int data) {
        Builder builder = CustomModelData.customModelData().addFloat(data);

        item.setData(DataComponentTypes.CUSTOM_MODEL_DATA, builder.build());
    }

    public int getValue(@NonNull ItemStack item) {
        CustomModelData customModelData = item.getData(DataComponentTypes.CUSTOM_MODEL_DATA);
        if (customModelData == null) {
            return -1;
        }

        List<Float> floats = customModelData.floats();
        if (floats.isEmpty()) {
            return -1;
        }

        return floats.getFirst().intValue();
    }
}
