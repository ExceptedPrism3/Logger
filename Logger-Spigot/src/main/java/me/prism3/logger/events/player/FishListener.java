package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.EnchantFormatter;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

/**
 * Logs player fishing catches (items, treasure, enchanted books with stored enchantments)
 * and hooked entities under PLAYER_FISH.
 */
public class FishListener implements Listener {

    private final LoggerAPI plugin;

    public FishListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerFish(final PlayerFishEvent event) {
        final Player player = event.getPlayer();
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }

        final PlayerFishEvent.State state = event.getState();
        final Entity caught = event.getCaught();
        if (caught == null) {
            return;
        }

        final String action;
        final String caughtType;
        final String caughtItem;

        if (state == PlayerFishEvent.State.CAUGHT_FISH && caught instanceof Item) {
            final ItemStack stack = ((Item) caught).getItemStack();
            if (stack == null || stack.getType() == null) {
                return;
            }
            action = "CAUGHT_FISH";
            caughtType = stack.getType().name();
            caughtItem = formatCaughtStack(stack);
        } else if (state == PlayerFishEvent.State.CAUGHT_ENTITY) {
            action = "HOOKED_ENTITY";
            caughtType = caught.getType() != null ? caught.getType().name() : "ENTITY";
            caughtItem = caught.getName() != null ? caught.getName() : caughtType;
        } else {
            return;
        }

        final Location loc = caught.getLocation() != null ? caught.getLocation() : player.getLocation();
        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("action", action);
        placeholders.put("caught_type", caughtType);
        placeholders.put("caught_item", caughtItem);
        placeholders.put("fish_x", String.valueOf(loc.getBlockX()));
        placeholders.put("fish_y", String.valueOf(loc.getBlockY()));
        placeholders.put("fish_z", String.valueOf(loc.getBlockZ()));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_FISH, player, placeholders);
    }

    private String formatCaughtStack(final ItemStack stack) {
        final String base = stack.getType().name() + " x" + stack.getAmount();
        final Map<Enchantment, Integer> allEnchants = new HashMap<>();
        if (stack.getEnchantments() != null) {
            allEnchants.putAll(stack.getEnchantments());
        }
        try {
            if (stack.hasItemMeta()) {
                final ItemMeta meta = stack.getItemMeta();
                if (meta instanceof EnchantmentStorageMeta) {
                    final Map<Enchantment, Integer> stored = ((EnchantmentStorageMeta) meta).getStoredEnchants();
                    if (stored != null) {
                        allEnchants.putAll(stored);
                    }
                }
            }
        } catch (final Throwable ignored) {}

        final String ench = EnchantFormatter.format(allEnchants);
        return ench.isEmpty() ? base : base + " (" + ench + ")";
    }
}
