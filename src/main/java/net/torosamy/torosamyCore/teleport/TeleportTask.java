package net.torosamy.torosamyCore.teleport;

import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigUtil;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;


public class TeleportTask extends BukkitRunnable {
    private static final Map<String, BukkitTask> tasks= new HashMap<>();
    private final Player player;
    private final Location targetLocation;
    private final Location startLocation;
    private final String waitBypassPermission;
    private int countdown;


    public static boolean startTask(int cooldown, @NonNull Player player, @Nullable String waitBypassPermission, Location targetLocation) {
        if (targetLocation == null || !targetLocation.isWorldLoaded()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.MAIN_CONFIG.teleportTaskUnsafe));
            return false;
        }

        BukkitTask removed = tasks.remove(player.getName());

        if (removed != null) {
            removed.cancel();
        }

        BukkitTask task = new TeleportTask(cooldown, player, targetLocation, waitBypassPermission).runTaskTimer(TorosamyCore.Companion.getInstance(), 0L, 20L);
        tasks.put(player.getName(), task);
        return true;
    }

    public static String getUnsafeMessage() {
        return ConfigUtil.MAIN_CONFIG.teleportTaskUnsafe;
    }

    private TeleportTask(int cooldown, Player player, Location targetLocation, String waitBypassPermission) {
        this.player = player;
        this.targetLocation = targetLocation;
        this.startLocation = player.getLocation();
        this.countdown = cooldown;
        this.waitBypassPermission = waitBypassPermission;
    }

    @Override
    public void run() {
        try {
            if (!player.isOnline()) {
                this.cancel();
                tasks.remove(player.getName());
                return;
            }

            if (!targetLocation.isWorldLoaded()) {
                player.sendMessage(MessageUtil.component(ConfigUtil.MAIN_CONFIG.teleportTaskUnsafe));
                this.cancel();
                tasks.remove(player.getName());
                return;
            }

            if (!isPlayerStill(player.getLocation(), startLocation)) {
                player.sendMessage(MessageUtil.component(ConfigUtil.MAIN_CONFIG.teleportTaskMove));
                this.cancel();
                tasks.remove(player.getName());
                return;
            }

            if ((waitBypassPermission != null && player.hasPermission(waitBypassPermission)) || countdown <= 0) {
                player.teleport(targetLocation);
                this.cancel();
                tasks.remove(player.getName());
                return;
            }

            String bigTitle = ConfigUtil.MAIN_CONFIG.teleportTaskBigTitle.replace("%s", String.valueOf(countdown));
            String smallTitle = ConfigUtil.MAIN_CONFIG.teleportTaskSmallTitle.replace("%s", String.valueOf(countdown));
            
            player.showTitle(MessageUtil.title(MessageUtil.component(bigTitle), MessageUtil.component(smallTitle)));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING,1,1);
            countdown--;

        } catch (Exception exception) {
            TorosamyCore.Companion.getInstance().getLogger().log(Level.WARNING, "TeleportTaskError: " + player.getName(), exception);
            this.cancel();
            tasks.remove(player.getName());
            return;
        }
    }

    private boolean isPlayerStill(Location current, Location start) {
        if (current.getWorld() == null || start.getWorld() == null
                || !current.getWorld().equals(start.getWorld())) {
            return false;
        }
        double tolerance = ConfigUtil.MAIN_CONFIG.teleportTaskMoveTolerance;
        return current.distanceSquared(start) <= tolerance * tolerance;
    }
}