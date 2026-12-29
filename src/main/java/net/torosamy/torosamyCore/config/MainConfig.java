package net.torosamy.torosamyCore.config;

import org.bukkit.inventory.ItemStack;

public class MainConfig implements IConfigManage {
    public String correctCommand;
    public String commandSenderError;
    public String playerType;
    public String adminType;
    public String unknownType;
    public String reloadMessage;
    public String scriptMaxDepthMessage;
    public String scriptChainBreakMessage;
    public Integer scriptMaxDepth = 16;

    public String lackPermission;
    public String playerNotFound;
    public String invalidTarget;
    public String invalidPage;
    public String invalidAmount;
    public String  invalidName;
    public ItemAttributeKeys itemAttributeKeys = new ItemAttributeKeys();
    public class ItemAttributeKeys implements IConfigManage {
        public String display;
        public String material;
        public String lore;
        public String enchantment;
        public String itemFlagList;
        public String unbreakable;
        public String color;
        public String amount;
        public String trim;
        public String customModelData;
        public String itemModel;
        public String hideEnchantmentGlintOverride;
        public String equipNamespace;
        public String equipKey;
        public String equipSlot;
        public String equipFastWear;
        public String glider;
        public String consumeFood;
        public String consumeSaturation;
        public String consumeIgnoreLimit;
        public String consumeSeconds;
        public String consumeAnimation;
        public String consumeSound;
        public String consumeParticles;
        public String playAnimation;
        public String nbtInt;
        public String nbtString;
        public String fireResistant;
        public String hornInstrument;
        public String crossbowLoaded;
        public String tool;
        public String durability;
        public String maxDurability;
        public String headTexture;
        public String headOwner;
        public String headValue;
        public String headSignature;
    }

    public String teleportTaskMove;
    public String teleportTaskBigTitle;
    public String teleportTaskSmallTitle;
    public String teleportTaskUnsafe;
    public Double teleportTaskMoveTolerance;

    public ItemStack menuDefaultItem;
}
