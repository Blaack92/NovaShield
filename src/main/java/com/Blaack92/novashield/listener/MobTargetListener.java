package com.Blaack92.novashield.listener;

import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.util.Vector;

public class MobTargetListener implements Listener {

    private final NovaShieldManager manager;

    public MobTargetListener(NovaShieldManager manager) {
        this.manager = manager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobTarget(EntityTargetLivingEntityEvent event) {

        // Ziel muss Spieler sein
        if (!(event.getTarget() instanceof Player player)) return;

        // Angreifer muss Lebewesen sein (Tier ODER Monster)
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        // Spieler selbst ausschließen
        if (entity instanceof Player) return;

        // Spieler braucht aktives NovaShield+
        if (!manager.hasShieldEnabled(player)) return;
        if (!player.hasPermission("novashield.plus")) return;

        // Distanz prüfen (Range vom Spieler)
        Location playerLoc = player.getLocation();
        Location entityLoc = entity.getLocation();

        double range = manager.resolveRange(player);
        if (!playerLoc.getWorld().equals(entityLoc.getWorld())) return;
        if (entityLoc.distanceSquared(playerLoc) > range * range) return;

        // Cooldown auf ENTITY anwenden (Anti-Spam)
        if (manager.isOnCooldown(entity)) return;

        // Knockback auf Mob/Tier anwenden
        applyKnockback(player, entity);

        manager.applyCooldown(entity);

        // Target kurz entfernen → fühlt sich natürlicher an
        event.setCancelled(true);
    }

    private void applyKnockback(Player source, LivingEntity target) {

        double strength = manager.resolveKnockback(source);

        Vector direction = target.getLocation().toVector()
                .subtract(source.getLocation().toVector())
                .normalize()
                .multiply(strength);

        direction.setY(0.35);
        target.setVelocity(direction);
    }
}
