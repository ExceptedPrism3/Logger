package me.prism3.logger.v1_21.listeners;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Logs Paper 26.x+ Spear Lunge bursts (io.papermc.paper.event.entity.EntityLungeEvent)
 * and Spear lunge/mounted/kill combat attacks (WOODEN_SPEAR .. NETHERITE_SPEAR & COPPER_SPEAR)
 * under PLAYER_SPEAR_LUNGE.
 */
public class SpearLungeListener implements Listener {

    private static final long LUNGE_WINDOW_MS = 1_500L;
    private final LoggerAPI plugin;
    private final Map<UUID, ActiveLunge> activeLunges = new ConcurrentHashMap<>();

    public SpearLungeListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    /**
     * Dynamically hooks Paper 26.x's io.papermc.paper.event.entity.EntityLungeEvent if present at runtime.
     */
    @SuppressWarnings("unchecked")
    public void registerDynamicPaperEvents(final Plugin bukkitPlugin) {
        try {
            final Class<? extends Event> lungeClass = (Class<? extends Event>) Class.forName("io.papermc.paper.event.entity.EntityLungeEvent");
            final Method getEntityMethod = lungeClass.getMethod("getEntity");
            final Method getLungePowerMethod = lungeClass.getMethod("getLungePower");

            bukkitPlugin.getServer().getPluginManager().registerEvent(
                    lungeClass,
                    this,
                    EventPriority.MONITOR,
                    (listener, event) -> {
                        if (!lungeClass.isInstance(event)) return;
                        if (event instanceof Cancellable && ((Cancellable) event).isCancelled()) return;
                        try {
                            final Object entityObj = getEntityMethod.invoke(event);
                            if (entityObj instanceof Player) {
                                final int power = ((Number) getLungePowerMethod.invoke(event)).intValue();
                                handleLungeBurst((Player) entityObj, power);
                            }
                        } catch (final Throwable ignored) {}
                    },
                    bukkitPlugin,
                    true
            );
        } catch (final ClassNotFoundException ignored) {
            // Running on 1.21.x prior to Spear EntityLungeEvent addition; EntityDamageByEntityEvent still handles spear attacks
        } catch (final Throwable ignored) {}
    }

    public void handleLungeBurst(final Player player, final int lungePower) {
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }
        this.activeLunges.put(player.getUniqueId(), new ActiveLunge(lungePower, System.currentTimeMillis()));

        final ItemStack held = player.getInventory() != null ? player.getInventory().getItemInMainHand() : null;
        final String spearName = (held != null && held.getType() != null && held.getType().name().endsWith("_SPEAR"))
                ? held.getType().name()
                : "SPEAR";

        recordSpearEvent(player, "lunge", spearName, "None", lungePower, 0.0);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpearAttack(final EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        final Player player = (Player) event.getDamager();
        if (PermissionManager.isExempt(player)) {
            return;
        }

        final ItemStack held = player.getInventory() != null ? player.getInventory().getItemInMainHand() : null;
        if (held == null || held.getType() == null || !held.getType().name().endsWith("_SPEAR")) {
            return;
        }

        final long now = System.currentTimeMillis();
        final ActiveLunge recent = this.activeLunges.get(player.getUniqueId());
        final boolean hasRecentLunge = recent != null && (now - recent.timestamp <= LUNGE_WINDOW_MS);

        final Entity target = event.getEntity();
        final double finalDamage = event.getFinalDamage();
        final boolean isKill = (target instanceof LivingEntity)
                && (((LivingEntity) target).getHealth() - finalDamage <= 0.0);
        final boolean isCharge = hasRecentLunge || player.isSprinting() || player.isInsideVehicle() || player.getFallDistance() > 0.5f;

        if (!isCharge && !isKill) {
            return;
        }

        int lungePower = hasRecentLunge ? recent.power : resolveLungeEnchantLevel(held);
        final String action = isKill ? "spear_kill" : (hasRecentLunge ? "lunge_strike" : "spear_charge");
        final String victimName = target != null && target.getName() != null ? target.getName() : "Unknown";

        recordSpearEvent(player, action, held.getType().name(), victimName, lungePower, finalDamage);
    }

    private int resolveLungeEnchantLevel(final ItemStack spear) {
        try {
            if (spear.getEnchantments() != null) {
                for (Map.Entry<Enchantment, Integer> e : spear.getEnchantments().entrySet()) {
                    if (e.getKey() != null && e.getKey().getKey() != null
                            && "lunge".equalsIgnoreCase(e.getKey().getKey().getKey())) {
                        return e.getValue() != null ? e.getValue() : 0;
                    }
                }
            }
        } catch (final Throwable ignored) {}
        return 0;
    }

    private void recordSpearEvent(final Player player, final String action, final String spearItem,
                                  final String victim, final int lungePower, final double damage) {
        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        placeholders.put("action", action);
        placeholders.put("spear_item", spearItem);
        placeholders.put("victim", victim);
        placeholders.put("lunge_power", String.valueOf(lungePower));
        placeholders.put("damage", String.format(Locale.US, "%.2f", damage));

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_SPEAR_LUNGE, player, placeholders);
    }

    private static final class ActiveLunge {
        final int power;
        final long timestamp;

        ActiveLunge(final int power, final long timestamp) {
            this.power = power;
            this.timestamp = timestamp;
        }
    }
}
