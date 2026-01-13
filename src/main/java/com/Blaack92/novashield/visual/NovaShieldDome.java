package com.Blaack92.novashield.visual;

import com.Blaack92.novashield.manager.NovaShieldManager;
import org.bukkit.*;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.bukkit.entity.Display;

import java.util.*;

public class NovaShieldDome {

    private final Plugin plugin;
    private final NovaShieldManager manager;

    private final Map<UUID, List<BlockDisplay>> domes = new HashMap<>();
    private final Map<UUID, BukkitTask> followTasks = new HashMap<>();

    private static final int RINGS = 18;
    private static final int SEGMENTS = 40;

    private static final float SCALE = 0.36f;

    private static final Color GREEN  = Color.fromRGB(120, 255, 160);
    private static final Color PURPLE = Color.fromRGB(190, 130, 255);

    public NovaShieldDome(Plugin plugin, NovaShieldManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    public void show(Player player) {
        hide(player);

        World world = player.getWorld();
        double radius = manager.resolveRange(player);
        Color color = player.hasPermission("novashield.plus") ? PURPLE : GREEN;

        Location center = player.getLocation().clone().add(0, radius / 2.0, 0);
        List<BlockDisplay> displays = new ArrayList<>();

        for (int ring = 0; ring <= RINGS; ring++) {

            double theta = Math.PI * ring / RINGS;
            double y = Math.cos(theta) * radius;
            double ringRadius = Math.sin(theta) * radius;

            for (int seg = 0; seg < SEGMENTS; seg++) {

                double phi = 2 * Math.PI * seg / SEGMENTS;

                double x = Math.cos(phi) * ringRadius;
                double z = Math.sin(phi) * ringRadius;

                Location loc = center.clone().add(x, y, z);

                BlockDisplay bd = world.spawn(loc, BlockDisplay.class, d -> {
                    d.setBlock(Bukkit.createBlockData(Material.WHITE_STAINED_GLASS));
                    d.setBrightness(new Display.Brightness(15, 15));
                    d.setViewRange(64f);
                    d.setGlowing(true);
                    d.setGlowColorOverride(color);

                    d.setTransformation(new Transformation(
                            new Vector3f(0f, 0f, 0f),
                            new Quaternionf(),
                            new Vector3f(SCALE, SCALE, SCALE),
                            new Quaternionf()
                    ));
                });

                displays.add(bd);
            }
        }

        domes.put(player.getUniqueId(), displays);
        startFollow(player);
    }

    public void hide(Player player) {
        stopFollow(player);

        List<BlockDisplay> list = domes.remove(player.getUniqueId());
        if (list == null) return;

        for (BlockDisplay bd : list) {
            if (bd != null && bd.isValid()) bd.remove();
        }
    }

    public void clearAll() {
        for (UUID uuid : new HashSet<>(domes.keySet())) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) hide(p);
        }
    }

    private void startFollow(Player player) {

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {

            List<BlockDisplay> list = domes.get(player.getUniqueId());
            if (list == null || !player.isOnline()) {
                hide(player);
                return;
            }

            double radius = manager.resolveRange(player);
            Location center = player.getLocation().clone().add(0, radius / 2.0, 0);

            int i = 0;

            for (int ring = 0; ring <= RINGS; ring++) {

                double theta = Math.PI * ring / RINGS;
                double y = Math.cos(theta) * radius;
                double ringRadius = Math.sin(theta) * radius;

                for (int seg = 0; seg < SEGMENTS; seg++) {

                    if (i >= list.size()) return;

                    double phi = 2 * Math.PI * seg / SEGMENTS;
                    double x = Math.cos(phi) * ringRadius;
                    double z = Math.sin(phi) * ringRadius;

                    list.get(i).teleport(center.clone().add(x, y, z));
                    i++;
                }
            }

        }, 0L, 2L);

        followTasks.put(player.getUniqueId(), task);
    }

    private void stopFollow(Player player) {
        BukkitTask task = followTasks.remove(player.getUniqueId());
        if (task != null) task.cancel();
    }
}
