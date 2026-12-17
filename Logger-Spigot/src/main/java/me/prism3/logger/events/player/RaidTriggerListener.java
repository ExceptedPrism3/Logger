package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Location;
import org.bukkit.Raid;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.raid.RaidTriggerEvent;

import java.util.Map;

/**
 * Logs when a player triggers a Pillager Raid via Bad Omen / Raid Omen
 * under PLAYER_RAID_TRIGGER (MC 1.14 through 26.4+).
 */
public class RaidTriggerListener implements Listener {

    private final LoggerAPI plugin;

    public RaidTriggerListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRaidTrigger(final RaidTriggerEvent event) {
        final Player player = event.getPlayer();
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }

        final Raid raid = event.getRaid();
        final int badOmenLevel = raid != null ? raid.getBadOmenLevel() : 1;
        final int totalWaves = raid != null ? raid.getTotalWaves() : 0;
        final Location loc = (raid != null && raid.getLocation() != null)
                ? raid.getLocation()
                : player.getLocation();

        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("bad_omen_level", String.valueOf(badOmenLevel));
        placeholders.put("total_waves", String.valueOf(totalWaves));
        placeholders.put("raid_x", String.valueOf(loc.getBlockX()));
        placeholders.put("raid_y", String.valueOf(loc.getBlockY()));
        placeholders.put("raid_z", String.valueOf(loc.getBlockZ()));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_RAID_TRIGGER, player, placeholders);
    }
}
