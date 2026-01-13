package com.Blaack92.novashield.util;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

public final class PermissionUtil {

    private PermissionUtil() {}

    public static int getHighestInt(Player player, String prefix) {
        int highest = -1;

        for (PermissionAttachmentInfo perm : player.getEffectivePermissions()) {
            if (!perm.getValue()) continue; // ✅ nur "true" perms zählen

            String p = perm.getPermission();
            if (!p.startsWith(prefix)) continue;

            try {
                int value = Integer.parseInt(p.substring(prefix.length()));
                if (value > highest) highest = value;
            } catch (NumberFormatException ignored) {}
        }
        return highest;
    }

    public static double getHighestDouble(Player player, String prefix) {
        double highest = -1;

        for (PermissionAttachmentInfo perm : player.getEffectivePermissions()) {
            if (!perm.getValue()) continue; // ✅ nur "true" perms zählen

            String p = perm.getPermission();
            if (!p.startsWith(prefix)) continue;

            try {
                double value = Double.parseDouble(p.substring(prefix.length()));
                if (value > highest) highest = value;
            } catch (NumberFormatException ignored) {}
        }
        return highest;
    }
}
