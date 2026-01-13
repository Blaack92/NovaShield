package com.Blaack92.novashield.task;

import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class NovaShieldParticleTask extends BukkitRunnable {

    private final Plugin plugin;
    private final NovaShieldManager shieldManager;

    // Farben
    private static final Particle.DustOptions GREEN =
            new Particle.DustOptions(Color.LIME, 1.2F);

    private static final Particle.DustOptions PURPLE =
            new Particle.DustOptions(Color.fromRGB(170, 60, 255), 1.2F);

    // Ring-Qualität
    private static final int RING_POINTS = 20;
    private static final double RING_Y_OFFSET = 0.05;

    public NovaShieldParticleTask(Plugin plugin, NovaShieldManager shieldManager) {
        this.plugin = plugin;
        this.shieldManager = shieldManager;
    }

    @Override
    public void run() {

        for (Player player : Bukkit.getOnlinePlayers()) {

            // Shield muss aktiv sein
            if (!shieldManager.hasShieldEnabled(player)) {
                continue;
            }

            boolean isPlus = player.hasPermission("novashield.plus");
            Particle.DustOptions color = isPlus ? PURPLE : GREEN;

            /* =========================
               1️⃣ Dust unter den Füßen (BLEIBT)
               ========================= */

            Location feet = player.getLocation().clone().subtract(0, 0.05, 0);

            player.getWorld().spawnParticle(
                    Particle.DUST,
                    feet,
                    2,
                    0.15, 0.0, 0.15,
                    0,
                    color,
                    true
            );

            /* =========================
               2️⃣ NovaShield-RING (NEU)
               ========================= */

            double radius = shieldManager.resolveRange(player);
            Location center = player.getLocation().clone().add(0, RING_Y_OFFSET, 0);

            for (int i = 0; i < RING_POINTS; i++) {

                double angle = (2 * Math.PI / RING_POINTS) * i;

                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                Location ringLoc = center.clone().add(x, 0, z);

                player.getWorld().spawnParticle(
                        Particle.DUST,
                        ringLoc,
                        1,
                        0, 0, 0,
                        0,
                        color,
                        true
                );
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
