<-!------------------------------------------ v1.8.7 ------------------------------------------!->

Additions
    [+] Full Minecraft 26.4 & 26.4.1 ("Deep Freeze") Support: Seamless compatibility across Paper, Purpur, Folia, Spigot, Velocity 3.x & 4.x (4.4.1+), and BungeeCord / Waterfall 26.x on Java 8 through Java 25.
    [+] End Crystal & Bed Explosion Logging (`PLAYER_END_CRYSTAL`): Tracks End Crystal placements on Obsidian/Bedrock, melee and projectile End Crystal detonations, and Nether/End bed explosions across File, Database (`player_end_crystal`), Discord Addon, `/logger view`, and Web Panel.
    [+] Potion Brewing, Drinking & Splash Logging (`PLAYER_POTION`): Tracks potion & Ominous Bottle consumption, splash and lingering potion throws (with affected entity counts), and Brewing Stand completions across File, Database (`player_potion`), Discord Addon, `/logger view`, and Web Panel.
    [+] Fishing Loot & Hook Logging (`PLAYER_FISH`): Tracks caught items and treasure (including stored enchantments on Enchanted Books such as Mending) and hooked entities across File, Database (`player_fish`), Discord Addon, `/logger view`, and Web Panel.
    [+] Spear Lunge & Combat Logging (`PLAYER_SPEAR_LUNGE`): Hooks Paper 26.x's `EntityLungeEvent` alongside Spear charge strikes and kills (`WOODEN_SPEAR` through `NETHERITE_SPEAR` & `COPPER_SPEAR`) across File, Database (`player_spear_lunge`), Discord Addon, `/logger view`, and Web Panel.
    [+] Pillager Raid Trigger Logging (`PLAYER_RAID_TRIGGER`): Tracks Bad Omen / Raid Omen village raid triggers with omen level, wave count, and raid coordinates across File, Database (`player_raid_trigger`), Discord Addon, `/logger view`, and Web Panel.
    [+] Modern 26.x Mount Auditing (`PLAYER_HORSE_INTERACTION`): Extended mount tracking beyond `AbstractHorse` (`Horse`, `Camel`, `CamelHusk`, `Llama`, `Donkey`, `Mule`) to audit `Nautilus`, `ZombieNautilus`, and `HappyGhast` mounting, dismounting, inventory access, taming/ownership, saddles, harnesses, and Nautilus armor.
    [+] Modern Entity Bucket Logging (`EntityBucketListener` -> `PLAYER_BUCKET_FILL`): Added `PlayerBucketEntityEvent` support on modern servers for scooping entities into buckets, including 26.2+ `SULFUR_CUBE_BUCKET`, `AXOLOTL_BUCKET`, `TADPOLE_BUCKET`, and fish buckets.
    [+] 22 Pre-Packaged Crowdin Languages: Added automatic extraction and language-code normalization across Spigot, BungeeCord, and Velocity for 11 new community translations (`da_DK`, `eu_ES`, `fa_IR`, `lt_LT`, `nl_NL`, `pt_PT`, `ro_RO`, `sv_SE`, `tr_TR`, `vi_VN`, `zh_TW`).

Fixes
    [+] Fixed Velocity 4.x (Adventure 5.0+ / 5.2.0) `NoSuchMethodError` crash in `/loggerproxy` commands by migrating `CommandSource#sendMessage` calls away from the removed `Identity.nil()` overload while preserving Velocity 3.x backward compatibility.
    [+] Fixed `FriendlyEnchants` failing to resolve human-readable names for renamed modern enchantments (`sharpness`, `protection`, `efficiency`, `unbreaking`, `fortune`, `power`, `infinity`, `luck_of_the_sea`, `lunge`, etc.) on Paper 1.21+ and 26.4+, and added clean Title-Case formatting for custom data-pack enchantments.
    [+] Improved `VersionUtil` and `Logger.isSupportedVersion` to parse Paper 26.4+ build version strings (`26.4.build.x-alpha`, `26.4.1`, and future `27.x+` drops) reliably.

