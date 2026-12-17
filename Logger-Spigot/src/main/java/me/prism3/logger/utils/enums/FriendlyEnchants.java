package me.prism3.logger.utils.enums;

import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import me.prism3.logger.utils.VersionUtil;

import java.util.HashMap;
import java.util.Map;


/**
 * Friendly names for all vanilla enchants from MC 1.8 through 26.4+.
 * Includes a fast lookup map keyed by both modern NamespacedKey keys and legacy Bukkit enum names,
 * plus clean Title-Case formatting for custom data-pack enchantments.
 */
public enum FriendlyEnchants {

    // ===== BOW =====
    ARROW_DAMAGE("Power", "power"),
    ARROW_FIRE("Flame", "flame"),
    ARROW_INFINITE("Infinity", "infinity"),
    ARROW_KNOCKBACK("Punch", "punch"),

    // ===== CROSSBOW =====
    MULTISHOT("Multishot", "multishot"),
    PIERCING("Piercing", "piercing"),
    QUICK_CHARGE("Quick Charge", "quick_charge"),

    // ===== SWORD/AXE =====
    DAMAGE_ALL("Sharpness", "sharpness"),
    DAMAGE_UNDEAD("Smite", "smite"),
    DAMAGE_ARTHROPODS("Bane of Arthropods", "bane_of_arthropods"),
    FIRE_ASPECT("Fire Aspect", "fire_aspect"),
    KNOCKBACK("Knockback", "knockback"),
    LOOT_BONUS_MOBS("Looting", "looting"),
    SWEEPING_EDGE("Sweeping Edge", "sweeping_edge", "sweeping"),
    CLEAVING("Cleaving", "cleaving"),

    // ===== MACE (1.21+ Tricky Trials) =====
    BREACH("Breach", "breach"),
    DENSITY("Density", "density"),
    WIND_BURST("Wind Burst", "wind_burst"),

    // ===== SPEAR (Mounts of Mayhem / 26.x) =====
    LUNGE("Lunge", "lunge"),

    // ===== ARMOR =====
    PROTECTION_ENVIRONMENTAL("Protection", "protection"),
    PROTECTION_FALL("Feather Falling", "feather_falling"),
    PROTECTION_FIRE("Fire Protection", "fire_protection"),
    PROTECTION_EXPLOSIONS("Blast Protection", "blast_protection"),
    PROTECTION_PROJECTILE("Projectile Protection", "projectile_protection"),
    THORNS("Thorns", "thorns"),
    DEPTH_STRIDER("Depth Strider", "depth_strider"),
    FROST_WALKER("Frost Walker", "frost_walker"),
    OXYGEN("Respiration", "respiration"),
    WATER_WORKER("Aqua Affinity", "aqua_affinity"),
    SOUL_SPEED("Soul Speed", "soul_speed"),
    SWIFT_SNEAK("Swift Sneak", "swift_sneak"),

    // ===== TOOLS =====
    DIG_SPEED("Efficiency", "efficiency"),
    SILK_TOUCH("Silk Touch", "silk_touch"),
    LOOT_BONUS_BLOCKS("Fortune", "fortune"),

    // ===== TRIDENT =====
    IMPALING("Impaling", "impaling"),
    CHANNELING("Channeling", "channeling"),
    RIPTIDE("Riptide", "riptide"),
    LOYALTY("Loyalty", "loyalty"),

    // ===== FISHING =====
    LUCK("Luck of the Sea", "luck_of_the_sea"),
    LURE("Lure", "lure"),

    // ===== MISC =====
    DURABILITY("Unbreaking", "unbreaking"),
    MENDING("Mending", "mending"),

    // ===== CURSES =====
    BINDING_CURSE("Curse of Binding", true, "binding_curse"),
    VANISHING_CURSE("Curse of Vanishing", true, "vanishing_curse");

    private final String friendlyName;
    private final boolean isCurse;
    private final String[] modernKeys;

    FriendlyEnchants(String friendlyName, boolean isCurse, String... modernKeys) {
        this.friendlyName = friendlyName;
        this.isCurse = isCurse;
        this.modernKeys = modernKeys;
    }

    FriendlyEnchants(String friendlyName, String... modernKeys) {
        this(friendlyName, false, modernKeys);
    }

    /** Friendly name getter */
    public String getFriendlyName() {
        return friendlyName;
    }

    /** Curse flag */
    public boolean isCurse() {
        return isCurse;
    }

    // ------------------------------------------------------------------------
    // STATIC LOOKUP
    // ------------------------------------------------------------------------

    private static final Map<String, FriendlyEnchants> LOOKUP = new HashMap<>();

    static {
        for (FriendlyEnchants fe : values()) {
            // map by legacy Bukkit enum name
            LOOKUP.put(fe.name(), fe);
            // map by modern NamespacedKey keys (1.13 - 26.4+)
            if (fe.modernKeys != null) {
                for (String key : fe.modernKeys) {
                    LOOKUP.put(key.toUpperCase(java.util.Locale.ROOT), fe);
                }
            }
        }
    }

    /**
     * Looks up a friendly enchant by its Bukkit Enchantment.
     * Falls back to Title-Cased key for custom data-pack enchantments (1.21+ / 26.x).
     */
    public static String friendlyNameFor(final Enchantment ench) {
        if (ench == null) return "Unknown";
        try {
            String raw = null;
            if (VersionUtil.CURRENT != null && VersionUtil.CURRENT.isModern()) {
                try {
                    final NamespacedKey key = ench.getKey();
                    if (key != null && key.getKey() != null) {
                        raw = key.getKey().toUpperCase(java.util.Locale.ROOT);
                    }
                } catch (Throwable ignored) {}
            }
            if (raw == null) {
                raw = ench.getName() != null ? ench.getName().toUpperCase(java.util.Locale.ROOT) : "UNKNOWN";
            }

            final FriendlyEnchants fe = LOOKUP.get(raw);
            return fe != null ? fe.getFriendlyName() : formatCustomKey(raw);
        } catch (Throwable e) {
            try {
                return ench.getName() != null ? formatCustomKey(ench.getName()) : "Unknown";
            } catch (Throwable ignored) {
                return "Unknown";
            }
        }
    }

    public static String friendlyNameForKey(final String key) {
        if (key == null || key.isEmpty()) return "Unknown";
        final String normalized = key.replace("minecraft:", "").toUpperCase(java.util.Locale.ROOT);
        final FriendlyEnchants fe = LOOKUP.get(normalized);
        return fe != null ? fe.getFriendlyName() : formatCustomKey(normalized);
    }

    private static String formatCustomKey(final String raw) {
        if (raw == null || raw.isEmpty()) return "Unknown";
        final String[] parts = raw.toLowerCase(java.util.Locale.ROOT).split("_");
        final StringBuilder sb = new StringBuilder();
        for (final String part : parts) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.length() > 0 ? sb.toString() : raw;
    }
}
