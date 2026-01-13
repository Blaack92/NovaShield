package com.Blaack92.novashield.manager;

import com.Blaack92.novashield.NovaShieldPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.List;

public class MessageManager {

    private final NovaShieldPlugin plugin;

    private FileConfiguration messages;
    private FileConfiguration fallbackMessages;

    public MessageManager(NovaShieldPlugin plugin) {
        this.plugin = plugin;
        loadMessages();
        reload(); // 🔥 DAS ist der Fix reload
    }

    public void loadMessages() {

        // Ordner /messages sicherstellen
        File msgDir = new File(plugin.getDataFolder(), "messages");
        if (!msgDir.exists()) {
            msgDir.mkdirs();
        }

        // Sprache aus config.yml
        String lang = plugin.getConfig().getString("Lang", "de_DE");

        File langFile = new File(msgDir, lang + ".yml");
        File fallbackFile = new File(msgDir, "de_DE.yml");

        // Ressourcen speichern falls fehlen
        if (!langFile.exists()) {
            plugin.saveResource("messages/" + lang + ".yml", false);
        }

        if (!fallbackFile.exists()) {
            plugin.saveResource("messages/de_DE.yml", false);
        }

        this.messages = YamlConfiguration.loadConfiguration(langFile);
        this.fallbackMessages = YamlConfiguration.loadConfiguration(fallbackFile);
    }

    public void reload() {
        loadMessages();
    }

    /* =========================
       PUBLIC SEND METHODS
       ========================= */

    public void sendNovaEnabled(Player player, boolean plus) {
        if (plus) {
            sendBlock(player, "nova.enabled_plus");
        } else {
            sendBlock(player, "nova.enabled");
        }
    }

    public void sendNovaDisabled(Player player) {
        sendBlock(player, "nova.disabled");
    }

    public void sendNoPermission(Player player) {
        sendLines(player, "nova.no_permission");
    }

    public void sendAlreadyEnabled(Player player) {
        sendLines(player, "nova.already_enabled");
    }

    public void sendAlreadyDisabled(Player player) {
        sendLines(player, "nova.already_disabled");
    }

    public void sendPremiumJoin(Player player) {
        sendBlock(player, "join.premium_auto_enable");
    }

    /* =========================
       INTERNAL HELPERS
       ========================= */

    private void sendBlock(Player player, String path) {

        String title = getString(path + ".title");
        List<String> lines = getStringList(path + ".lines");

        if (title != null && !title.isEmpty()) {
            player.sendMessage(title);
        }

        for (String line : lines) {
            player.sendMessage(line);
        }
    }

    private void sendLines(Player player, String path) {
        for (String line : getStringList(path + ".lines")) {
            player.sendMessage(line);
        }
    }

    /* =========================
       SAFE GETTERS (Fallback)
       ========================= */

    private String getString(String path) {
        if (messages.contains(path)) {
            return messages.getString(path);
        }
        return fallbackMessages.getString(path);
    }

    private List<String> getStringList(String path) {
        if (messages.contains(path)) {
            return messages.getStringList(path);
        }
        return fallbackMessages.getStringList(path);
    }
}
