package com.Blaack92.novashield.listener;

import com.Blaack92.novashield.NovaShieldPlugin;
import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

import java.util.List;

public class PlayerMoveListener implements Listener {

    private final NovaShieldManager manager;

    public PlayerMoveListener(NovaShieldManager manager) {
        this.manager = manager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {

        // Performance: nur reagieren wenn Block-Koordinate sich ändert
        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player mover = event.getPlayer();

        if (mover.hasPermission("novashield.ignore")) return;
        if (manager.isOnCooldown(mover)) return;

        Location moverLoc = mover.getLocation();

        // 🌍 World-Blacklist laden
        NovaShieldPlugin plugin = NovaShieldPlugin.getPlugin(NovaShieldPlugin.class);
        List<String> worldBlacklist = plugin.getConfig()
                .getStringList("Settings.worldknockback.world-blacklist");

        boolean isBlacklistedWorld = worldBlacklist.contains(mover.getWorld().getName());

        for (Player other : Bukkit.getOnlinePlayers()) {

            if (other.equals(mover)) continue;
            if (!other.getWorld().equals(mover.getWorld())) continue;

            double range = manager.resolveRange(other);
            if (other.getLocation().distanceSquared(moverLoc) > range * range) continue;

            boolean moverHasShield = manager.hasShieldEnabled(mover);
            boolean otherHasShield = manager.hasShieldEnabled(other);

            // ❌ keiner hat Shield
            if (!moverHasShield && !otherHasShield) continue;

            // 🌍 GEBLACKLISTETE WELT
            if (isBlacklistedWorld) {

                // Normal läuft auf Nova → Normal fliegt
                if (!moverHasShield && otherHasShield) {
                    applyKnockback(other, mover);
                    manager.applyCooldown(mover);
                    return;
                }

                // ❌ Nova darf NICHT aktiv knockbacken
                // ❌ Nova ↔ Nova: kein Knockback
                continue;
            }

            // 🌍 NORMALE WELT

            // 🔥 beide haben Shield → beide fliegen
            if (moverHasShield && otherHasShield) {
                applyKnockback(other, mover);
                applyKnockback(mover, other);

                manager.applyCooldown(mover);
                manager.applyCooldown(other);
                return;
            }

            // 🔥 nur einer hat Shield → der ohne fliegt
            if (otherHasShield) {
                applyKnockback(other, mover);
                manager.applyCooldown(mover);
                return;
            }

            if (moverHasShield) {
                applyKnockback(mover, other);
                manager.applyCooldown(other);
                return;
            }
        }
    }

    private void applyKnockback(Player source, Player target) {

        double strength = manager.resolveKnockback(source);

        Vector direction = target.getLocation().toVector()
                .subtract(source.getLocation().toVector())
                .normalize()
                .multiply(strength);

        direction.setY(0.35); // leichter Lift, kein Abheben
        target.setVelocity(direction);
    }
}
