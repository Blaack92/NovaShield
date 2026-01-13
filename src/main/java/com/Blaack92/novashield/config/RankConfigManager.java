package com.Blaack92.novashield.config;

import com.Blaack92.novashield.NovaShieldPlugin;
import com.Blaack92.novashield.config.RankData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class RankConfigManager {

    private final FileConfiguration config;

    public RankConfigManager(NovaShieldPlugin plugin) {
        // 🔒 Rank-System komplett deaktiviert
        this.config = null;
    }

    /**
     * Rank-System ist deaktiviert → immer null zurückgeben
     */
    public RankData getActiveRank(Player player) {
        return null;
    }
}
