package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Logs potion consumption, splash/lingering potion throws, and potion brewing
 * under PLAYER_POTION across MC 1.8 through 26.4+.
 */
public class PotionListener implements Listener {

    private static final long BREWER_ATTRIBUTION_TTL_MS = 120_000L;
    private final LoggerAPI plugin;
    private final Map<String, BrewerTouch> activeBrewers = new ConcurrentHashMap<>();

    public PotionListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    public static void registerLingeringIfSupported(final LoggerAPI plugin, final PotionListener parent) {
        try {
            Class.forName("org.bukkit.event.entity.LingeringPotionSplashEvent");
            Bukkit.getPluginManager().registerEvents(new LingeringSubListener(parent), plugin);
        } catch (final Throwable ignored) {
            // Pre-1.9 server without lingering potions
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPotionDrink(final PlayerItemConsumeEvent event) {
        final Player player = event.getPlayer();
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }
        final ItemStack item = event.getItem();
        if (item == null || item.getType() == null) {
            return;
        }
        final String matName = item.getType().name();
        if (!"POTION".equals(matName) && !"OMINOUS_BOTTLE".equals(matName)) {
            return;
        }

        final String potionDesc = describePotion(item);
        recordPotionEvent(player, "drank", potionDesc, 1, player.getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPotionSplash(final PotionSplashEvent event) {
        final ThrownPotion thrown = event.getPotion();
        if (thrown == null || !(thrown.getShooter() instanceof Player)) {
            return;
        }
        final Player player = (Player) thrown.getShooter();
        if (PermissionManager.isExempt(player)) {
            return;
        }

        final String potionDesc = describePotion(thrown.getItem());
        final int affected = event.getAffectedEntities() != null ? event.getAffectedEntities().size() : 0;
        recordPotionEvent(player, "splashed", potionDesc, affected, thrown.getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrewingStandInteract(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        if (event.getInventory() == null || event.getInventory().getType() != InventoryType.BREWING) {
            return;
        }
        final Player player = (Player) event.getWhoClicked();
        if (PermissionManager.isExempt(player)) {
            return;
        }
        final Location loc = event.getInventory().getLocation();
        if (loc != null && loc.getWorld() != null) {
            this.activeBrewers.put(blockKey(loc), new BrewerTouch(player.getUniqueId(), System.currentTimeMillis()));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    @SuppressWarnings("unchecked")
    public void onBrew(final BrewEvent event) {
        final Block block = event.getBlock();
        if (block == null || block.getWorld() == null) {
            return;
        }
        final BrewerTouch touch = this.activeBrewers.get(blockKey(block.getLocation()));
        if (touch == null || (System.currentTimeMillis() - touch.timestamp > BREWER_ATTRIBUTION_TTL_MS)) {
            return;
        }
        final Player player = Bukkit.getPlayer(touch.playerUuid);
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }

        List<ItemStack> brewedItems = new ArrayList<>();
        try {
            final Method getResults = event.getClass().getMethod("getResults");
            final Object res = getResults.invoke(event);
            if (res instanceof List) {
                brewedItems = (List<ItemStack>) res;
            }
        } catch (final Throwable ignored) {}

        if (brewedItems.isEmpty()) {
            final BrewerInventory contents = event.getContents();
            if (contents != null) {
                for (int i = 0; i < 3; i++) {
                    final ItemStack slotItem = contents.getItem(i);
                    if (slotItem != null && slotItem.getType() != Material.AIR) {
                        brewedItems.add(slotItem);
                    }
                }
            }
        }

        final List<String> descriptions = new ArrayList<>();
        for (final ItemStack stack : brewedItems) {
            if (stack != null && stack.getType() != Material.AIR) {
                descriptions.add(describePotion(stack));
            }
        }
        if (descriptions.isEmpty()) {
            return;
        }

        final String summary = descriptions.stream().distinct().collect(Collectors.joining(", "));
        recordPotionEvent(player, "brewed", summary, descriptions.size(), block.getLocation());
    }

    void recordPotionEvent(final Player player, final String action, final String potionType,
                           final int affectedCount, final Location loc) {
        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("action", action);
        placeholders.put("potion_type", potionType);
        placeholders.put("affected_count", String.valueOf(affectedCount));
        placeholders.put("potion_x", String.valueOf(loc.getBlockX()));
        placeholders.put("potion_y", String.valueOf(loc.getBlockY()));
        placeholders.put("potion_z", String.valueOf(loc.getBlockZ()));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_POTION, player, placeholders);
    }

    public static String describePotion(final ItemStack item) {
        if (item == null || item.getType() == null) {
            return "UNKNOWN_POTION";
        }
        final String matName = item.getType().name();
        if ("OMINOUS_BOTTLE".equals(matName)) {
            return "OMINOUS_BOTTLE";
        }
        try {
            if (item.hasItemMeta()) {
                final ItemMeta rawMeta = item.getItemMeta();
                if (rawMeta instanceof PotionMeta) {
                    final PotionMeta meta = (PotionMeta) rawMeta;
                    // 1. Modern 1.20.5+ / 26.4+ getBasePotionType()
                    try {
                        final Method getBasePotionType = PotionMeta.class.getMethod("getBasePotionType");
                        final Object potionType = getBasePotionType.invoke(meta);
                        if (potionType != null) {
                            return potionType.toString();
                        }
                    } catch (final Throwable ignored) {}

                    // 2. 1.9 - 1.20.4 getBasePotionData()
                    try {
                        final PotionData data = meta.getBasePotionData();
                        if (data != null && data.getType() != null) {
                            String desc = data.getType().name();
                            if (data.isUpgraded()) desc += " II";
                            else if (data.isExtended()) desc += " (Extended)";
                            return desc;
                        }
                    } catch (final Throwable ignored) {}

                    // 3. Custom potion effects
                    if (meta.hasCustomEffects()) {
                        final String custom = meta.getCustomEffects().stream()
                                .map((PotionEffect ef) -> ef.getType().getName() + " " + (ef.getAmplifier() + 1))
                                .collect(Collectors.joining(", "));
                        if (!custom.isEmpty()) {
                            return custom;
                        }
                    }
                }
                if (rawMeta != null && rawMeta.hasDisplayName()) {
                    return rawMeta.getDisplayName();
                }
            }
        } catch (final Throwable ignored) {}

        return matName;
    }

    private static String blockKey(final Location loc) {
        return loc.getWorld().getName() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }

    private static final class BrewerTouch {
        final UUID playerUuid;
        final long timestamp;

        BrewerTouch(final UUID playerUuid, final long timestamp) {
            this.playerUuid = playerUuid;
            this.timestamp = timestamp;
        }
    }

    public static final class LingeringSubListener implements Listener {
        private final PotionListener parent;

        public LingeringSubListener(final PotionListener parent) {
            this.parent = parent;
        }

        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        public void onLingeringSplash(final LingeringPotionSplashEvent event) {
            final ThrownPotion thrown = event.getEntity();
            if (thrown == null || !(thrown.getShooter() instanceof Player)) {
                return;
            }
            final Player player = (Player) thrown.getShooter();
            if (PermissionManager.isExempt(player)) {
                return;
            }
            final String potionDesc = describePotion(thrown.getItem());
            this.parent.recordPotionEvent(player, "lingered", potionDesc, 0, thrown.getLocation());
        }
    }
}
