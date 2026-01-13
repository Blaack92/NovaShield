package com.Blaack92.novashield.listener;

import com.Blaack92.novashield.manager.MessageManager;
import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class PlayerJoinListener implements Listener {

    private final NovaShieldManager shieldManager;
    private final MessageManager messages;
    private final Plugin plugin;
    private final NamespacedKey SHIELD_KEY;

    public PlayerJoinListener(
            NovaShieldManager shieldManager,
            MessageManager messages,
            Plugin plugin
    ) {
        this.shieldManager = shieldManager;
        this.messages = messages;
        this.plugin = plugin;
        this.SHIELD_KEY = new NamespacedKey(plugin, "novashield_enabled");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        if (!player.hasPermission("novashield.use.premium")) {
            return;
        }

        PersistentDataContainer data = player.getPersistentDataContainer();
        Byte stateObj = data.get(SHIELD_KEY, PersistentDataType.BYTE);

        if (stateObj != null && stateObj == (byte) 0) {
            if (shieldManager.hasShieldEnabled(player)) {
                shieldManager.disableShield(player);
            }
            return;
        }

        if (stateObj == null) {
            data.set(SHIELD_KEY, PersistentDataType.BYTE, (byte) 1);
        }

        if (!shieldManager.hasShieldEnabled(player)) {
            shieldManager.enableShield(player);
        }

        Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> messages.sendPremiumJoin(player),
                20L
        );
    }
}
