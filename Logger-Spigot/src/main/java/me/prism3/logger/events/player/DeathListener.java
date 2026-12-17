package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.EnchantFormatter;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Logs detailed player‑death information: inventory, armor, killer (player or
 * mob), weapon, cause.
 */
public class DeathListener implements Listener {

    private final LoggerAPI plugin;

    /**
     * A mapping of EntityDamageEvent.DamageCause names to human‑readable strings,
     * keyed by String so post-1.16 causes (e.g., FREEZE in 1.17+ / 26.4 Deep Freeze,
     * SONIC_BOOM, KILL, WORLD_BORDER) work across 1.8 through 26.4+.
     */
    private static final Map<String, String> DAMAGE_CAUSE_MAP = new HashMap<>();
    static {
        DAMAGE_CAUSE_MAP.put("FIRE", "Burned to Death");
        DAMAGE_CAUSE_MAP.put("FIRE_TICK", "Burned to Death");
        DAMAGE_CAUSE_MAP.put("CAMPFIRE", "Burned in a Campfire");
        DAMAGE_CAUSE_MAP.put("HOT_FLOOR", "Burned on Magma");
        DAMAGE_CAUSE_MAP.put("LAVA", "Burned in Lava");
        DAMAGE_CAUSE_MAP.put("DROWNING", "Drowned");
        DAMAGE_CAUSE_MAP.put("FALL", "Fell from a High Place");
        DAMAGE_CAUSE_MAP.put("FLY_INTO_WALL", "Experienced Kinetic Energy");
        DAMAGE_CAUSE_MAP.put("SUFFOCATION", "Suffocated");
        DAMAGE_CAUSE_MAP.put("CRAMMING", "Squished Too Much");
        DAMAGE_CAUSE_MAP.put("WORLD_BORDER", "Suffocated in World Border");
        DAMAGE_CAUSE_MAP.put("PROJECTILE", "Shot");
        DAMAGE_CAUSE_MAP.put("ENTITY_ATTACK", "Struck Down");
        DAMAGE_CAUSE_MAP.put("ENTITY_SWEEP_ATTACK", "Struck Down");
        DAMAGE_CAUSE_MAP.put("ENTITY_EXPLOSION", "Blown Up");
        DAMAGE_CAUSE_MAP.put("BLOCK_EXPLOSION", "Blown Up");
        DAMAGE_CAUSE_MAP.put("FREEZE", "Froze to Death");
        DAMAGE_CAUSE_MAP.put("FALLING_BLOCK", "Squashed by a Falling Block");
        DAMAGE_CAUSE_MAP.put("SONIC_BOOM", "Obliterated by Sonic Boom");
        DAMAGE_CAUSE_MAP.put("VOID", "Fell Out of the World");
        DAMAGE_CAUSE_MAP.put("WITHER", "Withered Away");
        DAMAGE_CAUSE_MAP.put("MAGIC", "Killed by Magic");
        DAMAGE_CAUSE_MAP.put("POISON", "Poisoned");
        DAMAGE_CAUSE_MAP.put("THORNS", "Killed by Thorns");
        DAMAGE_CAUSE_MAP.put("DRAGON_BREATH", "Roasted in Dragon Breath");
        DAMAGE_CAUSE_MAP.put("STARVATION", "Starved to Death");
        DAMAGE_CAUSE_MAP.put("LIGHTNING", "Struck by Lightning");
        DAMAGE_CAUSE_MAP.put("CONTACT", "Pricked to Death");
        DAMAGE_CAUSE_MAP.put("KILL", "Killed");
    }

    /**
     * Constructor for the DeathListener.
     * Initializes the plugin instance.
     *
     * @param plugin the LoggerAPI plugin instance
     */
    public DeathListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    /**
     * Handles player death events.
     * Logs detailed information about the player, including inventory, armor,
     * killer, weapon, and cause of death.
     *
     * @param event the PlayerDeathEvent to handle
     */
    @EventHandler
    public void onPlayerDeath(final PlayerDeathEvent event) {

        final Player player = event.getEntity();

        // skip exempt players
        if (PermissionManager.isExempt(player))
            return;

        // base placeholders: name, uuid, location…
        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);

