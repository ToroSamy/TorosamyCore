package net.torosamy.torosamyCore.api;

import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.torosamy.torosamyCore.script.ScriptRunner;
import net.torosamy.torosamyCore.item.*;
import net.torosamy.torosamyCore.item.meta.DisplayName;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.util.*;

public class TorosamyCoreAPI {
    public static final Random RANDOM = new Random();
    
    public static final Sound DEFAULT_SOUND = Sound.ENTITY_CAT_AMBIENT;
    
    public static String saveString(@NonNull ConfigurationSection config) {
        YamlConfiguration result = new YamlConfiguration();

        config.getValues(true).forEach(result::set);
        
        String saveToString = result.saveToString();
        //去掉最后一个字符后的字符串
        return saveToString.substring(0, saveToString.length() - 1);
    }
    public static void playAnimation(Player player) {
        ServerPlayer handle = ((CraftPlayer) player).getHandle();

        ClientboundAnimatePacket packet = new ClientboundAnimatePacket(handle, 1);

        handle.connection.send(packet);
    }

    @NonNull
    public static Sound getSound(@Nullable String name) {
        if (name == null) {
            return DEFAULT_SOUND;
        }

        NamespacedKey key = NamespacedKey.minecraft(name.toLowerCase().replace("_", "."));

        Sound sound = Registry.SOUNDS.get(key);

        if (sound == null) {
            return DEFAULT_SOUND;
        }
        
        return sound;
    }

    public static boolean runScripts(Player player, List<String> scripts) {
        return new ScriptRunner(player, Map.of(), Map.of()).run(scripts);
    }

    public static boolean runScripts(Player player, List<String> scripts, Map<String, List<String>> denyScripts) {
        return new ScriptRunner(player, denyScripts, Map.of()).run(scripts);
    }
    
    public static boolean runScripts(Player player, List<String> scripts, Map<String, List<String>> denyScripts, Map<String, String> holders) {
        return new ScriptRunner(player, denyScripts, holders).run(scripts);
    }
    
    public static int getTotalPage(int totalSize, int pageSize) {
        if (totalSize < 0 || pageSize <= 0) {
            return -1;
        }

        return (totalSize + pageSize - 1) / pageSize;
    }


    public static int getStartIndex(int totalSize, int pageSize, int pageIndex) {
        if (totalSize <= 0 || pageSize <= 0 || pageIndex < 1) {
            return 0;
        }


        int startIndex = (pageIndex - 1) * pageSize;
        
        return Math.min(startIndex, totalSize);
    }


    public static int getEndIndex(int totalSize, int pageSize, int pageIndex) {
        int startIndex = getStartIndex(totalSize, pageSize, pageIndex);

        int theoreticalEndIndex = startIndex + pageSize;

        return Math.min(theoreticalEndIndex, totalSize);
    }
    
    public static int parseInt(String param) {
        if (param == null || param.isEmpty()) {
            return -1;
        }

        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Nullable
    public static Entity getNearbyEntity(Player player, Integer radius, boolean nearest, boolean needPlayer, boolean containOp) {
        List<Entity> entities = player.getNearbyEntities(radius, radius, radius);

        if (entities.isEmpty()) {
            return null;
        }

        Location playerLocation = player.getLocation();

        int index = -1;

        double bestDistanceSquared = -1.0;

        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);

            if (needPlayer && !(entity instanceof Player)) {
                continue;
            }
            
            if (!containOp && entity.isOp()) {
                continue;
            }

            if (entity.getName().equals(player.getName())) {
                continue;
            }

            double currentDistanceSquared = entity.getLocation().distanceSquared(playerLocation);

            if (index == -1) {
                index = i;
                bestDistanceSquared = currentDistanceSquared;
                continue;
            }

            if (nearest && (currentDistanceSquared < bestDistanceSquared)) {
                bestDistanceSquared = currentDistanceSquared;
                index = i;
                continue;
            }

            if (currentDistanceSquared > bestDistanceSquared) {
                bestDistanceSquared = currentDistanceSquared;
                index = i;
            }
        }

        if (index == -1) {
            return null;
        }
        
        return entities.get(index);
    }
    
    public static Map<String, ConfigurationSection> getConfigs(Plugin plugin, List<String> path) {
        Map<String, ConfigurationSection> result = new HashMap<>();

        String folderName = String.join(File.separator, path);

        File directory = new File(plugin.getDataFolder(), folderName);

        if (!directory.exists() && !directory.mkdirs()) {
            return result;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return result;
        }

        for (File file : files) {
            String fileName = file.getName();
            if (file.isDirectory()) {
                List<String> sonPath = new ArrayList<>(path);
                sonPath.add(fileName);
                result.putAll(getConfigs(plugin, sonPath));
                continue;
            }

            if (!fileName.endsWith(".yml")) {
                continue;
            }
            result.put(
                    fileName.replace(".yml", ""),
                    YamlConfiguration.loadConfiguration(file)
            );
        }
        return result;
    }

    
    public static boolean isPlayerStill(Location current, Location start) {
        return current.getX() == start.getX() &&
                current.getY() == start.getY() &&
                current.getZ() == start.getZ();
    }
    
    public static boolean isCustomItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return false;
        }

        if (meta.hasDisplayName()) {
            return true;
        }

        if (meta.hasLore()) {
            return true;
        }
        // 检查是否有自定义模型数据 (CustomModelData)，常用于自定义物品贴图
        if (meta.hasCustomModelData()) {
            if (meta.getCustomModelData() != 0) {
                return true;
            }
        }
        
        return !meta.getItemFlags().isEmpty();
    }

    @NonNull
    public static String getDisplayName(ItemStack itemStack) {
        return DisplayName.getInstance().getValue(itemStack);
    }

    @NonNull
    public static ConfigurationSection getConfig(ItemStack itemStack) {
        return ItemGenerator.getConfig(itemStack);
    }

    @NonNull
    public static ItemStack generateItem(ConfigurationSection config) {
        return generateItem(config, null);
    }

    @NonNull
    public static ItemStack generateItem(ConfigurationSection config, Player player) {
        return ItemGenerator.generateItem(config, player);
    }

    @NonNull
    public static ConfigurationSection getConfig(Location location) {
        YamlConfiguration config = new YamlConfiguration();
        if (location == null) {
            return config;
        }

        config.set("x", location.getX());
        config.set("y", location.getY());
        config.set("z", location.getZ());
        config.set("yaw", location.getYaw());
        config.set("pitch", location.getPitch());

        String worldName = location.isWorldLoaded() ? location.getWorld().getName() : null;
        config.set("world", worldName);

        return config;
    }

    @Nullable
    public static Location getLocation(ConfigurationSection config) {
        if (config == null) {
            return null;
        }

        String worldName = config.getString("world");
        if (worldName == null) {
            return null;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }

        double x = config.getDouble("x", 0.0);
        double y = config.getDouble("y", 0.0);
        double z = config.getDouble("z", 0.0);
        float yaw = (float) config.getDouble("yaw", 0.0);
        float pitch = (float) config.getDouble("pitch", 0.0);

        return new Location(world, x, y, z, yaw, pitch);
    }
}
