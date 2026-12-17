package me.prism3.logger.database.loggers.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.loggers.AbstractLogger;
import me.prism3.logger.managers.PermissionManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class RaidTriggerLogger extends AbstractLogger implements DatabasePlayerLogger {

    public RaidTriggerLogger(final LoggerAPI plugin) {
        super(plugin);
    }

    @Override
    public void logEvent(Player player, Map<String, String> placeholders) {
        final int badOmenLevel = parseIntSafe(placeholders.get("bad_omen_level"));
        final int totalWaves = parseIntSafe(placeholders.get("total_waves"));
        final int rx = parseIntSafe(placeholders.get("raid_x"));
        final int ry = parseIntSafe(placeholders.get("raid_y"));
        final int rz = parseIntSafe(placeholders.get("raid_z"));

        final String sql = "INSERT INTO player_raid_trigger (date, server_name, player_uuid, player_name, world_name, location_x, location_y, location_z, bad_omen_level, total_waves, raid_x, raid_y, raid_z, is_staff) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        executeUpdate(sql, ps -> {
            setPlayerFields(ps, player);
            ps.setInt(9, badOmenLevel);
            ps.setInt(10, totalWaves);
            ps.setInt(11, rx);
            ps.setInt(12, ry);
            ps.setInt(13, rz);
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
