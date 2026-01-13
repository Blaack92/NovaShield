package com.Blaack92.novashield.manager;

import com.Blaack92.novashield.NovaShieldPlugin;
import com.Blaack92.novashield.config.ConfigManager;
import com.Blaack92.novashield.config.RankConfigManager;
import com.Blaack92.novashield.config.RankData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NovaShieldManager {

    private final NovaShieldPlugin plugin;
    private final ConfigManager config;
    private final RankConfigManager rankConfig;

    // Shield an/aus pro Spieler
    private final Map<UUID, Boolean> activeShields = new HashMap<>();

    // Cooldown pro Entity (Spieler + Mobs)
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public NovaShieldManager(NovaShieldPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager();
        this.rankConfig = plugin.getRankConfigManager();
    }

    /* =========================
       SHIELD STATE
       ========================= */

    public boolean hasShieldEnabled(Player player) {
        return activeShields.getOrDefault(player.getUniqueId(), false)
                && player.hasPermission("novashield.use");
    }

    public void enableShield(Player player) {
        activeShields.put(player.getUniqueId(), true);
    }

    public void toggleShield(Player player) {
        activeShields.put(player.getUniqueId(), !hasShieldEnabled(player));
    }

    public void disableShield(Player player) {
        activeShields.put(player.getUniqueId(), false);
    }

    /* =========================
       RANGE / KNOCKBACK RESOLVE
       ========================= */

    public int resolveRange(Player player) {

        RankData rank = rankConfig.getActiveRank(player);
        if (rank != null) return rank.range();

        int permRange = resolveHighestPermissionInt(player, "novashield.range.");
        if (permRange > 0) return permRange;

        return config.getDefaultRange();
    }

    public int resolveMobRange(Player player) {
        int mobRange = config.getMobKnockbackRange();
        return mobRange > 0 ? mobRange : resolveRange(player);
    }

    public double resolveKnockback(Player player) {

        RankData rank = rankConfig.getActiveRank(player);
        if (rank != null) return rank.knockback();

        double permStrength =
                resolveHighestPermissionDouble(player, "novashield.knockback.strength.");
        if (permStrength > 0) return permStrength;

        return config.getDefaultKnockback();
    }

    /* =========================
       COOLDOWN
       ========================= */

    public boolean isOnCooldown(Entity entity) {
        return System.currentTimeMillis()
                < cooldowns.getOrDefault(entity.getUniqueId(), 0L);
    }

    public void applyCooldown(Entity entity) {
        cooldowns.put(
                entity.getUniqueId(),
                System.currentTimeMillis() + config.getCooldownMs()
        );
    }

    public boolean isOnCooldown(Player player) {
        return isOnCooldown((Entity) player);
    }

    public void applyCooldown(Player player) {
        applyCooldown((Entity) player);
    }

    /* =========================
       LIFT + KNOCKBACK (CONFIG)
       ========================= */

    public void applyKnockback(Player shieldOwner, Entity target) {

        double strength = resolveKnockback(shieldOwner);

        double liftHeight = config.getMobLiftHeight();
        int delayTicks = config.getMobLiftDelayTicks();
        double finalY = config.getMobFinalPushY();

        Location from = shieldOwner.getLocation();
        Location to = target.getLocation();

        Vector horizontal = to.toVector()
                .subtract(from.toVector())
                .normalize()
                .multiply(strength);

        // Phase 1: Lift
        target.setVelocity(new Vector(0, liftHeight, 0));

        // Phase 2: Seitlicher Knockback
        Bukkit.getScheduler().runTaskLater(plugin, () -> {

            if (!target.isValid()) return;

            Vector finalVelocity = horizontal.clone();
            finalVelocity.setY(finalY);
            target.setVelocity(finalVelocity);

        }, delayTicks);
    }

    /* =========================
       INTERNAL HELPERS
       ========================= */

    private int resolveHighestPermissionInt(Player player, String prefix) {
        int highest = -1;

        for (String perm : player.getEffectivePermissions().stream()
                .map(p -> p.getPermission())
                .toList()) {

            if (!perm.startsWith(prefix)) continue;

            try {
                int value = Integer.parseInt(perm.substring(prefix.length()));
                if (value > highest) highest = value;
            } catch (NumberFormatException ignored) {}
        }
        return highest;
    }

    private double resolveHighestPermissionDouble(Player player, String prefix) {
        double highest = -1;

        for (String perm : player.getEffectivePermissions().stream()
                .map(p -> p.getPermission())
                .toList()) {

            if (!perm.startsWith(prefix)) continue;

            try {
                double value = Double.parseDouble(perm.substring(prefix.length()));
                if (value > highest) highest = value;
            } catch (NumberFormatException ignored) {}
        }
        return highest;
    }
}
