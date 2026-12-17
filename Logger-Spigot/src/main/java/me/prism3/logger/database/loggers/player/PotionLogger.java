package me.prism3.logger.database.loggers.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.loggers.AbstractLogger;
import me.prism3.logger.managers.PermissionManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class PotionLogger extends AbstractLogger implements DatabasePlayerLogger {

    public PotionLogger(final LoggerAPI plugin) {
        super(plugin);
    }

    @Override
    public void logEvent(Player player, Map<String, String> placeholders) {
        final String action = placeholders.getOrDefault("action", "drank");
        final String potionType = placeholders.getOrDefault("potion_type", "POTION");
        final int affectedCount = parseIntSafe(placeholders.get("affected_count"));
        final int px = parseIntSafe(placeholders.get("potion_x"));
        final int py = parseIntSafe(placeholders.get("potion_y"));
        final int pz = parseIntSafe(placeholders.get("potion_z"));

        final String sql = "INSERT INTO player_potion (date, server_name, player_uuid, player_name, world_name, location_x, location_y, location_z, action, potion_type, affected_count, potion_x, potion_y, potion_z, is_staff) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        executeUpdate(sql, ps -> {
            setPlayerFields(ps, player);
            ps.setString(9, action);
            ps.setString(10, potionType);
            ps.setInt(11, affectedCount);
            ps.setInt(12, px);
            ps.setInt(13, py);
            ps.setInt(14, pz);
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