        // add level, inventory, armor
        placeholders.put("level", Integer.toString(player.getLevel()));
        placeholders.put("inventory", formatItemStackArray(player.getInventory().getContents()));
        placeholders.put("armor", formatItemStackArray(player.getInventory().getArmorContents()));

        // examine last damage to determine killer and cause
        final EntityDamageEvent lastDamage = player.getLastDamageCause();

        // if the last damage was caused by an entity
        if (lastDamage instanceof EntityDamageByEntityEvent) {
            final EntityDamageByEntityEvent edbe = (EntityDamageByEntityEvent) lastDamage;
            final Entity damager = edbe.getDamager();

            // if a projectile, unwrap shooter
            if (damager instanceof Projectile) {
                final Projectile proj = (Projectile) damager;

                // if the projectile has a shooter, use that as the killer
                final Entity shooter = proj.getShooter() instanceof Entity ? (Entity) proj.getShooter() : null;

                // if the shooter is a player, use that as the killer
                if (shooter != null) {
                    placeholders.put("killer", shooter.getName());
                    // weapon: projectile type
                    placeholders.put("killer_weapon", proj.getType().name());
                    // if shooter holds weapon
                    if (shooter instanceof LivingEntity) {
                        final LivingEntity le = (LivingEntity) shooter;
                        final ItemStack hand = le.getEquipment().getItemInMainHand();
                        placeholders.put("killer_weapon", formatItemStack(hand));
                    }
                }
            } else {
                // direct mob or player
                placeholders.put("killer", damager.getName());
                if (damager instanceof Player) {
                    final Player p = (Player) damager;
                    final ItemStack weapon = p.getInventory().getItemInMainHand();
                    placeholders.put("killer_weapon", formatItemStack(weapon));
                } else if (damager instanceof LivingEntity) {
                    final LivingEntity le = (LivingEntity) damager;
                    final ItemStack hand = le.getEquipment().getItemInMainHand();
                    placeholders.put("killer_weapon", formatItemStack(hand));
                } else {
                    placeholders.put("killer_weapon", "Unknown");
                }
            }

            // human‑friendly damage cause
            final String cause = formatDamageCause(lastDamage.getCause());

            placeholders.put("death_cause", cause);
            placeholders.put("cause", cause);
        } else {
            // no entity killer: environmental death
            placeholders.put("killer", "None");
            placeholders.put("killer_weapon", "None");

            final String cause = lastDamage != null ? formatDamageCause(lastDamage.getCause()) : "Unknown";

            placeholders.put("death_cause", cause);
            placeholders.put("cause", cause);
        }

        // fire off the log
        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_DEATH, player, placeholders);
    }

    /**
     * Formats an array of ItemStacks into a human‑readable string.
     * Filters out null and AIR stacks, and formats each stack with its type and
     * amount.
     *
     * @param items the array of ItemStacks to format
     * @return a formatted string representing the ItemStacks
     */
    private String formatItemStackArray(final ItemStack[] items) {
        final List<String> formatted = Arrays.stream(items == null ? new ItemStack[0] : items)
                .filter(i -> i != null && i.getType() != Material.AIR)
                .map(this::formatItemStack)
                .collect(Collectors.toList());
        return formatted.isEmpty() ? "None" : String.join(", ", formatted);
    }

    /**
     * Formats a single ItemStack into a human‑readable string.
     * If the stack is null or AIR, returns "Empty".
     * Otherwise, formats the type and amount, and includes enchantments if present.
     *
     * @param item the ItemStack to format
     * @return a formatted string representing the ItemStack
     */
    private String formatItemStack(final ItemStack item) {

        if (item == null || item.getType() == Material.AIR)
            return "Empty";

        final String base = item.getType().name() + " x" + item.getAmount();
        final String ench = EnchantFormatter.format(item.getEnchantments());

        return ench.isEmpty() ? base : base + " (" + ench + ")";
    }

    public static String formatDamageCause(final EntityDamageEvent.DamageCause damageCause) {
        if (damageCause == null) return "Unknown";
        return formatDamageCauseName(damageCause.name());
    }

    public static String formatDamageCauseName(final String causeName) {
        if (causeName == null || causeName.isEmpty()) return "Unknown";
        final String mapped = DAMAGE_CAUSE_MAP.get(causeName.toUpperCase(Locale.ROOT));
        return mapped != null ? mapped : causeName.toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
