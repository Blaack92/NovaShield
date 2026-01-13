package com.Blaack92.novashield;

import com.Blaack92.novashield.command.NovaCommand;
import com.Blaack92.novashield.config.ConfigManager;
import com.Blaack92.novashield.config.RankConfigManager;
import com.Blaack92.novashield.listener.MobTargetListener;
import com.Blaack92.novashield.listener.PlayerJoinListener;
import com.Blaack92.novashield.listener.PlayerMoveListener;
import com.Blaack92.novashield.manager.MessageManager;
import com.Blaack92.novashield.manager.NovaShieldManager;
import com.Blaack92.novashield.task.MobAggroProximityTask;
import com.Blaack92.novashield.task.NovaShieldParticleTask;
//import com.Blaack92.novashield.visual.NovaShieldDome;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class NovaShieldPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private RankConfigManager rankConfigManager;
    private NovaShieldManager shieldManager;
    private MessageManager messageManager;

    private NovaShieldParticleTask particleTask;
    private MobAggroProximityTask mobAggroTask;
    //private NovaShieldDome dome;

    @Override
    public void onEnable() {

        // Configs
        this.configManager = new ConfigManager(this);
        this.rankConfigManager = new RankConfigManager(this);

        // Manager
        this.messageManager = new MessageManager(this);
        this.shieldManager = new NovaShieldManager(this);

        // Visual Dome
        //this.dome = new NovaShieldDome(this, shieldManager);

        // Listener
        getServer().getPluginManager().registerEvents(
                new PlayerMoveListener(shieldManager), this);

        getServer().getPluginManager().registerEvents(
                new PlayerJoinListener(shieldManager, messageManager, this),
                this
        );



        getServer().getPluginManager().registerEvents(
                new MobTargetListener(shieldManager), this);

        // Tasks
        this.particleTask = new NovaShieldParticleTask(this, shieldManager);
        this.particleTask.start();

        this.mobAggroTask = new MobAggroProximityTask(this, shieldManager);
        this.mobAggroTask.start();

        // Command
        PluginCommand command = getCommand("novashield");
        if (command != null) {
            command.setExecutor(
                    new NovaCommand(shieldManager, messageManager, null, this)
            );
        } else {
            getLogger().severe("Command 'novashield' not found in plugin.yml!");
        }

        getLogger().info("NovaShield enabled");

    }

    @Override
    public void onDisable() {

        if (particleTask != null) particleTask.cancel();
        if (mobAggroTask != null) mobAggroTask.cancel();
        //if (dome != null) dome.clearAll();

        getLogger().info("NovaShield disabled");
    }

    // GETTER
    public ConfigManager getConfigManager() { return configManager; }
    public RankConfigManager getRankConfigManager() { return rankConfigManager; }
    public NovaShieldManager getShieldManager() { return shieldManager; }
    public MessageManager getMessageManager() { return messageManager; }
}
