package com.Blaack92.novashield.command;

import com.Blaack92.novashield.manager.NovaShieldManager;
import com.Blaack92.novashield.manager.MessageManager;
import com.Blaack92.novashield.visual.NovaShieldDome;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class NovaCommand implements CommandExecutor {

    private final NovaShieldManager manager;
    private final MessageManager messages;
    private final NamespacedKey SHIELD_KEY;

    public NovaCommand(
            NovaShieldManager manager,
            MessageManager messages,
            NovaShieldDome dome,
            Plugin plugin
    ) {
        this.manager = manager;
        this.messages = messages;
        this.SHIELD_KEY = new NamespacedKey(plugin, "novashield_enabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            return true;
        }

        if (!player.hasPermission("novashield.use")) {
            messages.sendNoPermission(player);
            return true;
        }

        boolean isPlus = player.hasPermission("novashield.plus");
        boolean isPremium = player.hasPermission("novashield.use.premium");

        // /nova → toggle
        if (args.length == 0) {

            if (manager.hasShieldEnabled(player)) {
                manager.disableShield(player);

                if (isPremium) {
                    player.getPersistentDataContainer().set(
                            SHIELD_KEY,
                            PersistentDataType.BYTE,
                            (byte) 0
                    );
                }

                messages.sendNovaDisabled(player);
            } else {
                manager.enableShield(player);

                if (isPremium) {
                    player.getPersistentDataContainer().set(
                            SHIELD_KEY,
                            PersistentDataType.BYTE,
                            (byte) 1
                    );
                }

                messages.sendNovaEnabled(player, isPlus);
            }
            return true;
        }

        // /nova on
        if (args[0].equalsIgnoreCase("on")) {

            if (manager.hasShieldEnabled(player)) {
                messages.sendAlreadyEnabled(player);
                return true;
            }

            manager.enableShield(player);

            if (isPremium) {
                player.getPersistentDataContainer().set(
                        SHIELD_KEY,
                        PersistentDataType.BYTE,
                        (byte) 1
                );
            }

            messages.sendNovaEnabled(player, isPlus);
            return true;
        }

        // /nova off
        if (args[0].equalsIgnoreCase("off")) {

            if (!manager.hasShieldEnabled(player)) {
                messages.sendAlreadyDisabled(player);
                return true;
            }

            manager.disableShield(player);

            if (isPremium) {
                player.getPersistentDataContainer().set(
                        SHIELD_KEY,
                        PersistentDataType.BYTE,
                        (byte) 0
                );
            }

            messages.sendNovaDisabled(player);
            return true;
        }

        // /nova status
        if (args[0].equalsIgnoreCase("status")) {
            if (manager.hasShieldEnabled(player)) {
                messages.sendNovaEnabled(player, isPlus);
            } else {
                messages.sendNovaDisabled(player);
            }
            return true;
        }

        return true;
    }
}
