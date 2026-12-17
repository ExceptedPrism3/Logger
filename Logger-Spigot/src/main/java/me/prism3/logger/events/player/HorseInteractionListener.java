package me.prism3.logger.events.player;

import me.prism3.logger.LoggerAPI;
import me.prism3.logger.managers.PermissionManager;
import me.prism3.logger.managers.PlayerManager;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.Material;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;

/**
 * Listens for player interactions with horses and mountable animals (Horses, Camels, Camel Husks,
 * Llamas, Donkeys, Mules, Nautilus, Zombie Nautilus, Happy Ghasts: mounting, dismounting, opening inventories).
 */
public class HorseInteractionListener implements Listener {

    private final LoggerAPI plugin;

    public HorseInteractionListener(final LoggerAPI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleEnter(final VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player && isSupportedMount(event.getVehicle())) {
            final Player player = (Player) event.getEntered();
            logMountEvent(player, event.getVehicle(), "mounted", "Player mounted vehicle");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleExit(final VehicleExitEvent event) {
        if (event.getExited() instanceof Player && isSupportedMount(event.getVehicle())) {
            final Player player = (Player) event.getExited();
            logMountEvent(player, event.getVehicle(), "dismounted", "Player dismounted vehicle");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryOpen(final InventoryOpenEvent event) {
        final InventoryHolder holder = event.getInventory().getHolder();
        if (event.getPlayer() instanceof Player && holder instanceof Entity && isSupportedMount((Entity) holder)) {
            final Player player = (Player) event.getPlayer();
            logMountEvent(player, (Entity) holder, "opened inventory of", "Player opened mount inventory");
        }
    }

    private boolean isSupportedMount(final Entity entity) {
        if (entity == null) return false;
        if (entity instanceof AbstractHorse) return true;
        if (entity instanceof Vehicle && entity instanceof Tameable) return true; // e.g., Nautilus, ZombieNautilus
        if (entity instanceof Vehicle && entity.getType() != null) {
            final String typeName = entity.getType().name();
            return typeName.contains("NAUTILUS") || typeName.equals("HAPPY_GHAST");
        }
        return false;
    }

    private void logMountEvent(final Player player, final Entity mount, final String action, final String details) {
        if (player == null || PermissionManager.isExempt(player)) {
            return;
        }

        final Map<String, String> placeholders = PlayerManager.getPlayerManager(player).populatePlaceholders(player);

        final String rawType = mount.getType() != null ? mount.getType().name() : "HORSE";
        final String friendlyType = formatEntityName(rawType);
        final String horseName = (mount.getCustomName() != null && !mount.getCustomName().isEmpty())
                ? mount.getCustomName()
                : "Unnamed";
        final String horseUuid = mount.getUniqueId().toString();

        boolean isTamed = false;
        AnimalTamer tamer = null;
        if (mount instanceof AbstractHorse) {
            final AbstractHorse horse = (AbstractHorse) mount;
            isTamed = horse.isTamed();
            tamer = horse.getOwner();
        } else if (mount instanceof Tameable) {
            final Tameable tameable = (Tameable) mount;
            isTamed = tameable.isTamed();
            tamer = tameable.getOwner();
        }

        final String ownerName = (tamer != null && tamer.getName() != null)
                ? tamer.getName()
                : (isTamed ? "Unknown" : "None (Wild)");
        final String ownerUuid = (tamer != null && tamer.getUniqueId() != null)
                ? tamer.getUniqueId().toString()
                : "None";

        boolean hasSaddle = false;
        String armorType = "None";

        if (mount instanceof AbstractHorse) {
            final AbstractHorse horse = (AbstractHorse) mount;
            hasSaddle = horse.getInventory().getSaddle() != null
                    && horse.getInventory().getSaddle().getType() != Material.AIR;
            if (horse instanceof Horse) {
                final ItemStack armor = ((Horse) horse).getInventory().getArmor();
                if (armor != null && armor.getType() != Material.AIR) {
                    armorType = formatEntityName(armor.getType().name());
                }
            }
        } else if (mount instanceof InventoryHolder) {
            // Modern mounts such as Nautilus / ZombieNautilus (ArmoredSaddledMountInventory)
            final Inventory inv = ((InventoryHolder) mount).getInventory();
            if (inv != null) {
                final ItemStack saddle = invokeItemGetter(inv, "getSaddle");
                if (saddle != null && saddle.getType() != Material.AIR) {
                    hasSaddle = true;
                }
                final ItemStack armor = invokeItemGetter(inv, "getArmor");
                if (armor != null && armor.getType() != Material.AIR) {
                    armorType = formatEntityName(armor.getType().name());
                }
            }
        }

        // Check BODY equipment slot on modern LivingEntity mounts (e.g., HappyGhast harness, Wolf/Horse/Nautilus body slot)
        if ("None".equals(armorType) && mount instanceof LivingEntity) {
            try {
                final EntityEquipment eq = ((LivingEntity) mount).getEquipment();
                if (eq != null) {
                    final EquipmentSlot bodySlot = EquipmentSlot.valueOf("BODY");
                    final Method getItemMethod = EntityEquipment.class.getMethod("getItem", EquipmentSlot.class);
                    final Object bodyObj = getItemMethod.invoke(eq, bodySlot);
                    if (bodyObj instanceof ItemStack) {
                        final ItemStack bodyItem = (ItemStack) bodyObj;
                        if (bodyItem.getType() != Material.AIR) {
                            if (bodyItem.getType().name().endsWith("_HARNESS")) {
                                hasSaddle = true;
                            }
                            armorType = formatEntityName(bodyItem.getType().name());
                        }
                    }
                }
            } catch (final Throwable ignored) {}
        }

        String extraDetails = details;
        if (mount instanceof ChestedHorse) {
            final boolean hasChest = ((ChestedHorse) mount).isCarryingChest();
            extraDetails += hasChest ? " [Chest: Yes]" : " [Chest: No]";
        }

        placeholders.put("action", action);
        placeholders.put("horse_type", friendlyType);
        placeholders.put("horse_name", horseName);
        placeholders.put("horse_uuid", horseUuid);
        placeholders.put("owner", ownerName);
        placeholders.put("owner_uuid", ownerUuid);
        placeholders.put("tamed", isTamed ? "Yes" : "No");
        placeholders.put("saddle", hasSaddle ? "Yes" : "No");
        placeholders.put("armor", armorType);
        placeholders.put("details", extraDetails);

        this.plugin.getLoggerManager().logEvent(LogType.PLAYER_HORSE_INTERACTION, player, placeholders);
    }

    private ItemStack invokeItemGetter(final Object target, final String methodName) {
        try {
            final Method m = target.getClass().getMethod(methodName);
            final Object res = m.invoke(target);
            if (res instanceof ItemStack) {
                return (ItemStack) res;
            }
        } catch (final Throwable ignored) {}
        return null;
    }

    private String formatEntityName(final String name) {
        if (name == null) return "Unknown";
        final String[] parts = name.toLowerCase(Locale.ROOT).split("_");
        final StringBuilder sb = new StringBuilder();
        for (final String part : parts) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}