Changes
    [+] Expanded `DeathListener` damage-cause descriptions for 26.4 "Deep Freeze" and modern combat/environmental deaths (`FREEZE` -> "Froze to Death", `FALLING_BLOCK` -> "Squashed by a Falling Block" for falling icicles/anvils, `SONIC_BOOM`, `CAMPFIRE`, `HOT_FLOOR`, `WITHER`, `VOID`, `THORNS`, `DRAGON_BREATH`, `WORLD_BORDER`, and more).
    [+] Enhanced `ContainerInteractionListener` to resolve entity container coordinates (e.g., `POPLAR_CHEST_BOAT`, chest minecarts) alongside block and `Shelf` tile states.
    [+] Upgraded `velocity-api` and `bungeecord-api` (`1.21-R0.4`) dependencies and migrated proxy Maven repositories from the retired `nexus.velocitypowered.com` endpoint to `repo.papermc.io`.

Web Panel (v1.0.7 — Owner & Client)
    [+] Added full log viewer queries (`logs.php`), schema repair (`data.php`), 1-click updater (`update.php`), log retention pruning (`admin.php`), and rich UI icons/detail cards (`app.js`) for `END_CRYSTAL`, `POTION`, `FISH`, `SPEAR_LUNGE`, and `RAID_TRIGGER` across both Owner and Client Web Panels.
    [+] Added automatic column-level `ALTER TABLE` schema evolution in `data.php` and `update.php` so previously created tables (such as legacy `player_fish` tables) acquire new columns automatically without manual SQL changes.

<-!------------------------------------------ v1.8.6 ------------------------------------------!->

Additions
    [+] Player Mace Smash Attack Logging (`PLAYER_MACE_SMASH`): Full multi-channel tracking (File, Database `player_mace_smash`, Discord Addon, and Web Panel) capturing victim, fall distance, and damage dealt on 1.21+ and 26.x servers.
    [+] Player Trial Vault Unlock Logging (`PLAYER_VAULT_UNLOCK`): Full multi-channel tracking (File, Database `player_vault_unlock`, Discord Addon, and Web Panel) capturing vault coordinates and dispensed loot items on 1.21+ and 26.x servers.
    [+] Added default configuration toggles in `config.yml` for `Mace-Smash`, `Vault-Unlock`, `Crafter-Craft`, `Sculk-Shrieker`, `Piglin-Barter`, and `Respawn-Anchor`, plus `Log-Player`, `Staff`, and `Player-Login` sections in `velocity-config.yml`.

