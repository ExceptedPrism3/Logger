# Logger
### High-Performance Asynchronous Minecraft Server & Proxy Auditing Suite

[![Version](https://img.shields.io/badge/Version-1.8.7-brightgreen)](https://github.com/ExceptedPrism3/Logger/releases)
![Java](https://img.shields.io/badge/Java-8%20|%2017%20|%2021%20|%2025-orange)
![Minecraft](https://img.shields.io/badge/Minecraft-1.8%20--%2026.4.1+-green)
![Folia](https://img.shields.io/badge/Folia-Supported-00D26A?logo=papermc&logoColor=white)
![Velocity](https://img.shields.io/badge/Velocity-3.x%20|%204.x+-blue)
![BungeeCord](https://img.shields.io/badge/BungeeCord-Supported-yellow)
![Build](https://img.shields.io/badge/Build-Maven-purple)

[![Discord](https://img.shields.io/badge/Discord-Join%20Community-5865F2?logo=discord&logoColor=white)](https://discord.gg/MfR5mcpVfX)
[![Docs](https://img.shields.io/badge/Docs-GitBook-3884FF?logo=gitbook&logoColor=white)](https://prism3.gitbook.io/logger/)
[![Crowdin](https://badges.crowdin.net/logger/localized.svg)](https://crowdin.com/project/logger)
[![SpigotMC](https://img.shields.io/badge/SpigotMC-Resource-ed8106?logo=spigotmc&logoColor=white)](https://www.spigotmc.org/resources/logger.82729/)
[![Donate](https://img.shields.io/badge/Donate-PayPal-00457C?logo=paypal&logoColor=white)](https://paypal.me/carpour)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](https://www.gnu.org/licenses/gpl-3.0.html)

**Logger** is a modular, high-throughput logging and server auditing suite designed for Spigot, Paper, Purpur, BungeeCord, Waterfall, FlameCord, and Velocity networks.

Packaged as a **Universal 3-in-1 Multi-Platform JAR**, a single file (`Logger-1.8.7.jar`) runs natively on any backend Minecraft server or proxy network without separate builds or dependencies.

All logging operations are executed asynchronously off the main server thread using HikariCP connection pooling, ensuring 0.00 TPS impact even on high-capacity servers.

---

## 🎬 Official Showcase Trailer

[![Watch the Logger v1.8.7 & Web Control Panel Trailer](docs/.gitbook/assets/logger-promo-poster.png)](https://github.com/ExceptedPrism3/Logger/raw/main/docs/.gitbook/assets/logger-promo-trailer.mp4)

> Click the preview above to watch the **32-second 1080p 60fps launch trailer** covering the Universal 3-in-1 JAR, 58+ audited events, live Discord embeds, and the optional self-hosted Web Control Panel. *(Prefer the direct link? [Play / Download MP4](https://github.com/ExceptedPrism3/Logger/raw/main/docs/.gitbook/assets/logger-promo-trailer.mp4))*

---

## ⚡ Features

### 🌐 Universal 3-in-1 Single JAR
* **Universal Multi-Platform**: Drop `Logger-1.8.7.jar` into Spigot, Paper, Purpur, Folia, BungeeCord, Waterfall, FlameCord, or Velocity 3.x / 4.x+, each platform automatically detects its native plugin descriptor (`plugin.yml`, `bungee.yml`, `velocity-plugin.json`).
* **Isolated Configurations**: Dedicated configuration and message files are extracted per platform without namespace collisions or config pollution.

### 🎮 Player Auditing (40+ Event Types)
* **Chat & Commands**: Public chat, private whispers, command blocks, and executed commands with whitelist/blacklist filtering.
* **Signs & Books**: Sign placements, live sign text edits, and Book & Quill contents.
* **Inventories & Containers**: Chests, Barrels, Hoppers, Furnaces, Wooden Shelves, and Anvil item renaming.
* **Creative & NBT**: Creative menu item spawns with full NBT, lore, and custom gear capture.
* **Mount Auditing**: Horse, Llama, Camel, Camel Husk, Nautilus, Zombie Nautilus, and Happy Ghast interactions including ownership tracking, saddles/harnesses, armor, and inventory access.
* **Combat, Explosives & Potions**: PvP kills, End Crystal placements/detonations, Nether/End bed explosions, potion brewing/drinking/splashing, Spear Lunge bursts & kills, Mace smash attacks, death locations, modern 26.4 "Deep Freeze" causes, and full inventory backups.
* **Fishing & Raids**: Fishing loot & Enchanted Book treasure catches (`Player-Fish`) and Pillager Raid triggers (`Raid-Trigger`) with Omen levels and wave counts.
* **Proxy Events**: Player connect/disconnect, server switching, kicks with reasons, and command interception across Velocity 3.x/4.x and BungeeCord 26.x.
* **1.21+ & 26.x Mechanics**: Crafter auto-crafting (`Crafter-Craft`), Mace smash attacks, Spear Lunge (`Spear-Lunge`), Trial Chamber Vaults, Sculk Shriekers, Sulfur Cube & entity buckets, Poplar wood stripping, Villager Trades, and Piglin Bartering.
* **Staff Tracking**: Separate logs and permission tags for staff activity (`logger.staff.log` / `loggerproxy.staff.log`).

### 🖥️ Server Performance & Telemetry
* **Hardware & Tick Monitoring**: Real-time TPS drops and high RAM usage threshold alerts.
* **Server Lifecycle**: Server start, stop, reload, console commands, and RCON executions.
* **Manual Auditing**: On-the-fly custom admin logs via `/logger manual <msg>` or `/loggerproxy manual <msg>`.
* **Player Peaks**: Online player count milestone tracking.

### 🗄️ Database Auto-Evolution
* **Supported Storage**: **MySQL**, **MariaDB**, **PostgreSQL**, and **SQLite** (with Write-Ahead Logging & non-blocking concurrency).
* **Automatic Migration**: Upgrading from older Logger versions automatically converts legacy table names to modern snake_case and appends missing columns with **0% data loss**.
* **Automatic Retention Purging**: Configurable `Data-Deletion` automatically purges old logs beyond the retention period upon startup and reload.
* **Performance Indexes**: Automatically creates optimized composite indexes on `(date)` and `(player_name)` across all tables.

### 💬 Multilingual Messages & PlaceholderAPI
* **22 Pre-Packaged Languages**: English (`en_US`), Spanish (`es_ES`), German (`de_DE`), French (`fr_FR`), Italian (`it_IT`), Brazilian & European Portuguese (`pt_BR`, `pt_PT`), Russian (`ru_RU`), Simplified & Traditional Chinese (`zh_CN`, `zh_TW`), Japanese (`ja_JP`), Korean (`ko_KR`), Arabic (`ar_SA`), Dutch (`nl_NL`), Danish (`da_DK`), Basque (`eu_ES`), Persian (`fa_IR`), Lithuanian (`lt_LT`), Romanian (`ro_RO`), Swedish (`sv_SE`), Turkish (`tr_TR`), and Vietnamese (`vi_VN`).
* **Auto-Extraction & Safe Sync**: Missing translation keys are automatically synchronized on startup and reload without overwriting existing customizations.
* **PlaceholderAPI Support**: Full expansion placeholder support across all in-game messages, chat prefixes, and Discord alerts.

### 🤖 Discord Integration (Addon)
* **Dual Operating Modes**: Support for custom JDA Discord Bot tokens (with player skin avatars and rich embeds) or standalone Discord Webhooks.
* **Dynamic Reload**: `/logger reload` and `/loggerproxy reload` immediately reconnect and update Discord channel mappings on the fly without server restarts.
* **Guaranteed Stop Logging**: Synchronous stop dispatching and graceful connection draining guarantee `Server-Side.Stop` events are delivered before shutdown.

### 🌐 Web Control Panel (Optional Addon)
* **Live Streaming Feed**: Real-time browser stream for server logs with sub-second polling.
* **Search & Filter**: Multi-criteria search across event categories, player UUIDs, dates, and staff tags.
* **Database Maintenance**: 1-Click database schema sync and self-repair tool.
* **Export**: Direct export of log tables to CSV and JSON formats.

> 🌟 **Test the Live Demo!**  
> Experience the Web Panel in action before you buy.  
> 🔗 **Live Demo:** [https://prism3.me/logger/](https://prism3.me/logger/)  
> 🔑 **Demo License Key:** `ABCDEFGHIJKLMNOP`  

> 💼 **Interested in the Web Control Panel?**  
> If you want to purchase a license or obtain the source code, open a ticket on our [Discord Server](https://discord.gg/MfR5mcpVfX).

---

## 🧩 Project Modules

| Module | Description |
|---|---|
| **`logger-core`** | Central HikariCP database engine, async queue workers, schema migrator, and shared models. |
| **`logger-spigot`** | Bukkit & Spigot event listeners, config managers, and command executors. |
| **`logger-v1_21`** | Dynamic NMS/Bukkit adapter for modern 1.21+ & 26.x+ mechanics (Crafter, Mace, Vaults, Sculk, Entity Buckets). |
| **`logger-paper`** | Universal multi-platform shaded release artifact for Spigot, Paper, Purpur, Folia, Bungee, and Velocity. |
| **`logger-velocity`** | Velocity 3.x & 4.x+ proxy implementation and event hooks. |
| **`logger-bungee`** | BungeeCord, Waterfall, and FlameCord proxy implementation. |
| **`logger-discord-addon`** | Standalone multi-platform Discord integration bridge (Spigot, BungeeCord, Velocity). |
| **`logger-web-panel`** | Dedicated web dashboard and real-time log analytics interface. |

---

## ⌨️ Commands & Permissions

### Server Commands (Spigot / Paper / Purpur)
```
/logger view <type|player> [<page>] - In-game interactive log browser with clickable pagination
/logger reload                       - Reloads configurations, messages, and database pools
/logger manual <message...>          - Logs custom server/admin messages
/logger dump                         - Generates a secure online diagnostic dump for support
/logger support                      - Quick links to documentation and Discord
```

### Proxy Commands (Velocity / BungeeCord / Waterfall)
```
/loggerproxy reload          - Reloads proxy configuration, Discord bot, and database pools
/loggerproxy manual <msg...> - Records a custom administrative log across files, Discord, and DB
/loggerproxy dump            - Generates an online diagnostic Pastebin dump for proxy support
/loggerproxy discord         - Displays Discord support server link
(Alias: /lgp)
```

### Permissions Matrix

| Permission | Platform | Description | Default |
|:---|:---|:---|:---|
| `logger.admin` | Spigot / Bungee | Full administrative access to commands and views | OP |
| `logger.view` | Spigot | Permission to use `/logger view` | OP |
| `logger.reload` | Spigot | Permission to reload configurations | OP |
| `logger.staff` | Spigot | Marks player as staff member | OP |
| `logger.staff.log` | Spigot | Logs player events into dedicated Staff records | OP |
| `logger.exempt` | Spigot / Bungee | Excludes player from being logged | False |
| `logger.exempt.discord` | Spigot | Excludes player from Discord broadcasts | False |
| `loggerproxy.admin` | Bungee / Velocity | Full proxy administrative access | OP / Superuser |
| `loggerproxy.reload` | Bungee / Velocity | Allows `/loggerproxy reload` and `/loggerproxy manual` | OP / Superuser |
| `loggerproxy.staff.log` | Bungee / Velocity | Logs player into proxy Staff records | OP / Superuser |
| `loggerproxy.exempt` | Bungee / Velocity | Excludes player from proxy logs | False |

---

## 🏗️ Building from Source

### Requirements
* **Java 21 JDK**
* **Apache Maven 3.8+**

```bash
# Clone the repository
git clone https://github.com/ExceptedPrism3/Logger.git
cd Logger

# Build all modules and Universal JARs
mvn clean package -DskipTests
```

The compiled release artifacts will be placed in `releases/`:
* `releases/Logger-1.8.7.jar` *(Universal JAR for Spigot, Paper, Purpur, Folia, BungeeCord, and Velocity)*
* `releases/LoggerDiscordAddon-1.8.7.jar` *(Universal Discord Addon for Spigot, BungeeCord, and Velocity)*

---

## ☕ Support the Project

If you find **Logger** helpful for your server or network and want to support its ongoing development, consider buying me a coffee! Any donation is greatly appreciated:

[![Donate with PayPal](https://img.shields.io/badge/Donate-PayPal-00457C?style=for-the-badge&logo=paypal&logoColor=white)](https://paypal.me/carpour)  
👉 **[paypal.me/carpour](https://paypal.me/carpour)**

---

## 💬 Community & Support

* **SpigotMC Resource**: [spigotmc.org/resources/logger.82729](https://www.spigotmc.org/resources/logger.82729/)
* **Official Documentation**: [prism3.gitbook.io/logger](https://prism3.gitbook.io/logger/)
* **Discord Community**: [discord.gg/MfR5mcpVfX](https://discord.gg/MfR5mcpVfX)
* **Donate / Buy Me a Coffee**: [paypal.me/carpour](https://paypal.me/carpour)

---

Developed with ❤️ by **Prism3**
