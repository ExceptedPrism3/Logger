package me.prism3.logger.v1_21.listeners;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * Logs modern entity bucket captures (e.g., SULFUR_CUBE_BUCKET in 26.2+,
 * AXOLOTL_BUCKET, TADPOLE_BUCKET, and fish buckets) under PLAYER_BUCKET_FILL.
 */
public class EntityBucketListener implements Listener {

    private final LoggerAPI plugin;

    public EntityBucketListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEntity(final PlayerBucketEntityEvent event) {
        final Player player = event.getPlayer();
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }

        final ItemStack entityBucket = event.getEntityBucket();
        final String bucketType = (entityBucket != null && entityBucket.getType() != null)
                ? entityBucket.getType().name()
                : (event.getEntity() != null && event.getEntity().getType() != null
                        ? event.getEntity().getType().name() + "_BUCKET"
                        : "ENTITY_BUCKET");

        final Location loc = (event.getEntity() != null && event.getEntity().getLocation() != null)
                ? event.getEntity().getLocation()
                : player.getLocation();

        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("bucket", bucketType);
        placeholders.put("bucket_x", String.valueOf(loc.getBlockX()));
        placeholders.put("bucket_y", String.valueOf(loc.getBlockY()));
        placeholders.put("bucket_z", String.valueOf(loc.getBlockZ()));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_BUCKET_FILL, player, placeholders);
    }
}
