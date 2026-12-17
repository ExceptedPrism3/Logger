package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Logs End Crystal placements, End Crystal detonations (melee & projectile),
 * and Nether/End Bed explosions under PLAYER_END_CRYSTAL.
 */
public class EndCrystalListener implements Listener {

    private static final long BED_EXPLOSION_TTL_MS = 1_500L;
    private final LoggerAPI plugin;
    private final Map<UUID, PendingBedClick> pendingBedClicks = new ConcurrentHashMap<>();

    public EndCrystalListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(final PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        final Block clicked = event.getClickedBlock();
        final Player player = event.getPlayer();
        if (clicked == null || player == null || PermissionManager.isExempt(player)) {
            return;
        }

        final String blockName = clicked.getType().name();

        // 1. End Crystal placement on Obsidian or Bedrock
        final ItemStack item = event.getItem();
        if (item != null && "END_CRYSTAL".equals(item.getType().name())
                && ("OBSIDIAN".equals(blockName) || "BEDROCK".equals(blockName))) {
            final Location crystalLoc = clicked.getLocation().clone().add(0, 1, 0);
            recordCrystalEvent(player, "placed", "END_CRYSTAL", crystalLoc);
            return;
        }

        // 2. Track Bed right-click in non-Overworld dimensions (Nether / The End / Custom exploding dimensions)
        if (blockName.endsWith("_BED") || "BED_BLOCK".equals(blockName)) {
            final World world = clicked.getWorld();
            if (world != null && world.getEnvironment() != World.Environment.NORMAL) {
                this.pendingBedClicks.put(player.getUniqueId(),
                        new PendingBedClick(clicked.getLocation(), System.currentTimeMillis()));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCrystalDamage(final EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof EnderCrystal)) {
            return;
        }

        Player attacker = null;
        final Entity damager = event.getDamager();
        if (damager instanceof Player) {
            attacker = (Player) damager;
        } else if (damager instanceof Projectile) {
            final Object shooter = ((Projectile) damager).getShooter();
            if (shooter instanceof Player) {
                attacker = (Player) shooter;
            }
        }

        if (attacker == null || PermissionManager.isExempt(attacker)) {
            return;
        }

        recordCrystalEvent(attacker, "detonated", "END_CRYSTAL", event.getEntity().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBedBlockExplode(final BlockExplodeEvent event) {
        if (this.pendingBedClicks.isEmpty() || event.getBlock() == null) {
            return;
        }

        final Location expLoc = event.getBlock().getLocation();
        final long now = System.currentTimeMillis();

        for (Iterator<Map.Entry<UUID, PendingBedClick>> it = this.pendingBedClicks.entrySet().iterator(); it.hasNext();) {
            final Map.Entry<UUID, PendingBedClick> entry = it.next();
            final PendingBedClick pending = entry.getValue();

            if (now - pending.timestamp > BED_EXPLOSION_TTL_MS) {
                it.remove();
                continue;
            }

            if (pending.location.getWorld() != null
                    && pending.location.getWorld().equals(expLoc.getWorld())
                    && pending.location.distanceSquared(expLoc) <= 64.0) {
                final Player player = Bukkit.getPlayer(entry.getKey());
                it.remove();
                if (player != null && !PermissionManager.isExempt(player)) {
                    recordCrystalEvent(player, "detonated", "BED_EXPLOSION", expLoc);
                }
                break;
            }
        }
    }

    private void recordCrystalEvent(final Player player, final String action, final String explosiveType, final Location loc) {
        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("action", action);
        placeholders.put("explosive_type", explosiveType);
        placeholders.put("crystal_x", String.valueOf(loc.getBlockX()));
        placeholders.put("crystal_y", String.valueOf(loc.getBlockY()));
        placeholders.put("crystal_z", String.valueOf(loc.getBlockZ()));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_END_CRYSTAL, player, placeholders);
    }

    private static final class PendingBedClick {
        final Location location;
        final long timestamp;

        PendingBedClick(final Location location, final long timestamp) {
            this.location = location;
            this.timestamp = timestamp;
        }
    }
}
