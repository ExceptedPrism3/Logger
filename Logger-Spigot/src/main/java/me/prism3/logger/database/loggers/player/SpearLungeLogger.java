package me.prism3.logger.database.loggers.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.loggers.AbstractLogger;
import me.prism3.logger.managers.PermissionManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class SpearLungeLogger extends AbstractLogger implements DatabasePlayerLogger {

    public SpearLungeLogger(final LoggerAPI plugin) {
        super(plugin);
    }

    @Override
    public void logEvent(Player player, Map<String, String> placeholders) {
        final String action = placeholders.getOrDefault("action", "lunge");
        final String spearItem = placeholders.getOrDefault("spear_item", "SPEAR");
        final String victim = placeholders.getOrDefault("victim", "None");
        int lungePower = 0;
        double damage = 0.0;
        try {
            lungePower = Integer.parseInt(placeholders.getOrDefault("lunge_power", "0"));
        } catch (NumberFormatException ignored) {}
        try {
            damage = Double.parseDouble(placeholders.getOrDefault("damage", "0"));
        } catch (NumberFormatException ignored) {}

        final int finalPower = lungePower;
        final double finalDamage = damage;

        final String sql = "INSERT INTO player_spear_lunge (date, server_name, player_uuid, player_name, world_name, location_x, location_y, location_z, action, spear_item, victim, lunge_power, damage, is_staff) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        executeUpdate(sql, ps -> {
            setPlayerFields(ps, player);
            ps.setString(9, action);
            ps.setString(10, spearItem);
            ps.setString(11, victim);
            ps.setInt(12, finalPower);
            ps.setDouble(13, finalDamage);
            ps.setBoolean(14, PermissionManager.isStaff(player));
        });
    }
}
