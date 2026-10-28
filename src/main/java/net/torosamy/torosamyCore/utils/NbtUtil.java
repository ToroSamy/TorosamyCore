package net.torosamy.torosamyCore.utils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.component.CustomData;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public class NbtUtil {

    /**
     * 获取或创建物品的 CustomData CompoundTag
     */
    private static CompoundTag getOrCreateCustomDataCompound(ItemStack itemStack) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        // 使用 CustomData.EMPTY 作为安全默认值，避免 null 判断
        CustomData data = nmsItem.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.copyTag(); // copyTag() 返回可修改的 CompoundTag 副本
    }

    /**
     * 将 CompoundTag 写回物品
     * 注意：这里的 setItemMeta 方式适用于 Spigot 或部分 Paper 环境。
     * 若在 Paper 26.3 上发现不生效，需参考下方说明替换为 NMS 直接写入法。
     */
    private static void setNbtToItem(ItemStack itemStack, CompoundTag compound) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        nmsItem.set(DataComponents.CUSTOM_DATA, CustomData.of(compound));
        itemStack.setItemMeta(CraftItemStack.getItemMeta(nmsItem));
    }

    public static void setString(ItemStack itemStack, final String keyword, final String value) {
        CompoundTag compound = getOrCreateCustomDataCompound(itemStack);
        compound.putString(keyword, value); // 26.3 标准方法：putString
        setNbtToItem(itemStack, compound);
    }

    public static void setInteger(ItemStack itemStack, final String keyword, final Integer value) {
        CompoundTag compound = getOrCreateCustomDataCompound(itemStack);
        compound.putInt(keyword, value); // 26.3 标准方法：putInt
        setNbtToItem(itemStack, compound);
    }

    public static String getString(final ItemStack itemStack, final String keyword) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        CustomData data = nmsItem.get(DataComponents.CUSTOM_DATA);

        if (data == null) {
            return null;
        }
        CompoundTag compound = data.copyTag();

        // 安全读取：先判断标签是否存在且类型正确
        Tag base = compound.get(keyword);
        if (base instanceof StringTag stringTag) {
            return stringTag.value();
        }
        return null;
    }

    public static int getInteger(final ItemStack itemStack, final String keyword) {
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        CustomData data = nmsItem.get(DataComponents.CUSTOM_DATA);

        if (data == null) {
            return 0;
        }
        CompoundTag compound = data.copyTag();

        Tag base = compound.get(keyword);
        if (base instanceof IntTag intTag) {
            return intTag.value(); // 26.3 标准方法：getAsInt() 代替 h()
        }
        return 0;
    }
}