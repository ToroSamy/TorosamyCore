package net.torosamy.torosamyCore.holder;

import io.papermc.paper.datacomponent.item.CustomModelData;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.item.data.CustomModel;
import net.torosamy.torosamyCore.utils.NbtUtil;
import org.bukkit.Color;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class HandItemHolder extends PlaceholderExpansion {
    @Override
    public @NonNull String getIdentifier() {
        return "handitem";
    }

    @Override
    public @NonNull String getAuthor() {
        return "Torosamy";
    }

    @Override
    public @NonNull String getVersion() {
        return TorosamyCore.Companion.getInstance().getDescription().getVersion();
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NonNull String params) {
        if (!(player instanceof Player onlinePlayer)) {
            return null;
        }

        ItemStack item = onlinePlayer.getEquipment().getItemInMainHand();

        if ("amount".equals(params)) {
            return String.valueOf(item.getAmount());
        }

        if ("display".equals(params)) {
            return TorosamyCoreAPI.getDisplayName(item);
        }

        if ("material".equals(params)) {
            return item.getType().name();
        }

        if (params.startsWith("nbt_string")) {
            String[] split = params.split("_");

            if (split.length != 3) {
                return null;
            }

            return NbtUtil.getString(item, split[2]);
        }

        if (params.startsWith("nbt_int")) {
            String[] split = params.split("_");

            if (split.length != 3) {
                return null;
            }

            return String.valueOf(NbtUtil.getInteger(item, split[2]));
        }

        CustomModelData customModelData = CustomModel.getInstance().getValue(item);
        if (customModelData == null) {
            return null;
        }

        if ("custom_model_data_floats".equals(params)) {
            return String.join(",", customModelData.floats().stream().map(String::valueOf).toList());
        }

        if ("custom_model_data_strings".equals(params)) {
            return String.join(",", customModelData.strings());
        }

//        if ("custom_model_data_colors".equals(params)) {
//            return String.join(",", );
//        }

        return null;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NonNull String identifier) {
        return onRequest(player, identifier);
    }

}
