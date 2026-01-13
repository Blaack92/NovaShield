package com.Blaack92.novashield.config;

import com.Blaack92.novashield.NovaShieldPlugin;

public class ConfigManager {

    private final NovaShieldPlugin plugin;

    public ConfigManager(NovaShieldPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
    }

    /* =========================
       STANDARD NOVA (SPIELER)
       ========================= */

    public double getDefaultKnockback() {
        return plugin.getConfig().getDouble("NovaKnockback.strength", 1.2);
    }

    public int getDefaultRange() {
        return plugin.getConfig().getInt("NovaRange.range", 3);
    }

    /* =========================
       NOVASHIELD+ (MOBS / TIERE)
       ========================= */

    /**
     * Separater Range nur für Mob/Tier-Knockback (NovaShield+)
     * Fallback → normale NovaRange
     */
    public int getMobKnockbackRange() {
        int value = plugin.getConfig().getInt(
                "NovaShieldplus.mob-knockback-range",
                0
        );
        return value > 0 ? value : getDefaultRange();
    }

    /**
     * Lift-Höhe für Mob/Tier Knockback
     */
    public double getMobLiftHeight() {
        return plugin.getConfig().getDouble(
                "NovaShieldplus.mob-knockback-lift-height",
                0.45
        );
    }

    /**
     * Delay (in Ticks) zwischen Lift & seitlichem Knockback
     */
    public int getMobLiftDelayTicks() {
        return plugin.getConfig().getInt(
                "NovaShieldplus.mob-knockback-delay-ticks",
                2
        );
    }

    /**
     * Rest-Y-Wert beim finalen Wegstoß
     */
    public double getMobFinalPushY() {
        return plugin.getConfig().getDouble(
                "NovaShieldplus.mob-knockback-final-y",
                0.15
        );
    }

    /* =========================
       ALLGEMEIN
       ========================= */

    public int getCooldownMs() {
        return plugin.getConfig().getInt("Settings.cooldown-ms", 200);
    }
}
