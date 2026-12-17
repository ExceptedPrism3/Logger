package me.prism3.logger.database.loggers.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.loggers.AbstractLogger;
import me.prism3.logger.managers.PermissionManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class FishLogger extends AbstractLogger implements DatabasePlayerLogger {

    public FishLogger(final LoggerAPI plugin) {
        super(plugin);
    }

    @Override
    public void logEvent(Player player, Map<String, String> placeholders) {
        final String action = placeholders.getOrDefault("action", "CAUGHT_FISH");
        final String caughtType = placeholders.getOrDefault("caught_type", "COD");
        final String caughtItem = placeholders.getOrDefault("caught_item", caughtType);
        final int fx = parseIntSafe(placeholders.get("fish_x"));
        final int fy = parseIntSafe(placeholders.get("fish_y"));
        final int fz = parseIntSafe(placeholders.get("fish_z"));

        final String sql = "INSERT INTO player_fish (date, server_name, player_uuid, player_name, world_name, location_x, location_y, location_z, action, caught_type, caught_item, fish_x, fish_y, fish_z, is_staff) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        executeUpdate(sql, ps -> {
            setPlayerFields(ps, player);
            ps.setString(9, action);
            ps.setString(10, caughtType);
            ps.setString(11, caughtItem);
            ps.setInt(12, fx);
            ps.setInt(13, fy);
            ps.setInt(14, fz);
            ps.setBoolean(15, PermissionManager.isStaff(player));
        });
    }

    private int parseIntSafe(String val) {
        if (val == null) return 0;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
