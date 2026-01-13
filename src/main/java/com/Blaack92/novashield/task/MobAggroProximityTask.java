package com.Blaack92.novashield.task;

import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class MobAggroProximityTask extends BukkitRunnable {

    private final Plugin plugin;
    private final NovaShieldManager manager;

    public MobAggroProximityTask(Plugin plugin, NovaShieldManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public void run() {

        for (Player player : Bukkit.getOnlinePlayers()) {

            // 🔒 Nur NovaShield+ Spieler
            if (!manager.hasShieldEnabled(player)) continue;
            if (!player.hasPermission("novashield.plus")) continue;

            Location playerLoc = player.getLocation();

            // ✅ Separater Mob-Range aus Config
            double range = manager.resolveMobRange(player);
            double rangeSq = range * range;

            for (LivingEntity entity : playerLoc.getWorld().getLivingEntities()) {

                // ❌ Spieler ignorieren
                if (entity instanceof Player) continue;

                // ❌ Kein Mob → kein Target
                if (!(entity instanceof Mob mob)) continue;

                // ❌ Mob hat kein Target
                if (mob.getTarget() == null) continue;

                // ❌ Target ist NICHT dieser Spieler
                if (!mob.getTarget().getUniqueId().equals(player.getUniqueId())) continue;

                // ❌ Distanz zu groß
                if (entity.getLocation().distanceSquared(playerLoc) > rangeSq) continue;

                // ❌ Cooldown pro Mob
                if (manager.isOnCooldown(entity)) continue;

                // 🔥 Lift + Knockback (zentral geregelt!)
                manager.applyKnockback(player, entity);
                manager.applyCooldown(entity);
            }
        }
    }

    /**
     * Startet den Task
     */
    public void start() {
        // alle 5 Ticks (~250 ms)
        this.runTaskTimer(plugin, 0L, 5L);
    }
}
