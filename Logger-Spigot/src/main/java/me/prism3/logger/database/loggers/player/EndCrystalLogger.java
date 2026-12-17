package me.prism3.logger.database.loggers.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.loggers.AbstractLogger;
import me.prism3.logger.managers.PermissionManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class EndCrystalLogger extends AbstractLogger implements DatabasePlayerLogger {

    public EndCrystalLogger(final LoggerAPI plugin) {
        super(plugin);
    }

    @Override
    public void logEvent(Player player, Map<String, String> placeholders) {
        final String action = placeholders.getOrDefault("action", "detonated");
        final String explosiveType = placeholders.getOrDefault("explosive_type", "END_CRYSTAL");
        final int cx = parseIntSafe(placeholders.get("crystal_x"));
        final int cy = parseIntSafe(placeholders.get("crystal_y"));
        final int cz = parseIntSafe(placeholders.get("crystal_z"));

        final String sql = "INSERT INTO player_end_crystal (date, server_name, player_uuid, player_name, world_name, location_x, location_y, location_z, action, explosive_type, crystal_x, crystal_y, crystal_z, is_staff) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        executeUpdate(sql, ps -> {
            setPlayerFields(ps, player);
            ps.setString(9, action);
            ps.setString(10, explosiveType);
            ps.setInt(11, cx);
            ps.setInt(12, cy);
            ps.setInt(13, cz);
            ps.setBoolean(14, PermissionManager.isStaff(player));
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
