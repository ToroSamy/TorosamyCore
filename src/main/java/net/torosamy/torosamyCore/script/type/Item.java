package net.torosamy.torosamyCore.script.type;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.script.ScriptContent;
import net.torosamy.torosamyCore.script.ScriptResult;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Item implements Script {
    private static final Item INSTANCE = new Item();

    private Item() {}

    public static Item getInstance() {
        return INSTANCE;
    }

    @Override
    public String tagName() {
        return "item";
    }

    @Override
    public boolean isCondition() {
        return true;
    }

    // "[item] [take|judge] material amount"
    @Override
    public ScriptResult handle(@Nullable Player player, ScriptContent scriptContent) {
        if (player == null) {
            return ScriptResult.notMatched();
        }

        ScriptContent optionContent = ScriptContent.spilt(scriptContent.getContent());
        if (optionContent == null) {
            return ScriptResult.fail();
        }

        String mode = optionContent.getTag();
        if (!mode.equals("take") && !mode.equals("judge")) {
            return ScriptResult.fail();
        }

        String[] contentValues = optionContent.getContent().split(" ");
        if (contentValues.length != 2) {
            return ScriptResult.fail();
        }

        int amount = TorosamyCoreAPI.parseInt(contentValues[1]);
        if (amount <= 0) {
            return ScriptResult.fail();
        }

        Material material = Material.getMaterial(contentValues[0].toUpperCase());
        if (material == null || material == Material.AIR) {
            return ScriptResult.fail();
        }

        List<ItemStack> items = hasItem(player, amount, material);
        boolean hasEnough = !items.isEmpty();
        boolean matched = scriptContent.isNegated() ? !hasEnough : hasEnough;

        if (!matched) {
            return ScriptResult.fail(scriptContent.getModifier());
        }

        if (mode.equals("take") && hasEnough) {
            takeItem(items, amount);
        }

        return ScriptResult.success();
    }

    private void takeItem(List<ItemStack> items, int amount) {
        for (ItemStack item : items) {
            if (item.getAmount() <= amount) {
                amount -= item.getAmount();
                item.setAmount(0);
                continue;
            }

            item.setAmount(item.getAmount() - amount);
            break;
        }
    }

    private List<ItemStack> hasItem(Player player, int amount, Material material) {
        int sum = 0;
        List<ItemStack> itemStacks = new ArrayList<>();

        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }

            if (TorosamyCoreAPI.isCustomItem(item) || item.getType() != material) {
                continue;
            }

            itemStacks.add(item);
            sum += item.getAmount();
        }
        if (sum >= amount) {
            return itemStacks;
        }

        return List.of();
    }
}