Fixes
    [+] Fixed Discord Addon sending all server log events to a single Discord channel/webhook when only a subset of events were configured to use that channel. Unconfigured events (`CHANNEL_ID`) now stay strictly silent unless a global default channel is explicitly set.
    [+] Fixed Discord Addon ignoring per-event `Enable: false` / `Enabled: false` flags in `discord.yml`.
    [+] Fixed `TotemUseListener` (`PLAYER_TOTEM_OF_UNDYING`) failing to register on modern servers (1.13 through 26.3+) due to an inverted legacy version check in `EventManager`.
    [+] Fixed `WoodStripListener` (`PLAYER_WOOD_STRIP`) resetting horizontal log axis orientation and bypassing high-priority protection plugins by removing manual block mutation and listening at `MONITOR` priority.
    [+] Fixed `%logname%` placeholder not resolving in `WoodStripListener` file and Discord messages.
    [+] Fixed `%line1%`–`%line4%`, `%cause%`, `%oldX/Y/Z%`, `%newX/Y/Z%`, and `%renamed%` placeholders not resolving across all 10 non-English language files (`pt_BR`, `es_ES`, `fr_fr`, `de_DE`, `it_IT`, `ru_RU`, `zh_cn`, `ja_JP`, `ko_KR`, `ar` — including PR #75 by @httphypixelnet), and fixed `Discord.Player.Item-Enchant` key name in `en_US.yml`.
    [+] Fixed missing `TeleportListener` (`PLAYER_TELEPORT`) and `LevelListener` (`PLAYER_LEVEL`) registration in Spigot `EventManager`.
    [+] Fixed `ItemPickupListener` and `CreativeItemListener` conditional registration bug in `EventManager` where `Item-Pickup` registered unconditionally.
    [+] Fixed missing `player_portal_creation` table creation in `DatabaseManager` on fresh database setups, and added missing columns (`bucket_x/y/z`, `original_content`/`modified_content`, `entity_x/y/z`, `block_before`/`block_after`/`block_x/y/z`) to `player_bucket_empty`, `player_bucket_fill`, `player_container_interaction`, `player_entity_death`, and `player_wood_strip` in `DatabaseManager` and `SchemaMigrator`.
    [+] Fixed `PLAYER_REGISTRATION` (`JoinListener`) passing `null` placeholders, added `Log-Player.Registration` to `config.yml`, added `PLAYER_COMMAND_WHITELISTED` to `DatabaseLoggerFactory`, and made `SculkShriekerLogger` parse `level` safely as an integer.
    [+] Added a full JUnit 5 + Mockito + SQLite automated test suite verifying 100% of `LogType` events, all 53 database tables, all 11 language files (2,244 templates), Discord Addon routing, and Web Panel SQL definitions.
    [+] Fixed Velocity `Data.java` config key resolution (`Delete-Old-Logs`, `RAM-Checker`, `Log-Player`), `/loggerproxy reload` state refresh, `Player-Switch` (`%from%` / `%to%`) template lookup, and missing file logging for `Player-Switch`, `Player-Kick`, `Manual-Log`, and `Staff` folders.
    [+] Fixed BungeeCord `PlayerSwitchListener` firing a false server-switch log on initial proxy join, respected `Player-Login.Player-IP` and `Staff.Enabled` config flags in `BaseListener`, and routed staff logs to the `Staff` file/Discord channels.
    [+] Fixed Spigot and BungeeCord startup banners always printing the `DEV Build` notice on release builds.

Web Panel (v1.0.6)
    [+] Added full support for `MACE_SMASH` (`player_mace_smash`) and `VAULT_UNLOCK` (`player_vault_unlock`) in the log viewer (`logs.php`), schema repair tool (`data.php`), and log retention pruner (`admin.php`).
    [+] Normalized BungeeCord & Velocity unified proxy tables (`player_events` and `server_events`) in `logs.php` so proxy logs populate category badge counts (`CHAT`, `COMMAND`, `JOIN`, `LEAVE`, `SERVER_SWITCH`, `KICK`, etc.) and filter accurately by category.
    [+] Fixed `player_horse_interaction` column query (`horse_owner_name` / `details`) in `logs.php` and added all 1.21+ and proxy tables to `data.php` schema repair.
    [+] Fixed HTTP 500 database error (`Unknown column 'l.discord_username'`) on fresh client installations by removing master-only Discord OAuth columns from client `data.php` and `login.php`.
    [+] Fixed external database password key resolution (`pass` vs `password`) in `test_db_connection.php` and `admin.php` log pruning.
    [+] Aligned `admin.php` log pruning table names with current schema (`player_anvil`, `player_item_enchant`, `player_gamemode`, `player_spawn_egg`, `player_advancement_unlock`, `player_creative_item`, `player_horse_interaction`, `server_whitelist`).
    [+] Cleaned up User Management table header alignment (`Type` column mismatch) and removed master-only UI cards/dropdowns from `logger-web-client/index.php`.

<-!------------------------------------------ v1.8.5 ------------------------------------------!->

Additions
    [+] Minecraft 26.3 ("Wilderness Bound") support and adapter loading for modern 26.x server builds.
    [+] Player Creative Item & Menu logging tracking material, amount, and NBT data.
    [+] Player Horse & Mount Interaction logging tracking ownership, mounting, and inventory access.
    [+] Proxy Dump Tool (/loggerproxy dump) for generating Bungee and Velocity Pastebin debug logs.
    [+] Added logging for stripping Poplar, Nether Stems, and Bamboo blocks.

Changes
    [+] Centralized multi-module architecture by merging duplicate config, language, and .env files into a single source of truth.
    [+] Velocity proxies now automatically heartbeat to keep Web Panel online/offline status in perfect sync.
    [+] Optimized database concurrency in SQLite to eliminate file lock exceptions (SQLITE_BUSY).
    [+] Overhauled Web Panel performance by eliminating redundant database table queries on every page load.
    [+] Modernized JVM reflection to prevent access warnings on newer Java 21 environments.

Fixes
    [+] Fixed Discord rate limiting by implementing a smart auto-retry system, eliminating HTTP 429 errors.
    [+] Fixed Discord multi-channel routing to ensure specific log events reach their dedicated webhooks.
    [+] Fixed Paper nag warnings by removing direct System.out.println console calls.
    [+] Fixed BungeeCord RejectedExecutionException crashes under heavy proxy load by rewriting the asynchronous logger.
    [+] Fixed missing language translations throwing errors by automatically falling back to default English keys and syncing.
    [+] Fixed a critical NullPointerException (dataSource is null) when the database fails to connect on boot, by gracefully disabling the logger.

Web Panel (v1.0.5)
    [+] Stack Upgrades: Fully migrated panel logic to PHP 8 and Vanilla JS for maximum backend efficiency.
    [+] Premium Dark Theme: Redesigned the entire UI with a modern, glassmorphism-inspired dark mode aesthetic and responsive utility classes.
    [+] Discord OAuth2 Integration: Added a complete OAuth2 login flow allowing users to securely link their Discord accounts; avatars and usernames are now seamlessly pulled into the dashboard.
    [+] Instant First-Paint & CDN Preconnecting: Added preconnect and dns-prefetch resource hints to prevent render-blocking.
    [+] Eliminated Redundant DDL Table Creation: Eliminated 6 DDL queries from running on every HTTP request by using an initialization lock check.
    [+] High-Speed Indexed License Verification: Refactored login to allow MySQL to hit the UNIQUE (license_key) index in O(1) time.
    [+] Non-Blocking PHP Session Locks: Added session_write_close() to release exclusive file locks so concurrent requests never deadlock.
    [+] Dashboard Statistics Caching & Query Optimization: Optimized data.php with single-pass table inspections and a 60-second persistent cache fallback.

<-!------------------------------------------ v1.8.4.1 ------------------------------------------!->

Fixes & Improvements
    [+] Spear LUNGE Enchantment & Korean Localization (#73):
        [+] Added vanilla `LUNGE` ("Lunge") enchantment support to `FriendlyEnchants` for spear weapons (Mounts of Mayhem).
        [+] Updated `ko_KR.yml` to align Korean terminology with official Minecraft localization (instant movement, enchanting spacing, spawn eggs, portals, and crafter).
    [+] Web Panel & Database Connection Documentation:
        [+] Documented MariaDB/MySQL Error 1130 fix ("Host ... is not allowed to connect") in Web Panel setup guide and FAQ.
    [+] Automatic Database Table Creation & Prefix Resolution:
        [+] Expanded `DatabaseManager` to auto-create all 40+ log tables on server startup, eliminating the need to manually sync or repair schema via the Web Panel.
        [+] Added dynamic table prefix resolution in `AbstractLogger` so all database loggers seamlessly respect `Table-Prefix` (e.g. `logger_` or custom prefixes).
        [+] Updated Web Panel dashboard (`data.php`) and log viewer (`logs.php`) to dynamically discover and count prefixed tables and refresh empty caches automatically.

<-!------------------------------------------ v1.8.4 ------------------------------------------!->

Fixes & Improvements
    [+] Server Whitelist Logging:
        [+] Added dedicated Server Whitelist logging (`SERVER_WHITELIST`, `Log-Server.Whitelist`) capturing `/whitelist add <player>`, `/whitelist remove <player>`, `/whitelist on`, `/whitelist off`, and `/whitelist reload` (including `/minecraft:whitelist ...` and console commands).
        [+] Multi-Channel Delivery: Logged directly to files (`logs/Server Whitelist/<date>.log`), Discord Addon (`Discord.Server-Side.Whitelist` channel/webhook with executor avatar and name in embeds), and database (`server_whitelist` table with auto-schema migration and index acceleration).
        [+] In-Game Inspector: Fully integrated into `/logger view SERVER_WHITELIST`.
        [+] Web Panel Integration: Added `server_whitelist` definition in `logs.php`.
        [+] Full Localization: Translated across all 11 bundled language files (`en_US`, `de_DE`, `fr_fr`, `es_ES`, `it_IT`, `pt_BR`, `ru_RU`, `zh_cn`, `ja_JP`, `ko_KR`, `ar`).
    [+] On-Demand File & Folder Generation:
        [+] Directories and `.log` files are now created strictly on-demand when an event actually occurs, eliminating empty folders and 0-byte log files on boot across Spigot, Paper, BungeeCord, and Velocity.
        [+] Completely halts file/folder generation when `Log-to-Files: false` (or `Files.Enabled: false` on Velocity) is configured.
        [+] Added null-safety checks in the retention cleaner (`deleteFiles()`) to prevent `NullPointerException` on uncreated folders.
    [+] Database Security & Driver Hardening:
        [+] Upgraded `org.postgresql:postgresql` to `42.7.13` (resolves SCRAM auth CPU exhaustion DoS - CVE-2026-42198 / Dependabot #23).
        [+] Upgraded `org.mariadb.jdbc:mariadb-java-client` to `3.3.5` (resolves CVE-2026-55856, CVE-2026-55857, CVE-2026-55858 / PR #72).
        [+] Migrated `mysql:mysql-connector-java` to modern `com.mysql:mysql-connector-j` `8.2.0` (resolves CVE-2023-22102).
    [+] Proxy Placeholder & Event Fixes (Velocity & BungeeCord):
        [+] Fixed placeholder evaluation order so `%server%` accurately reflects the connected backend server (e.g. lobby, survival) instead of falling back to the proxy name (#47).
        [+] Added `%proxy%` across file logs and Discord messages to explicitly reference the proxy network name.
        [+] Safe optional server extraction (`player.getCurrentServer().map(...)`) on Velocity `OnLogin`.
    [+] Discord Addon & Staff Segregation:
        [+] Implemented `logger.exempt.discord` (`loggerproxy.exempt.discord`) to exempt designated players from Discord alerts while keeping local/database logs intact.
        [+] Centralized `logger.exempt` at the entry point of `LoggerManager` and proxy managers.
        [+] Prevented fallback from `STAFF` notifications to public player channels when a dedicated staff channel is omitted.
        [+] Canonical `discord.yml` is now situated inside `plugins/Logger/` (`plugins/LoggerBungee/` on BungeeCord) with automatic migration from `plugins/LoggerDiscordAddon/`.
        [+] Added optional custom `Title` configuration per Discord channel/webhook route.
    [+] Performance & Stability:
        [+] Guarded against null enchantments, item stacks, and tables in `ItemEnchantListener` (#68). Added support for 1.21+ vanilla enchantments (Density, Breach, Wind Burst) and custom enchantments.
        [+] Removed all 15 unused and duplicate import statements across all 189 source files.
        [+] Added universal `server_status` schema with live status detection cards for Logger Core and Discord Addon on the Web Panel.
        [+] Added 26-page documentation overhaul in `docs/` with `.gitbook.yaml` for instant GitBook Git Sync.

<-!------------------------------------------ v1.8.3 ------------------------------------------!->

Fixes & Improvements
    [+] Full Folia Native Support (PaperMC Folia Engine):
        [+] Added `folia-supported: true` to plugin descriptors for both Logger and LoggerDiscordAddon.
        [+] Implemented universal `SchedulerAdapter` with runtime Folia environment detection (RegionizedServer).
        [+] Rerouted all async tasks to Folia native AsyncScheduler (runNow, runAtFixedRate, cancelTasks).
        [+] Rerouted all server-side timed tasks (Server Start delay, RAM/TPS/Player Count monitors, File retention cleanup, SpawnEgg pending cleaner) to Folia GlobalRegionScheduler.
        [+] Completely eliminated UnsupportedOperationException (Bukkit scheduler disabled) on Folia while maintaining 100% backward compatibility with Spigot/Paper/Purpur.
        [+] Replaced BukkitRunnable in server performance monitors with thread-safe Runnable implementations.
    [+] Discord Addon Routing Engine Overhaul:
        [+] Completely eliminated the fallback bug (getFirstChannel / getFirstWebhook) that dumped unassigned or unconfigured events (such as Command Blocks with 'CHANNEL_ID') into the first active channel (e.g. PlayerChat).
        [+] Added a canonical, case-insensitive channel resolution engine supporting 100% of event names across Spigot, Paper, BungeeCord, and Velocity.
        [+] Fixed DiscordChannels.java enum paths to accurately reflect discord.yml keys (e.g. Block-Place, Chest-Interaction, etc.).
        [+] Unconfigured events with placeholder channel IDs ('CHANNEL_ID', '0', empty) are now strictly and silently ignored.
    [+] Clean Discord Visuals & Formatting:
        [+] Dynamic readable embed titles (e.g. 'Player Chat', 'Command Block', 'Server Start', 'Block Place') replacing the generic 'Server Notification'.
        [+] Automatic stripping of Minecraft color codes (§, &) and hex color markers from all messages dispatched to Discord.
        [+] Player avatar embeds with Minotar thumbnail and author integration.
    [+] Discord Webhook & Embed Parity:
        [+] Added full Embed support in Webhook mode with author avatars, customizable hex colors, footers, and timestamps.
        [+] Robust JSON escaping for Webhooks to prevent HTTP 400 Bad Request errors on control characters.
    [+] Discord Safety & Truncation:
        [+] Safe message truncation enforcing Discord's 2,000-character content limit and 4,096-character embed description limit to prevent JDA / Discord API exceptions on large commands or NBT payloads.
    [+] Multi-Platform Release Distribution:
        [+] All binaries bumped to v1.8.3 across Spigot, Paper, BungeeCord, Velocity, and Discord Addon.

<-!------------------------------------------ v1.8.2 ------------------------------------------!->

Additions
    [+] Universal 3-in-1 Multi-Platform Single JAR:
        [+] A single downloadable JAR (Logger-1.8.2.jar) that boots natively on Spigot, Paper, Purpur, BungeeCord, Waterfall, FlameCord, and Velocity 3.x+
        [+] Multi-descriptor bundle containing plugin.yml, bungee.yml, and velocity-plugin.json
        [+] Platform-isolated config extraction (bungee-config.yml, velocity-config.yml) to prevent template collision
    [+] 11 Pre-Packaged Official Languages across Spigot, BungeeCord, and Velocity:
        [+] English (en_US), Spanish (es_ES), German (de_DE), French (fr_FR), Italian (it_IT), Portuguese (pt_BR), Russian (ru_RU), Chinese (zh_CN), Japanese (ja_JP), Korean (ko_KR), Arabic (ar_SA)
        [+] Non-destructive YAML Auto-Sync that safely injects missing translation keys on boot/reload without overwriting customizations
    [+] Modern 1.21+ Event Trackers:
        [+] Crafter Auto-Crafting listener (Crafter-Craft) recording recipe input grid and output items
        [+] Mace Smash Attacks & falling impact damage calculations
        [+] Trial Chamber Vaults and Ominous Spawner interactions
        [+] Sculk Shrieker activations and darkness warning logs
        [+] Villager Trading & Piglin Bartering economy transactions
        [+] Totem of Undying triggers & Respawn Anchor charges/explosions
    [+] Universal Lossless Database Auto-Evolution & Retention (SchemaMigrator):
        [+] Automatic startup detection and migration of legacy v1.6/v1.7 PascalCase tables to standard snake_case with 0% data loss
        [+] Automated non-destructive column injection (is_staff, server_name, world_name, coordinates) on legacy databases
        [+] Automatic composite index builder on (date) and (player_name) across all tables for instant query response times
        [+] Cross-engine unified schemas for SQLite (AUTOINCREMENT) and MySQL/MariaDB (AUTO_INCREMENT)
        [+] Automatic retention cleanup (purgeOldLogs via Data-Deletion) executed on startup and reload
        [+] Native multi-DBMS support for MySQL, MariaDB, PostgreSQL, and SQLite
    [+] Unified Proxy Administrative Commands:
        [+] /loggerproxy reload (Alias: /lgp reload) - Hot-reloads configuration, Discord bot, and re-pools database connections
        [+] /loggerproxy manual <message...> (Alias: /lgp manual) - Logs custom administrative entries across Files, Discord, and Database
        [+] /loggerproxy discord - Displays official support server invite
    [+] Guaranteed Discord Stop Delivery & Hot Reload:
        [+] Synchronous JDA .complete() and Webhook dispatch buffer guaranteeing Server-Side.Stop events are delivered before server shutdown
        [+] Dynamic Discord hot-reloading on /logger reload and /loggerproxy reload without requiring proxy/server restarts
    [+] Real-Time Web Control Panel & Analytics Suite (Optional Addon):
        [+] Real-time Live Stream log feed with sub-second polling and session discovery caching
        [+] Multi-filter interactive search across 35+ event types, player UUIDs, dates, and staff tags
        [+] 1-Click Database Schema Alignment & Self-Repair tool
        [+] CSV and JSON log export utilities
        [+] Live server telemetry dashboard (TPS, RAM, Online Players)

Fixes
    [!] Fixed Server-Side.Stop Discord delivery by enforcing synchronous dispatch and graceful 3-second connection draining
    [!] Fixed proxy language synchronization console spam by isolating proxy fallback paths from Spigot templates
    [!] Fixed SnakeYAML 2.x SafeConstructor tag mismatch (ConstructorException) on Velocity 3.4.0+
    [!] Fixed Google Guice SLF4J injection failure on Velocity when loading LoggerDiscordAddon
    [!] Fixed ClassCastException when 1.21 Wind Charges or non-TNT entities explode on modern Paper servers (PrimeTNTListener)
    [!] Fixed NoClassDefFoundError: org/bukkit/plugin/java/JavaPlugin on BungeeCord proxies by providing native bungee.yml descriptor
    [!] Fixed SLF4J binding warnings and Paper nag alerts by bundling slf4j-jdk14 for clean Java Logging integration
    [!] Fixed ItemEnchantEvent null-pointer exceptions with custom or unmapped enchantments (#68)
    [!] Fixed Velocity player login placeholder resolution for %server% / %Server% (#47)
    [!] Fixed database schema incompatibility and crashes when upgrading from previous Logger versions
    [!] Fixed prepared statement SQL errors when searching non-existent tables in /logger view
    [!] Fixed HikariCP connection pool thread leaks on server stop and /logger reload
    [!] Fixed missing translation key crashes with automatic fallback to default English (en_US.yml)
    [!] Fixed SQLite concurrent write lockups with asynchronous worker batching
    [!] Fixed Java 21 JVM reflection & module encapsulation warnings on modern Paper/Purpur builds

Changes
    [*] Standardized permissions matrix across Spigot (logger.*), BungeeCord (loggerproxy.* / logger.*), and Velocity (loggerproxy.*)
    [*] Upgraded HikariCP connection pooling and asynchronous worker batching for zero TPS impact
    [*] Created composite database indexes on (date) and (player_name) across all tables for instant search speeds
    [*] Overhauled config and message auto-reloading routines
    [*] Deep codebase cleanup: removed 119 MB legacy monolith directory (old/), eliminated dead classes (DiscordConfig, LanguageManager, DiscordFile), and purged unused test directories

<-!------------------------------------------ v1.8.1 ------------------------------------------!->

Additions
    [+] Plugin Prefix
    [+] 1.7 server versions enums
    [+] 1.19.2 / 1.19.3 / 1.20.1/2...6 Support
    [+] Latest BungeeCord & Velocity APIs Support
    [+] Sign Change Checker
    [+] SuperiorSkyblock Chat Checker

Fixes
    [!] Plugin not starting up correctly
    [!] The null value of a player's IP on database ( even when enabled in config )
    [!] Vault Checker Issue which causes a high TPS loss
    [!] Entity Death not working correctly
    [!] Reload command not reloading from the config
    [!] Commands not working in console
    [!] LiteBans table not auto deleting on Velocity instance
    [!] Toggle Commands are no longer case sensitive
    [!] Chest Interaction errors when run on 1.8.8 servers & being run with other plugins
    [!] Discord not working properly
    [!] Corrected the exact location of sign placement
    [!] Discord warnings showing on console when used
    [!] Anvil logging when player doesn't have enough XP
    [!] Plugin logo not showing with colors on most of terminals
    [!] Player Skin not showing on discord message embed
    [!] POM files for development

Changes
    [*] Remade permissions which will log OP and NOT OP players until they're permitted with the exempt permission
    [*] Inventory Restore Menu Title names to eliminate conflicts between other plugins
    [*] Minor messages changes
    [*] Minor Velocity & Bungee Code improvements

<-!------------------------------------------ v1.8.0 ------------------------------------------!->

Additions
    [+] Spy Feature toggle command in-game
    [+] Player Inventory Backup on Player Death
    [+] LiteBans & AdvancedBans Support ( spigot only )
    [+] Chest Interaction Checker
    [+] TNT Explosion Checker
    [+] Config Auto-Updater
    [+] Discord Auto-Updater
    [+] PlaceHolderAPI Plugin Support
    [+] StripLog for 1.13+ Servers
    [+] Added 1.19 Support
    [+] Dump command ( spigot only )
    [+] Discord Command
    [+] Command Blocks Checker
    [+] Chinese Traditional & Dutch Languages (Thanks to our Translation Team)
    [+] Geyser & FloodGate Partial-Support ( spigot only )

Fixes
    [!] Separated Command Blocks from Console Commands as they count the same
    [!] Discord Status starting even if disabled in discord config
    [!] RAM not being logged on BungeeCord & Velocity
    [!] Some languages were not being logged into databases
    [!] An issue that prevented the shutdown of the databases correctly on Server Stop
    [!] Error Spam on a rare occasion when a set of String contains the symbol '$'
    [!] Some typos in translated files

Changes
    [*] Databases Structure ( No user interaction is required, the plugin will take care of it )
    [*] OP now gets logged by default
    [*] Vault Checker has been increased to 6000 in the config by default
    [*] Vault Checker will no longer Log in if no one is online
    [*] Commands handling improvements
    [*] Huge improvement to the external database logging

<-!------------------------------------------ v1.7.5 [ DEV ] ------------------------------------------!->

Additions
    [+] Player Registration
    [+] Arabic, French and Chinese Simplified Languages

Fixes
    [!] Databases Logs not logging actions in the same second
    [!] Console Blocking being disabled when Console Logging is disabled
    [!] MariaDB not Connecting
    [!] TPS going down to 0.2165432 (Hopefully it's fixed)
    [!] Velocity Litebans table
    [!] loggerproxy.discord.exempt for Proxies and Velocity

Changes
    [*] Databases Structure
    [*] Messages & Discord Files structure for the future upcoming update

<-!------------------------------------------ v1.7.4 [ DEV ] ------------------------------------------!->

Additions
    [+] 1.18.2 Support
    [+] Player levels on Player Death Checker
    [+] Messages Folder added to Bukkit Instance for messages files to be added in the upcoming releases

Fixes
    [!] Craft Checker & Book Editing Permission checking whilst logging to External Databases
    [!] Enchanting logger.exempt not working properly
    [!] Block Break logging to file
    [!] Block Place logging to file
    [!] AuthMe-Wrong-Password Checker not logging to SQLite
    [!] AuthMe-Wrong-Password Checker not logging to Discord
    [!] AFK Checker not logging to Discord
    [!] Server-Reload Checker discord exempt feature not working
    [!] External Databases Tables Deletion not working properly
    [!] External not working correctly on Proxy
    [!] External Databases not working on Velocity
    [!] loggerproxy.reload not working on Velocity

Recoded most of the plugin and improved Databases queries and it's performance in general!

<-!------------------------------------------ v1.7.3 [ DEV ] ------------------------------------------!->

Additions
    [+] MariaDB to Proxy ( BungeeCord, FlameCord, WaterFall, etc... ) & Velocity Instances
    [+] Vault Checker - Checks for online player's balance changes
Fixes
    [!] Player-Chat / Commands / Sign any checker that requires player's input and ends with back-slash \ causes errors and not being logged
    [!] LiteBans logging only from the console
Changes
    [*] Added enchantment level %enchlevel% to the Enchant Checker and updated its Databases Tables

<-!------------------------------------------ v1.7.2 [ DEV ] ------------------------------------------!->

Additions
    [+] Player Crafting Checker
    [+] Update Checker Disabler
    [+] LiteBans Integration for only Proxies
    [+] New permission logger.spy.bypass - Allows seeing logger.staff commands
Fixes
    [!] Update Notification appears even if logger.update permission is revoked
    [!] MySQL Connection error spam on Proxies
    [!] Player Sign Text not being logged in SQLite
    [!] Error Spam when Discord Bot Token is left empty or Invalid & Discord Channel ID when left empty or invalid
Changes
    [*] Discord Status Activity Syntax Checker on Server Start
    [*] Item Pickup Checker will now check for everything
    [*] %time% placeholder will now display [ yyyy-MM-dd HH:mm:ss ] instead just [ HH:mm:ss ] Files and Discord Logging Features
    [*] Granting logger.staff.log will auto revoke the logger.exempt for them
Removed
    [-] Player Death Item Used by the Killer - Due to not being compatible across all versions

                                                    Extra
                                        Any Contributions are Welcomed!

<-!------------------------------------------ v1.7.1 ------------------------------------------!->

Additions
    [+] Plugin Wiki
    [+] Velocity Support that includes
        [+] Player Side
        [+] Player Chat
        [+] Player Commands
        [+] Player Login
        [+] Player Leave
        [+] Server Side
        [+] Server Start
        [+] Server Stop
        [+] Console Commands
        [+] RAM
        [+] Discord Integration
    [+] SQLite for BungeeCord
    [+] Console Blacklist Commands for Bukkit
    [+] Discord Activity Status for all instances
    [+] Time Stamp in discord logs
    [+] AuthMe Wrong Password Checker
    [+] Game Mode Checker
    [+] Bukkit Fill Checker
    [+] Anvil Spy
    [+] Text Sign Spy
    [+] Book Editing Spy
    [+] New Update Checker

Fixes
    [!] Player Leave console error [ Proxy only ] - This occurs when the targeted server is offline or unreachable
    [!] Startup Errors when messages field is empty
    [!] Messages and Discord files comment glitching out
    [!] MySQL Errors on server startup when credentials are wrong

Changes
    [*] Remade the BungeeCord Database table names
    [*] Removed emojis from messages.yml as it causes servers > 1.12 to crash / plugin not working
    [*] Players IP has been turned off by default in the config
    [*] Completely changed Config, Messages, and Discord files syntax
    [*] Enchantments names are more detailed
    [*] Players can no longer execute the plugin's command without the correct permission
