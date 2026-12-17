package me.prism3.logger;

import me.prism3.logger.database.DatabaseLoggerFactory;
import me.prism3.logger.database.DatabasePlayerLogger;
import me.prism3.logger.database.DatabaseServerLogger;
import me.prism3.logger.events.player.*;
import me.prism3.logger.managers.LoggerManager;
import me.prism3.logger.managers.MessageManager;
import me.prism3.logger.utils.Data;
import me.prism3.logger.utils.enums.LogType;
import me.prism3.logger_core.database.DatabaseConfig;
import me.prism3.logger_core.database.DatabaseManager;
import me.prism3.logger_core.platform.LoggerPlatform;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LoggerSpigotFullSuiteTest {

    private static final String[] LANGUAGES = {
            "ar", "da_DK", "de_DE", "en_US", "es_ES", "eu_ES", "fa_IR", "fr_fr",
            "it_IT", "ja_JP", "ko_KR", "lt_LT", "nl_NL", "pt_BR", "pt_PT", "ro_RO",
            "ru_RU", "sv_SE", "tr_TR", "vi_VN", "zh_TW", "zh_cn"
    };

    private Map<String, String> buildCompletePlaceholders() {
        Map<String, String> ph = new HashMap<>();
        ph.put("world", "world");
        ph.put("player", "TestPlayer");
        ph.put("uuid", "12345678-1234-1234-1234-1234567890ab");
        ph.put("x", "100");
        ph.put("y", "64");
        ph.put("z", "-200");
        ph.put("date", "2026-10-28 12:00:00");
        ph.put("time", "2026-10-28 12:00:00");
        ph.put("message", "Hello World");
        ph.put("command", "/gamemode creative");
        ph.put("sign_x", "101");
        ph.put("sign_y", "65");
        ph.put("sign_z", "-199");
        ph.put("lines", "Line1 | Line2 | Line3 | Line4");
        ph.put("line", "Line1 | Line2 | Line3 | Line4");
        ph.put("line1", "Line1");
        ph.put("line2", "Line2");
        ph.put("line3", "Line3");
        ph.put("line4", "Line4");
        ph.put("ip", "127.0.0.1");
        ph.put("reason", "Kicked for testing");
        ph.put("level", "30");
        ph.put("death_cause", "FALL");
        ph.put("cause", "FALL");
        ph.put("killer", "Zombie");
        ph.put("killer_weapon", "IRON_SWORD");
        ph.put("inventory", "1x DIAMOND_SWORD");
        ph.put("armor", "1x DIAMOND_CHESTPLATE");
        ph.put("to_x", "150");
        ph.put("to_y", "70");
        ph.put("to_z", "-150");
        ph.put("oldX", "100");
        ph.put("oldY", "64");
        ph.put("oldZ", "-200");
        ph.put("newX", "150");
        ph.put("newY", "70");
        ph.put("newZ", "-150");
        ph.put("block", "DIAMOND_BLOCK");
        ph.put("block_x", "102");
        ph.put("block_y", "64");
        ph.put("block_z", "-198");
        ph.put("bucket", "LAVA_BUCKET");
        ph.put("bucket_x", "103");
        ph.put("bucket_y", "64");
        ph.put("bucket_z", "-197");
        ph.put("action", "RENAMED");
        ph.put("item_type", "DIAMOND_SWORD");
        ph.put("old_name", "Diamond Sword");
        ph.put("new_name", "Excalibur");
        ph.put("renamed", "Excalibur");
        ph.put("anvil_x", "104");
        ph.put("anvil_y", "64");
        ph.put("anvil_z", "-196");
        ph.put("amount", "64");
        ph.put("item", "NETHERITE_INGOT");
        ph.put("has_nbt", "true");
        ph.put("nbt_data", "{CustomModelData:1}");
        ph.put("enchants", "SHARPNESS 5");
        ph.put("enchanting_table_x", "105");
        ph.put("enchanting_table_y", "64");
        ph.put("enchanting_table_z", "-195");
        ph.put("page_count", "3");
        ph.put("first_page_snippet", "Once upon a time...");
        ph.put("book_title", "Chronicles");
        ph.put("author", "TestPlayer");
        ph.put("furnace_x", "106");
        ph.put("furnace_y", "64");
        ph.put("furnace_z", "-194");
        ph.put("game-mode", "CREATIVE");
        ph.put("item_amount", "4");
        ph.put("tnt_location_x", "107");
        ph.put("tnt_location_y", "64");
        ph.put("tnt_location_z", "-193");
        ph.put("container", "CHEST");
        ph.put("container_x", "108");
        ph.put("container_y", "64");
        ph.put("container_z", "-192");
        ph.put("original", "1x APPLE");
        ph.put("modified", "2x APPLE");
        ph.put("removed_items", "None");
        ph.put("added_items", "1x APPLE");
        ph.put("entity_type", "CREEPER");
        ph.put("entity_x", "109");
        ph.put("entity_y", "64");
        ph.put("entity_z", "-191");
        ph.put("mob_type", "VILLAGER");
        ph.put("mob_x", "110");
        ph.put("mob_y", "64");
        ph.put("mob_z", "-190");
        ph.put("advancement", "minecraft:story/mine_diamond");
        ph.put("logname", "OAK_LOG");
        ph.put("block_before", "OAK_LOG");
        ph.put("block_after", "STRIPPED_OAK_LOG");
        ph.put("used_tool", "DIAMOND_AXE");
        ph.put("lever_state", "ON");
        ph.put("lever_x", "111");
        ph.put("lever_y", "64");
        ph.put("lever_z", "-189");
        ph.put("villager_profession", "LIBRARIAN");
        ph.put("villager_level", "5");
        ph.put("cost_1", "16x EMERALD");
        ph.put("cost_2", "1x BOOK");
        ph.put("result", "1x ENCHANTED_BOOK");
        ph.put("input", "1x GOLD_INGOT");
        ph.put("output", "4x ENDER_PEARL");
        ph.put("charges", "4");
        ph.put("horse_type", "HORSE");
        ph.put("horse_uuid", "87654321-4321-4321-4321-ba0987654321");
        ph.put("horse_name", "Roach");
        ph.put("owner_uuid", "12345678-1234-1234-1234-1234567890ab");
        ph.put("owner", "TestPlayer");
        ph.put("tamed", "true");
        ph.put("saddle", "true");
        ph.put("details", "MOUNT HORSE");
        ph.put("victim", "Warden");
        ph.put("fall_distance", "12.5");
        ph.put("damage", "45.0");
        ph.put("vault_x", "112");
        ph.put("vault_y", "64");
        ph.put("vault_z", "-188");
        ph.put("items", "1x HEAVY_CORE");
        ph.put("explosive_type", "END_CRYSTAL");
        ph.put("crystal_x", "113");
        ph.put("crystal_y", "65");
        ph.put("crystal_z", "-187");
        ph.put("potion_type", "INVISIBILITY");
        ph.put("affected_count", "3");
        ph.put("potion_x", "114");
        ph.put("potion_y", "64");
        ph.put("potion_z", "-186");
        ph.put("caught_type", "ENCHANTED_BOOK");
        ph.put("caught_item", "ENCHANTED_BOOK x1 (Mending 1)");
        ph.put("fish_x", "115");
        ph.put("fish_y", "63");
        ph.put("fish_z", "-185");
        ph.put("spear_item", "DIAMOND_SPEAR");
        ph.put("lunge_power", "3");
        ph.put("bad_omen_level", "4");
        ph.put("total_waves", "7");
        ph.put("raid_x", "116");
        ph.put("raid_y", "68");
        ph.put("raid_z", "-184");
        ph.put("total", "16384");
        ph.put("used", "8192");
        ph.put("free", "8192");
        ph.put("tps", "19.95");
        ph.put("log", "Manual audit entry");
        ph.put("sender", "RconAdmin");
        ph.put("executor", "AdminPlayer");
        ph.put("target", "NewPlayer");
        return ph;
    }

    @Test
    public void testAllLogTypesExistInSpigotConfigYml() {
        File configFile = new File("src/main/resources/config.yml");
        assertTrue(configFile.exists(), "Spigot config.yml must exist");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);

        for (LogType type : LogType.values()) {
            assertTrue(config.contains(type.getConfigPath()),
                    "config.yml is missing path '" + type.getConfigPath() + "' for LogType." + type.name());
        }
    }

    @Test
    public void testAllElevenLanguageFilesFormatEveryLogTypeWithoutUnreplacedPlaceholders(@TempDir Path tempDir) throws Exception {
        Map<String, String> placeholders = buildCompletePlaceholders();
        Pattern unreplacedPattern = Pattern.compile("%[a-zA-Z0-9_-]+%");

        File messagesDir = new File(tempDir.toFile(), "messages");
        assertTrue(messagesDir.mkdirs());
        for (String lang : LANGUAGES) {
            File src = new File("src/main/resources/messages/" + lang + ".yml");
            assertTrue(src.exists(), "Language file missing: " + src.getAbsolutePath());
            Files.copy(src.toPath(), new File(messagesDir, lang + ".yml").toPath());
        }

        for (String lang : LANGUAGES) {
            LoggerAPI plugin = mock(LoggerAPI.class);
            Data data = mock(Data.class);
            when(plugin.getDataFolder()).thenReturn(tempDir.toFile());
            when(plugin.getData()).thenReturn(data);
            when(data.getLanguage()).thenReturn(lang);
            when(data.getTimeFormatter()).thenReturn("2026-10-28 12:00:00");

            MessageManager mm = new MessageManager(plugin);

            for (LogType type : LogType.values()) {
                if (type == LogType.STAFF) continue;

                for (char channel : new char[]{'F', 'D'}) {
                    for (boolean isStaff : new boolean[]{false, true}) {
                        String formatted = mm.getMessage(type, isStaff, placeholders, channel, null);
                        assertNotNull(formatted);
                        assertFalse(formatted.startsWith("Message not found:"),
                                lang + " missing template for " + type + " (channel=" + channel + ", staff=" + isStaff + "): " + formatted);
                        assertFalse(formatted.startsWith("[File] Event:") || formatted.startsWith("[Discord] Event:"),
                                lang + " fell back to default template for " + type + " (channel=" + channel + ", staff=" + isStaff + "): " + formatted);

                        Matcher m = unreplacedPattern.matcher(formatted);
                        assertFalse(m.find(),
                                lang + " has unreplaced placeholder '" + (m.matches() ? m.group() : "") + "' in "
                                        + type + " (channel=" + channel + ", staff=" + isStaff + "): " + formatted);
                    }
                }
            }
        }
    }

    @Test
    public void testAllFiftyLogTypesInsertIntoSQLiteDatabaseCleanly(@TempDir Path tempDir) throws Exception {
        LoggerPlatform platform = mock(LoggerPlatform.class);
        when(platform.getDataFolder()).thenReturn(tempDir.toFile());
        when(platform.isDebug()).thenReturn(true);

        DatabaseConfig dbConfig = new DatabaseConfig(
                true, "sqlite", "localhost", 3306, "logger", "root", "", "", 30
        );
        DatabaseManager dbManager = new DatabaseManager(platform, dbConfig);
        dbManager.initialize();
        assertTrue(dbManager.isEnabled(), "SQLite DatabaseManager should be enabled");

        LoggerAPI plugin = mock(LoggerAPI.class);
        Data data = mock(Data.class);
        when(plugin.getDatabaseManager()).thenReturn(dbManager);
        when(plugin.getData()).thenReturn(data);
        when(data.getServerName()).thenReturn("survival-1");

        Player player = mock(Player.class);
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        Location loc = new Location(world, 100.0, 64.0, -200.0);
        when(player.getUniqueId()).thenReturn(UUID.fromString("12345678-1234-1234-1234-1234567890ab"));
        when(player.getName()).thenReturn("TestPlayer");
        when(player.getWorld()).thenReturn(world);
        when(player.getLocation()).thenReturn(loc);
        when(player.hasPermission(anyString())).thenReturn(false);

        Map<String, String> placeholders = buildCompletePlaceholders();

        int executedLoggers = 0;
        for (LogType type : LogType.values()) {
            if (type == LogType.STAFF) continue;

            Object logger = DatabaseLoggerFactory.createLogger(type, plugin);
            assertNotNull(logger, "DatabaseLoggerFactory returned null for " + type);

            if (logger instanceof DatabasePlayerLogger) {
                ((DatabasePlayerLogger) logger).logEvent(player, placeholders);
                executedLoggers++;
            } else if (logger instanceof DatabaseServerLogger) {
                ((DatabaseServerLogger) logger).logEvent(placeholders);
                executedLoggers++;
            } else {
                fail("Unknown logger type for " + type);
            }
        }

        assertEquals(56, executedLoggers, "All 56 non-STAFF LogType values must have been executed");

        // Also test server_status update and proxy unified tables (player_events, server_events)
        dbManager.updateServerStatus("survival-1", "1.8.6", true);

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("INSERT INTO player_events (server_name, player_name, event_type, message) VALUES ('proxy', 'TestPlayer', 'Player-Switch', 'Switched from hub to survival-1')");
            stmt.executeUpdate("INSERT INTO server_events (server_name, event_type, message) VALUES ('proxy', 'Server-Side.Start', 'Proxy started')");
        }

        // Shutdown flushes all queued tasks synchronously
        dbManager.shutdown();

        // Re-open SQLite file directly and verify every single table has rows
        try (Connection verifyConn = java.sql.DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("logs.db").toAbsolutePath());
             Statement stmt = verifyConn.createStatement()) {

            for (String table : dbManager.getPlayerTableNames()) {
                if (table.equals("player_server_switch")) {
                    // Proxy switch uses player_events or player_server_switch
                    continue;
                }
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    assertTrue(rs.next());
                    int count = rs.getInt(1);
                    assertTrue(count >= 1, "Expected at least 1 row in table '" + table + "' after running all loggers, found " + count);
                }
            }
        }
    }

    @Test
    @SuppressWarnings({"unchecked", "deprecation"})
    public void testSpigotEventListenersPopulateExpectedPlaceholders() {
        LoggerAPI plugin = mock(LoggerAPI.class);
        Data data = mock(Data.class);
        LoggerManager loggerManager = mock(LoggerManager.class);
        when(plugin.getData()).thenReturn(data);
        when(plugin.getLoggerManager()).thenReturn(loggerManager);
        when(data.isEnabled(any())).thenReturn(true);
        when(data.isShowIP()).thenReturn(true);
        when(data.getTimeFormatter()).thenReturn("2026-10-28 12:00:00");
        when(data.getEntitiesToLog()).thenReturn(Collections.singletonList("CREEPER"));

        Player player = mock(Player.class);
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        Location fromLoc = new Location(world, 10, 64, 20);
        Location toLoc = new Location(world, 50, 70, 80);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("TestPlayer");
        when(player.getWorld()).thenReturn(world);
        when(player.getLocation()).thenReturn(fromLoc);
        when(player.hasPermission(anyString())).thenReturn(false);

        // 1. WoodStripListener
        PlayerInventory inv = mock(PlayerInventory.class);
        ItemStack diamondAxe = mock(ItemStack.class);
        when(diamondAxe.getType()).thenReturn(Material.DIAMOND_AXE);
        when(player.getInventory()).thenReturn(inv);
        when(inv.getItemInMainHand()).thenReturn(diamondAxe);
        Block oakLog = mock(Block.class);
        when(oakLog.getType()).thenReturn(Material.OAK_LOG);
        when(oakLog.getLocation()).thenReturn(fromLoc);
        when(oakLog.getX()).thenReturn(12);
        when(oakLog.getY()).thenReturn(65);
        when(oakLog.getZ()).thenReturn(22);

        WoodStripListener woodListener = new WoodStripListener(plugin);
        PlayerInteractEvent interactEvent = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, diamondAxe, oakLog, org.bukkit.block.BlockFace.UP);
        woodListener.onWoodStripped(interactEvent);

        ArgumentCaptor<Map<String, String>> mapCaptor = ArgumentCaptor.forClass(Map.class);
        verify(loggerManager).logEvent(eq(LogType.PLAYER_WOOD_STRIP), eq(player), mapCaptor.capture());
        Map<String, String> woodPh = mapCaptor.getValue();
        assertEquals("OAK_LOG", woodPh.get("logname"));
        assertEquals("OAK_LOG", woodPh.get("block_before"));
        assertEquals("STRIPPED_OAK_LOG", woodPh.get("block_after"));
        assertEquals("DIAMOND_AXE", woodPh.get("used_tool"));
        // Verify WoodStripListener did NOT manually mutate the block type
        verify(oakLog, never()).setType(any());

        // 2. TeleportListener
        TeleportListener tpListener = new TeleportListener(plugin);
        PlayerTeleportEvent tpEvent = new PlayerTeleportEvent(player, fromLoc, toLoc, PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
        tpListener.onPlayerTeleport(tpEvent);

        verify(loggerManager).logEvent(eq(LogType.PLAYER_TELEPORT), eq(player), mapCaptor.capture());
        Map<String, String> tpPh = mapCaptor.getValue();
        assertEquals("50", tpPh.get("to_x"));
        assertEquals("50", tpPh.get("newX"));
        assertEquals("10", tpPh.get("oldX"));
        assertEquals("ENDER_PEARL", tpPh.get("cause"));

        // 3. SignInteractionListener
        SignInteractionListener signListener = new SignInteractionListener(plugin);
        SignChangeEvent signEvent = mock(SignChangeEvent.class);
        when(signEvent.isCancelled()).thenReturn(false);
        when(signEvent.getPlayer()).thenReturn(player);
        when(signEvent.getBlock()).thenReturn(oakLog);
        when(signEvent.getLines()).thenReturn(new String[]{"Hello", "World", "Line3", "Line4"});
        signListener.onSignChange(signEvent);

        verify(loggerManager).logEvent(eq(LogType.PLAYER_SIGN_INTERACTION), eq(player), mapCaptor.capture());
        Map<String, String> signPh = mapCaptor.getValue();
        assertEquals("Hello", signPh.get("line1"));
        assertEquals("World", signPh.get("line2"));
        assertTrue(signPh.get("lines").contains("Hello"));

        // 4. JoinListener (including first-join PLAYER_REGISTRATION)
        when(player.hasPlayedBefore()).thenReturn(false);
        JoinListener joinListener = new JoinListener(plugin);
        PlayerJoinEvent joinEvent = mock(PlayerJoinEvent.class);
        when(joinEvent.getPlayer()).thenReturn(player);
        joinListener.onPlayerJoin(joinEvent);

        verify(loggerManager).logEvent(eq(LogType.PLAYER_REGISTRATION), eq(player), mapCaptor.capture());
        assertNotNull(mapCaptor.getValue(), "PLAYER_REGISTRATION placeholders must not be null");
        assertNotNull(mapCaptor.getValue().get("date"), "PLAYER_REGISTRATION must populate 'date' placeholder");
        verify(loggerManager).logEvent(eq(LogType.PLAYER_JOIN), eq(player), any());

        // 5. EntityDeathListener
        LivingEntity creeper = mock(LivingEntity.class);
        when(creeper.getKiller()).thenReturn(player);
        when(creeper.getLocation()).thenReturn(toLoc);
        EntityDeathEvent edEvent = mock(EntityDeathEvent.class);
        when(edEvent.isCancelled()).thenReturn(false);
        when(edEvent.getEntity()).thenReturn(creeper);
        when(edEvent.getEntityType()).thenReturn(EntityType.CREEPER);
        EntityDeathListener edListener = new EntityDeathListener(plugin);
        edListener.onEntityDeath(edEvent);

        verify(loggerManager).logEvent(eq(LogType.PLAYER_ENTITY_DEATH), eq(player), mapCaptor.capture());
        assertEquals("CREEPER", mapCaptor.getValue().get("entity_type"));

        // 6. Modern 26.4+ VersionUtil, FriendlyEnchants, DeathListener & Non-AbstractHorse Mounts
        me.prism3.logger.utils.VersionUtil v26_4 = me.prism3.logger.utils.VersionUtil.parseVersionString("26.4.build.70-alpha");
        assertNotNull(v26_4);
        assertTrue(v26_4.isModern());
        assertTrue(v26_4.isAtLeast(26, 4, 0));

        me.prism3.logger.utils.VersionUtil v26_4_1 = me.prism3.logger.utils.VersionUtil.parseVersionString("git-Paper-75 (MC: 26.4.1)");
        assertNotNull(v26_4_1);
        assertTrue(v26_4_1.isAtLeast(26, 4, 1));

        me.prism3.logger.utils.VersionUtil v1_8 = me.prism3.logger.utils.VersionUtil.parseVersionString("1.8.8-R0.1-SNAPSHOT");
        assertNotNull(v1_8);
        assertTrue(v1_8.isLegacy());

        assertEquals("Sharpness", me.prism3.logger.utils.enums.FriendlyEnchants.friendlyNameForKey("sharpness"));
        assertEquals("Luck of the Sea", me.prism3.logger.utils.enums.FriendlyEnchants.friendlyNameForKey("luck_of_the_sea"));
        assertEquals("Infinity", me.prism3.logger.utils.enums.FriendlyEnchants.friendlyNameForKey("infinity"));
        assertEquals("Lunge", me.prism3.logger.utils.enums.FriendlyEnchants.friendlyNameForKey("lunge"));
        assertEquals("Frost Bite", me.prism3.logger.utils.enums.FriendlyEnchants.friendlyNameForKey("frost_bite"));

        assertEquals("Froze to Death", DeathListener.formatDamageCauseName("FREEZE"));
        assertEquals("Squashed by a Falling Block", DeathListener.formatDamageCauseName("FALLING_BLOCK"));

        org.bukkit.entity.Vehicle modernMount = mock(org.bukkit.entity.Vehicle.class,
                withSettings().extraInterfaces(org.bukkit.entity.Tameable.class, org.bukkit.inventory.InventoryHolder.class));
        when(modernMount.getUniqueId()).thenReturn(UUID.randomUUID());
        when(modernMount.getCustomName()).thenReturn("DeepFreezeMount");
        when(((org.bukkit.entity.Tameable) modernMount).isTamed()).thenReturn(true);
        when(((org.bukkit.entity.Tameable) modernMount).getOwner()).thenReturn(player);

        org.bukkit.event.vehicle.VehicleEnterEvent mountEnter = new org.bukkit.event.vehicle.VehicleEnterEvent(modernMount, player);
        HorseInteractionListener horseListener = new HorseInteractionListener(plugin);
        horseListener.onVehicleEnter(mountEnter);

        verify(loggerManager).logEvent(eq(LogType.PLAYER_HORSE_INTERACTION), eq(player), mapCaptor.capture());
        assertEquals("mounted", mapCaptor.getValue().get("action"));
        assertEquals("DeepFreezeMount", mapCaptor.getValue().get("horse_name"));
        assertEquals("Yes", mapCaptor.getValue().get("tamed"));

        // 7. EndCrystalListener (Placement & Detonation)
        Block obsidianBlock = mock(Block.class);
        when(obsidianBlock.getType()).thenReturn(Material.OBSIDIAN);
        when(obsidianBlock.getLocation()).thenReturn(new Location(world, 200, 70, 200));
        ItemStack crystalItem = mock(ItemStack.class);
        when(crystalItem.getType()).thenReturn(Material.END_CRYSTAL);
        PlayerInteractEvent crystalPlaceEvent = mock(PlayerInteractEvent.class);
        when(crystalPlaceEvent.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        when(crystalPlaceEvent.getClickedBlock()).thenReturn(obsidianBlock);
        when(crystalPlaceEvent.getPlayer()).thenReturn(player);
        when(crystalPlaceEvent.getItem()).thenReturn(crystalItem);

        EndCrystalListener crystalListener = new EndCrystalListener(plugin);
        crystalListener.onPlayerInteract(crystalPlaceEvent);
        verify(loggerManager).logEvent(eq(LogType.PLAYER_END_CRYSTAL), eq(player), mapCaptor.capture());
        assertEquals("placed", mapCaptor.getValue().get("action"));
        assertEquals("END_CRYSTAL", mapCaptor.getValue().get("explosive_type"));
        assertEquals("71", mapCaptor.getValue().get("crystal_y"));

        org.bukkit.entity.EnderCrystal enderCrystal = mock(org.bukkit.entity.EnderCrystal.class);
        when(enderCrystal.getLocation()).thenReturn(new Location(world, 200, 71, 200));
        org.bukkit.event.entity.EntityDamageByEntityEvent crystalHitEvent = mock(org.bukkit.event.entity.EntityDamageByEntityEvent.class);
        when(crystalHitEvent.getEntity()).thenReturn(enderCrystal);
        when(crystalHitEvent.getDamager()).thenReturn(player);
        crystalListener.onCrystalDamage(crystalHitEvent);
        verify(loggerManager, times(2)).logEvent(eq(LogType.PLAYER_END_CRYSTAL), eq(player), mapCaptor.capture());
        assertEquals("detonated", mapCaptor.getValue().get("action"));

        // 8. PotionListener (Drink & Splash)
        ItemStack potionStack = mock(ItemStack.class);
        when(potionStack.getType()).thenReturn(Material.POTION);
        when(potionStack.hasItemMeta()).thenReturn(false);
        PlayerItemConsumeEvent consumeEvent = mock(PlayerItemConsumeEvent.class);
        when(consumeEvent.getPlayer()).thenReturn(player);
        when(consumeEvent.getItem()).thenReturn(potionStack);
        PotionListener potionListener = new PotionListener(plugin);
        potionListener.onPotionDrink(consumeEvent);
        verify(loggerManager).logEvent(eq(LogType.PLAYER_POTION), eq(player), mapCaptor.capture());
        assertEquals("drank", mapCaptor.getValue().get("action"));

        org.bukkit.entity.ThrownPotion thrownPotion = mock(org.bukkit.entity.ThrownPotion.class);
        when(thrownPotion.getShooter()).thenReturn(player);
        when(thrownPotion.getItem()).thenReturn(potionStack);
        when(thrownPotion.getLocation()).thenReturn(toLoc);
        org.bukkit.event.entity.PotionSplashEvent splashEvent = mock(org.bukkit.event.entity.PotionSplashEvent.class);
        when(splashEvent.getPotion()).thenReturn(thrownPotion);
        when(splashEvent.getAffectedEntities()).thenReturn(Collections.singletonList(creeper));
        potionListener.onPotionSplash(splashEvent);
        verify(loggerManager, times(2)).logEvent(eq(LogType.PLAYER_POTION), eq(player), mapCaptor.capture());
        assertEquals("splashed", mapCaptor.getValue().get("action"));
        assertEquals("1", mapCaptor.getValue().get("affected_count"));

        // 9. FishListener (Caught Fish / Enchanted Book)
        org.bukkit.entity.Item caughtDrop = mock(org.bukkit.entity.Item.class);
        ItemStack bookCatch = mock(ItemStack.class);
        when(bookCatch.getType()).thenReturn(Material.ENCHANTED_BOOK);
        when(bookCatch.getAmount()).thenReturn(1);
        when(bookCatch.getEnchantments()).thenReturn(Collections.emptyMap());
        when(caughtDrop.getItemStack()).thenReturn(bookCatch);
        when(caughtDrop.getLocation()).thenReturn(toLoc);

        PlayerFishEvent fishEvent = mock(PlayerFishEvent.class);
        when(fishEvent.getPlayer()).thenReturn(player);
        when(fishEvent.getState()).thenReturn(PlayerFishEvent.State.CAUGHT_FISH);
        when(fishEvent.getCaught()).thenReturn(caughtDrop);

        FishListener fishListener = new FishListener(plugin);
        fishListener.onPlayerFish(fishEvent);
        verify(loggerManager).logEvent(eq(LogType.PLAYER_FISH), eq(player), mapCaptor.capture());
        assertEquals("CAUGHT_FISH", mapCaptor.getValue().get("action"));
        assertEquals("ENCHANTED_BOOK", mapCaptor.getValue().get("caught_type"));
        assertTrue(mapCaptor.getValue().get("caught_item").contains("ENCHANTED_BOOK x1"));

        // 10. RaidTriggerListener (Bad Omen / Raid Omen)
        org.bukkit.Raid mockRaid = mock(org.bukkit.Raid.class);
        when(mockRaid.getBadOmenLevel()).thenReturn(5);
        when(mockRaid.getTotalWaves()).thenReturn(7);
        when(mockRaid.getLocation()).thenReturn(new Location(world, 300, 65, -400));
        org.bukkit.event.raid.RaidTriggerEvent raidEvent = new org.bukkit.event.raid.RaidTriggerEvent(mockRaid, world, player);

        RaidTriggerListener raidListener = new RaidTriggerListener(plugin);
        raidListener.onRaidTrigger(raidEvent);
        verify(loggerManager).logEvent(eq(LogType.PLAYER_RAID_TRIGGER), eq(player), mapCaptor.capture());
        assertEquals("5", mapCaptor.getValue().get("bad_omen_level"));
        assertEquals("7", mapCaptor.getValue().get("total_waves"));
        assertEquals("300", mapCaptor.getValue().get("raid_x"));
    }

    @Test
    public void testWebPanelLogsPhpAndDataPhpMatchDatabaseManagerSchema() throws Exception {
        File clientLogsPhp = new File("../logger-web-client/api/v1/logs.php");
        File clientDataPhp = new File("../logger-web-client/api/v1/data.php");
        org.junit.jupiter.api.Assumptions.assumeTrue(
                clientLogsPhp.exists() && clientDataPhp.exists(),
                "Skipping private Web Panel schema check when logger-web-client is not present");

        LoggerPlatform platform = mock(LoggerPlatform.class);
        DatabaseConfig dbConfig = new DatabaseConfig(false, "sqlite", "", 3306, "", "", "", "", 30);
        DatabaseManager dbManager = new DatabaseManager(platform, dbConfig);

        for (String panelDir : new String[]{"../logger-web-client", "../logger-web-master"}) {
            File logsPhpFile = new File(panelDir + "/api/v1/logs.php");
            File dataPhpFile = new File(panelDir + "/api/v1/data.php");
            if (!logsPhpFile.exists() || !dataPhpFile.exists()) continue;

            String logsPhp = Files.readString(logsPhpFile.toPath());
            String dataPhp = Files.readString(dataPhpFile.toPath());

            for (String table : dbManager.getPlayerTableNames()) {
                assertTrue(dataPhp.contains("'" + table + "'"),
                        panelDir + " data.php repair_schema is missing table definition for: " + table);
                if (!table.equals("server_status") && !table.equals("server_player_count")) {
                    assertTrue(logsPhp.contains("'" + table + "'"),
                            panelDir + " logs.php is missing query definition for table: " + table);
                }
            }

            File appJsFile = new File(panelDir + "/assets/js/app.js");
            if (appJsFile.exists()) {
                String appJs = Files.readString(appJsFile.toPath());
                for (String uiEventType : new String[]{
                        "END_CRYSTAL", "POTION", "FISH",
                        "SPEAR_LUNGE", "RAID_TRIGGER"
                }) {
                    assertTrue(appJs.contains("case '" + uiEventType + "'"),
                            panelDir + " assets/js/app.js is missing UI parser/badge wiring for: " + uiEventType);
                }
            }
        }

        File clientUpdatePhp = new File("../logger-web-client/update.php");
        if (clientUpdatePhp.exists()) {
            String updatePhp = Files.readString(clientUpdatePhp.toPath());
            for (String newTable : new String[]{
                    "player_end_crystal", "player_potion", "player_fish",
                    "player_spear_lunge", "player_raid_trigger"
            }) {
                assertTrue(updatePhp.contains("'" + newTable + "'"),
                        "logger-web-client/update.php is missing upgrade schema for: " + newTable);
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testEndToEndRealPipelineConfigMessagesFileDiscordDatabaseAndViewForNewEvents(@TempDir Path tempDir) throws Exception {
        // 1. Copy real config.yml, discord.yml, and all 22 messages/*.yml into temp plugin dataFolder
        File messagesDir = new File(tempDir.toFile(), "messages");
        assertTrue(messagesDir.mkdirs());
        for (String lang : LANGUAGES) {
            Files.copy(new File("src/main/resources/messages/" + lang + ".yml").toPath(),
                    new File(messagesDir, lang + ".yml").toPath());
        }
        File realConfigFile = new File("src/main/resources/config.yml");
        YamlConfiguration realConfig = YamlConfiguration.loadConfiguration(realConfigFile);
        realConfig.set("Database.Enable", true);
        realConfig.set("Database.Type", "SQLite");
        realConfig.set("Database.Table-Prefix", "");

        // 2. Initialize real SQLite DatabaseManager
        LoggerPlatform platform = mock(LoggerPlatform.class);
        when(platform.getDataFolder()).thenReturn(tempDir.toFile());
        when(platform.isDebug()).thenReturn(false);
        DatabaseConfig dbConfig = new DatabaseConfig(
                true, "sqlite", "localhost", 3306, "logger", "root", "", "", 30
        );
        DatabaseManager dbManager = new DatabaseManager(platform, dbConfig);
        dbManager.initialize();
        assertTrue(dbManager.isEnabled());

        // 3. Wire real MessageManager + real LoggerManager + captured FileLogger & DiscordManager
        LoggerAPI plugin = mock(LoggerAPI.class);
        Data data = mock(Data.class);
        Data.DatabaseSettings dbSettings = new Data.DatabaseSettings(realConfig);
        me.prism3.logger.utils.FileLogger fileLogger = mock(me.prism3.logger.utils.FileLogger.class);
        me.prism3.logger_core.discord.DiscordManager discordBridge = mock(me.prism3.logger_core.discord.DiscordManager.class);
        when(discordBridge.isEnabled()).thenReturn(true);

        when(plugin.getDataFolder()).thenReturn(tempDir.toFile());
        when(plugin.getConfig()).thenReturn(realConfig);
        when(plugin.getData()).thenReturn(data);
        when(plugin.getDatabaseManager()).thenReturn(dbManager);
        when(plugin.getFileLogger()).thenReturn(fileLogger);
        when(plugin.getDiscordManager()).thenReturn(discordBridge);

        when(data.getLanguage()).thenReturn("en_US");
        when(data.getTimeFormatter()).thenReturn("2026-12-16 18:55:00");
        when(data.getServerName()).thenReturn("smp-26");
        when(data.isLogToFile()).thenReturn(true);
        when(data.isStaffEnabled()).thenReturn(true);
        when(data.getDatabaseSettings()).thenReturn(dbSettings);

        MessageManager realMessageManager = new MessageManager(plugin);
        when(plugin.getMessageManager()).thenReturn(realMessageManager);

        LoggerManager realLoggerManager = new LoggerManager(plugin);
        when(plugin.getLoggerManager()).thenReturn(realLoggerManager);

        // 4. Mock player & world
        Player player = mock(Player.class);
        World netherWorld = mock(World.class);
        when(netherWorld.getName()).thenReturn("world_nether");
        when(netherWorld.getEnvironment()).thenReturn(World.Environment.NETHER);
        Location playerLoc = new Location(netherWorld, 120, 70, -80);
        UUID playerUuid = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getName()).thenReturn("CrystalTester");
        when(player.getWorld()).thenReturn(netherWorld);
        when(player.getLocation()).thenReturn(playerLoc);
        when(player.hasPermission(anyString())).thenReturn(false);

        // 5. Verify config.yml toggle OFF suppresses logging completely
        realConfig.set("Log-Player.End-Crystal", false);
        EndCrystalListener crystalListener = new EndCrystalListener(plugin);
        Block obsidian = mock(Block.class);
        when(obsidian.getType()).thenReturn(Material.OBSIDIAN);
        when(obsidian.getLocation()).thenReturn(new Location(netherWorld, 121, 70, -81));
        ItemStack crystalStack = mock(ItemStack.class);
        when(crystalStack.getType()).thenReturn(Material.END_CRYSTAL);
        PlayerInteractEvent disabledCrystalPlace = mock(PlayerInteractEvent.class);
        when(disabledCrystalPlace.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        when(disabledCrystalPlace.getClickedBlock()).thenReturn(obsidian);
        when(disabledCrystalPlace.getPlayer()).thenReturn(player);
        when(disabledCrystalPlace.getItem()).thenReturn(crystalStack);
        crystalListener.onPlayerInteract(disabledCrystalPlace);

        // Re-enable Log-Player.End-Crystal = true and fire all 5 events through the REAL LoggerManager
        realConfig.set("Log-Player.End-Crystal", true);
        crystalListener.onPlayerInteract(disabledCrystalPlace);

        // Projectile detonation of End Crystal
        org.bukkit.entity.EnderCrystal crystalEntity = mock(org.bukkit.entity.EnderCrystal.class);
        when(crystalEntity.getLocation()).thenReturn(new Location(netherWorld, 121, 71, -81));
        org.bukkit.entity.Arrow arrow = mock(org.bukkit.entity.Arrow.class);
        when(arrow.getShooter()).thenReturn(player);
        org.bukkit.event.entity.EntityDamageByEntityEvent arrowCrystalHit = mock(org.bukkit.event.entity.EntityDamageByEntityEvent.class);
        when(arrowCrystalHit.getEntity()).thenReturn(crystalEntity);
        when(arrowCrystalHit.getDamager()).thenReturn(arrow);
        crystalListener.onCrystalDamage(arrowCrystalHit);

        // PotionListener: Drink Ominous Bottle + Splash + Lingering
        PotionListener potionListener = new PotionListener(plugin);
        Material ominousBottleMat = mock(Material.class);
        when(ominousBottleMat.name()).thenReturn("OMINOUS_BOTTLE");
        ItemStack ominousBottle = mock(ItemStack.class);
        when(ominousBottle.getType()).thenReturn(ominousBottleMat);
        PlayerItemConsumeEvent drinkOminous = mock(PlayerItemConsumeEvent.class);
        when(drinkOminous.getPlayer()).thenReturn(player);
        when(drinkOminous.getItem()).thenReturn(ominousBottle);
        potionListener.onPotionDrink(drinkOminous);

        org.bukkit.entity.ThrownPotion lingeringThrown = mock(org.bukkit.entity.ThrownPotion.class);
        when(lingeringThrown.getShooter()).thenReturn(player);
        when(lingeringThrown.getItem()).thenReturn(ominousBottle);
        when(lingeringThrown.getLocation()).thenReturn(playerLoc);
        org.bukkit.event.entity.LingeringPotionSplashEvent lingeringEvent = mock(org.bukkit.event.entity.LingeringPotionSplashEvent.class);
        when(lingeringEvent.getEntity()).thenReturn(lingeringThrown);
        new PotionListener.LingeringSubListener(potionListener).onLingeringSplash(lingeringEvent);

        // FishListener: Enchanted Book with stored enchantment + Hooked Entity
        FishListener fishListener = new FishListener(plugin);
        org.bukkit.entity.Item bookEntity = mock(org.bukkit.entity.Item.class);
        ItemStack enchantedBook = mock(ItemStack.class);
        when(enchantedBook.getType()).thenReturn(Material.ENCHANTED_BOOK);
        when(enchantedBook.getAmount()).thenReturn(1);
        when(enchantedBook.getEnchantments()).thenReturn(Collections.emptyMap());
        when(enchantedBook.hasItemMeta()).thenReturn(true);
        org.bukkit.inventory.meta.EnchantmentStorageMeta storageMeta = mock(org.bukkit.inventory.meta.EnchantmentStorageMeta.class);
        org.bukkit.enchantments.Enchantment mockMending = mock(org.bukkit.enchantments.Enchantment.class);
        when(mockMending.getKey()).thenReturn(org.bukkit.NamespacedKey.minecraft("mending"));
        when(storageMeta.getStoredEnchants()).thenReturn(Collections.singletonMap(mockMending, 1));
        when(enchantedBook.getItemMeta()).thenReturn(storageMeta);
        when(bookEntity.getItemStack()).thenReturn(enchantedBook);
        when(bookEntity.getLocation()).thenReturn(playerLoc);

        PlayerFishEvent fishBookEvent = mock(PlayerFishEvent.class);
        when(fishBookEvent.getPlayer()).thenReturn(player);
        when(fishBookEvent.getState()).thenReturn(PlayerFishEvent.State.CAUGHT_FISH);
        when(fishBookEvent.getCaught()).thenReturn(bookEntity);
        fishListener.onPlayerFish(fishBookEvent);

        PlayerFishEvent fishHookEvent = mock(PlayerFishEvent.class);
        LivingEntity hookedMob = mock(LivingEntity.class);
        when(hookedMob.getType()).thenReturn(EntityType.CREEPER);
        when(hookedMob.getName()).thenReturn("Creeper");
        when(hookedMob.getLocation()).thenReturn(playerLoc);
        when(fishHookEvent.getPlayer()).thenReturn(player);
        when(fishHookEvent.getState()).thenReturn(PlayerFishEvent.State.CAUGHT_ENTITY);
        when(fishHookEvent.getCaught()).thenReturn(hookedMob);
        fishListener.onPlayerFish(fishHookEvent);

        // Spear Lunge event through real LoggerManager
        Map<String, String> spearPh = me.prism3.logger.managers.PlayerManager.getPlayerManager(player).populatePlaceholders(player);
        spearPh.put("action", "spear_kill");
        spearPh.put("spear_item", "NETHERITE_SPEAR");
        spearPh.put("victim", "Vindicator");
        spearPh.put("lunge_power", "3");
        spearPh.put("damage", "22.50");
        realLoggerManager.logEvent(LogType.PLAYER_SPEAR_LUNGE, player, spearPh);

        // RaidTriggerListener
        org.bukkit.Raid raid = mock(org.bukkit.Raid.class);
        when(raid.getBadOmenLevel()).thenReturn(4);
        when(raid.getTotalWaves()).thenReturn(7);
        when(raid.getLocation()).thenReturn(new Location(netherWorld, 500, 68, -250));
        RaidTriggerListener raidListener = new RaidTriggerListener(plugin);
        raidListener.onRaidTrigger(new org.bukkit.event.raid.RaidTriggerEvent(raid, netherWorld, player));

        // 6. Flush async queues cleanly (give file worker brief moment before shutdown drains remaining)
        Thread.sleep(150);
        realLoggerManager.shutdown();
        dbManager.shutdown();

        // 7. Verify FileLogger received 8 formatted messages (2 crystal, 2 potion, 2 fish, 1 spear, 1 raid; disabled crystal was ignored!)
        ArgumentCaptor<LogType> fileTypeCaptor = ArgumentCaptor.forClass(LogType.class);
        ArgumentCaptor<String> fileMsgCaptor = ArgumentCaptor.forClass(String.class);
        verify(fileLogger, times(8)).log(fileTypeCaptor.capture(), fileMsgCaptor.capture());

        Pattern unreplaced = Pattern.compile("%[a-zA-Z0-9_-]+%");
        for (String msg : fileMsgCaptor.getAllValues()) {
            assertFalse(msg.contains("Message not found:"), "Unexpected missing template in file log: " + msg);
            assertFalse(unreplaced.matcher(msg).find(), "Unreplaced placeholder in file log: " + msg);
        }
        assertTrue(fileMsgCaptor.getAllValues().stream().anyMatch(m -> m.contains("ENCHANTED_BOOK x1 (Mending:1)")),
                "FishListener must log stored Enchanted Book enchantments (Mending:1)");
        assertTrue(fileMsgCaptor.getAllValues().stream().anyMatch(m -> m.contains("NETHERITE_SPEAR") && m.contains("22.50")),
                "SpearLunge must format spear_item and damage cleanly");

        // 8. Verify DiscordManager received all 8 formatted Discord messages with exact LogType names and no unreplaced placeholders
        ArgumentCaptor<String> discTypeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> discMsgCaptor = ArgumentCaptor.forClass(String.class);
        verify(discordBridge, times(8)).sendMessage(discTypeCaptor.capture(), discMsgCaptor.capture(), any(), anyString());
        for (String dMsg : discMsgCaptor.getAllValues()) {
            assertFalse(dMsg.contains("Message not found:"), "Unexpected missing template in Discord log: " + dMsg);
            assertFalse(unreplaced.matcher(dMsg).find(), "Unreplaced placeholder in Discord log: " + dMsg);
        }
        assertTrue(discTypeCaptor.getAllValues().containsAll(Arrays.asList(
                "PLAYER_END_CRYSTAL", "PLAYER_POTION", "PLAYER_FISH", "PLAYER_SPEAR_LUNGE", "PLAYER_RAID_TRIGGER"
        )));

        // 9. Verify SQLite rows & exact column data + View.getRawTableForType & View.getSummary for ALL LogTypes
        java.lang.reflect.Method getRawTable = me.prism3.logger.commands.subcommands.View.class
                .getDeclaredMethod("getRawTableForType", LogType.class);
        getRawTable.setAccessible(true);
        Set<String> validTables = new HashSet<>(dbManager.getPlayerTableNames());
        for (LogType lt : LogType.values()) {
            if (lt == LogType.STAFF) continue;
            String tbl = (String) getRawTable.invoke(null, lt);
            assertTrue(validTables.contains(tbl),
                    "View.getRawTableForType(" + lt + ") returned '" + tbl + "' which does not exist in DatabaseManager!");
        }

        try (Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("logs.db").toAbsolutePath());
             Statement st = conn.createStatement()) {

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*), MIN(action), MAX(action) FROM player_end_crystal")) {
                assertTrue(rs.next());
                assertEquals(2, rs.getInt(1), "Disabled End-Crystal event must not be stored; only 2 enabled events expected");
                assertEquals("detonated", rs.getString(2));
                assertEquals("placed", rs.getString(3));
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*), MIN(action), MAX(potion_type) FROM player_potion")) {
                assertTrue(rs.next());
                assertEquals(2, rs.getInt(1));
                assertEquals("drank", rs.getString(2));
                assertEquals("OMINOUS_BOTTLE", rs.getString(3));
            }
            try (ResultSet rs = st.executeQuery("SELECT caught_item FROM player_fish WHERE action = 'CAUGHT_FISH'")) {
                assertTrue(rs.next());
                assertEquals("ENCHANTED_BOOK x1 (Mending:1)", rs.getString(1));
            }
            try (ResultSet rs = st.executeQuery("SELECT action, spear_item, victim, lunge_power, damage FROM player_spear_lunge")) {
                assertTrue(rs.next());
                assertEquals("spear_kill", rs.getString(1));
                assertEquals("NETHERITE_SPEAR", rs.getString(2));
                assertEquals("Vindicator", rs.getString(3));
                assertEquals(3, rs.getInt(4));
                assertEquals(22.50, rs.getDouble(5), 0.001);
            }
            try (ResultSet rs = st.executeQuery("SELECT bad_omen_level, total_waves, raid_x, raid_y, raid_z FROM player_raid_trigger")) {
                assertTrue(rs.next());
                assertEquals(4, rs.getInt(1));
                assertEquals(7, rs.getInt(2));
                assertEquals(500, rs.getInt(3));
                assertEquals(68, rs.getInt(4));
                assertEquals(-250, rs.getInt(5));
            }
        }
    }
}
