<!-- 作者：mryt233；英文翻译，原文：mryt233。 -->
<!-- mryt233 改（2026-12-03）：按 0.4.1-beta 六版本十二包同步发布口径更新英文安装说明，补齐 1.16.5（Java 8+）与联机版本要求。 -->
# Downloads, Installation & Feedback

## Supported versions {#versions}

The latest release **0.4.1-beta** simultaneously supports **6 Minecraft version lines (12 packages): 1.21.1, 1.20.1, 1.16.5, 26.1.x, 26.2, and 26.3**. Except for `1.16.5 Forge` (which uses flat dual-mod declarations inside one JAR, including `orient_framework 0.2.2`), all other 11 JARs **bundle `orient_framework 0.2.2`** — no separate framework download is needed; just drop the matching single JAR into `mods`:

| Minecraft | Loader | Java | Also required |
| --- | --- | --- | --- |
| **1.21.1** | **Fabric** (used in this guide, **0.4.1-beta**) | 21 or newer | Fabric Loader 0.15.11+, matching **Fabric API** (lowest tested 0.101.2+1.21.1 / 0.116.14+1.21.1) |
| **1.21.1** | **NeoForge** (**0.4.1-beta**) | 21 or newer | NeoForge 21.1.186 or newer |
| **1.20.1** | **Fabric** (**0.4.1-beta**) | 17 or newer | Fabric Loader 0.14.21+, **Fabric API** 0.89.0+ for 1.20.1 (tested with 0.89.0 and 0.92.12) |
| **1.20.1** | **Forge** (**0.4.1-beta**) | 17 or newer | Forge 47.0.0+ (47.0.0 dedicated server; 47.4.28 on both sides) |
| **1.16.5** | **Fabric** (**0.4.1-beta**) | 8 or newer | Fabric Loader 0.20.1+, matching **Fabric API** 0.42.0+1.16+ |
| **1.16.5** | **Forge** (**0.4.1-beta**) | 8 or newer | Forge 36.2.42+ (flat dual-mod declarations inside one JAR, including `orient_framework 0.2.2`) |
| **26.1 / 26.1.1 / 26.1.2** | **Fabric** (**0.4.1-beta**) | 25 or newer | Fabric Loader 0.19.5+ and **Fabric API** 0.145.0+ for your 26.1.x patch |
| **26.1.2** | **NeoForge** (**0.4.1-beta**, 26.1.2 only) | 25 or newer | NeoForge 26.1.2.71 or newer |
| **26.2** | **Fabric / NeoForge** (**0.4.1-beta**) | 25 or newer | Fabric Loader 0.19.5+ and **Fabric API** 0.152.0+ for 26.2, or NeoForge 26.2.0.57+ |
| **26.3** | **Fabric / NeoForge** (**0.4.1-beta**) | 25 or newer | Fabric Loader 0.19.5+ and **Fabric API** 0.160.3+ for 26.3, or NeoForge 26.3.0.76+ |

:::tip
**This guide demonstrates 1.21.1 Fabric.** Core gameplay, cutting board knife storage, bare-hand scalding, prep rack capacity policies, shared ingredient tags, wild plant toggles, compatibility hooks, crafting, minigames, swappable tables/racks, config options, and open registration stay synchronized across all six version lines in `0.4.1-beta`. Because vanilla **1.16.5** has no copper, `1.16.5` omits copper hotpots and the 40 legacy preset tables (retaining iron hotpots, the 2 universal swappable hotpot tables, and the tailored trilingual guide). Other vanilla-layer differences are listed under [Differences between versions](#ports) below.
:::

- **Automatic world & config compatibility**:
  - Upgrading from `0.2.2-alpha`–`0.4.0-beta` to `0.4.1-beta` automatically cleans up retired plain water (`water`) left in older Open Wooden Vats so it no longer blocks Soymilk Buckets or Stone Mill auto-pouring (preserving existing soymilk, Wooden Press Lids, finished tofu, and unknown extra data); placed floor and desktop prep rack slots stay intact; after **Hanging Prep Racks** switch to 2 left/right hooks, stacks from extra slots in older worlds fill empty hooks first while overflow drops safely beneath the rack (keeping names, enchantments, durability, and components without duplicate drops); **all 40 legacy preset hotpot tables** migrate into universal hotpot tables preserving stack counts, custom names, and other components; and the new cutting board knife slot is save-compatible without resetting cutting/pounding progress;
  - Broth, seasoning, and removed dry-goods soaking config keys (`soaked_*` / `dry_goods_soaking`) are silently migrated and cleaned up on load with zero reload warnings; backing up worlds before upgrading is still recommended.
- **1.20.4 Fabric** remains on legacy 0.1.1-alpha and is no longer maintained.
- **Multiplayer requirement**: `0.4.1-beta` includes S2C syncing for prep rack datapack rules, capacity policy / auto-overflow toggles, cutting board knife storage, LAN balance settings, mode toggles, custom rhythm track datapacks, and string broth/seasoning IDs, so **clients and servers must both run `0.4.1-beta` JARs** — do not mix with `0.4.0-beta` or older versions.

## Where to download {#download}

| Source | URL | Notes |
| --- | --- | --- |
| **CurseForge** | <https://www.curseforge.com/minecraft/mc-mods/orients-hotpot-chronicles> | Available |
| **Modrinth** | <https://modrinth.com/mod/orients-hotpot-chronicles> | **If unavailable, it is under review** — use another source |
| **MCMOD** | <https://www.mcmod.cn/class/32185.html> | Chinese mod encyclopedia: overview and community discussion |
| **GitHub Releases** | <https://github.com/mryt233/Orients-Hotpot-Chronicles/releases> | One page per release with all loader JARs |

**Check two details before downloading: Minecraft version and mod loader.** Both are shown in the filename, e.g. `orients_hotpot_chronicles-1.21.1-fabric-0.4.1-beta.jar`, `orients_hotpot_chronicles-1.21.1-neoforge-0.4.1-beta.jar`, `orients_hotpot_chronicles-1.16.5-forge-0.4.1-beta.jar`, or `orients_hotpot_chronicles-26.3-fabric-0.4.1-beta.jar`. The wrong build will fail to load.

## How to install {#install}

### Fabric (1.21.1 / 1.20.1 / 1.16.5 / 26.1.x / 26.2 / 26.3)

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version (Java requirements: Java 8+ for `1.16.5`, Java 17+ for `1.20.1`, Java 21+ for `1.21.1`, Java 25+ for `26.x`).
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for the **same** Minecraft version.
3. Put both Fabric API and this mod's JAR into `.minecraft/mods` and launch the game. (Install **Mod Menu** as well if you want an in-game Config button.)

### NeoForge (1.21.1 / 26.1.2 / 26.2 / 26.3)

1. Install [NeoForge](https://neoforged.net/) for your Minecraft version (21.1.186+ on 1.21.1, 26.1.2.71+ on 26.1.2 only, or the corresponding NeoForge build on 26.2 / 26.3).
2. Put this mod's NeoForge JAR into `mods` and launch the game. **Fabric API is not needed.**

### Forge (1.20.1 / 1.16.5)

1. Install Forge for your Minecraft version: [Forge 47.0.0+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) for **1.20.1** (Java 17+, tested on 47.0.0 and 47.4.28), or [Forge 36.2.42+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html) for **1.16.5** (Java 8+).
2. Put the matching Forge JAR into `mods` and launch the game. **Neither Fabric API nor a separate `orient_framework` download is needed.**

Once installed, open the Creative inventory tab **Orient's Hotpot Chronicles**, with left-side filter subtabs (All / Kitchenwares / Tableware / Tables & Seats / Food); open the mod config screen anytime to switch between **Full Mode** and **Simple Mode**.

:::warn
This mod has entered **beta**. Upgrading worlds from very early builds like `0.1.0-alpha.1` may lose or alter blocks, so **back up saves first** and prefer a fresh world when upgrading across major eras.
:::

## Differences between versions {#ports}

`0.4.1-beta` aligns core gameplay across **1.21.1, 1.20.1, 1.16.5, 26.1.x, 26.2, and 26.3**, with only vanilla-layer differences:

| Item | 1.21.1 / 26.1.x / 26.2 / 26.3 | 1.20.1 (Fabric / Forge) | 1.16.5 (Fabric / Forge) |
| --- | --- | --- | --- |
| Java & packaging | Java 21+ on 1.21.1, Java 25+ on 26.x; bundles `orient_framework 0.2.2` | Java 17+; bundles `orient_framework 0.2.2` | **Java 8+**; Forge uses flat dual-mod declarations inside one JAR (`orient_framework 0.2.2` included), Fabric bundles it |
| Copper hotpots & legacy preset tables | Full copper & iron hotpots, plus 40 legacy preset table migration | Full copper & iron hotpots, plus 40 legacy preset table migration | **Omits copper hotpots and the 40 legacy preset tables** (no vanilla copper; keeps iron hotpots, the 2 universal swappable tables, and the tailored guide) |
| Steam particles from the pot | White smoke particles | Cloud / tinted smoke particles (slightly larger) | Vanilla cloud / smoke particle adaptation |
| Bowl return after eating | Uses food item properties | Uses vanilla and mod return rules | Uses vanilla and mod return rules |
| Third-party mod integration testing | 1.21.1 tested on both loaders with Farmer's Delight & Kaleidoscope Cookery / Tavern; NeoForge also tested with `Create 6.0.10` (all 4 heat tiers) and `TofuCraftReload 12.20.10.1` (core compat/isolation/processing passed; 3 upstream recipe gaps documented); `26.2` Fabric tested with `Axiom 6.1.5`; `Diet` / `Tough As Nails` lack official 1.21.1 releases (tag-contract checked); `26.x` not live-tested with culinary modpacks | Both loaders tested with Farmer's Delight & Kaleidoscope Cookery / Tavern; Forge tested 8/8 with `ldlib2 2.2.43` + `ViScriptRecipe 1.0.6.6` | Both loaders passed two-boot cold-restart persistence checks under Java 8; not live-tested with third-party mods |

## Feedback and contact {#feedback}

Found a bug, or have a question or suggestion? Reach the author here:

| Channel | Contact |
| --- | --- |
| **GitHub Issues** | [Open an issue](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose) (bugs, suggestions, questions) |
| **QQ Group** | **248314791** (no reply usually means the author is asleep) |
| **Bilibili** | 蘧白川 |
| **Email** | orientcheung233@gmail.com |
| Repository | <https://github.com/mryt233/Orients-Hotpot-Chronicles> |

**When reporting a bug, please include:**
1. Minecraft version, loader (Fabric / Forge / NeoForge), and mod version;
2. What you were doing and which step went wrong;
3. Screenshots if possible, plus `latest.log` or the crash report for crashes.

Author: **蘧白川 / Orient** (Chinese and English names of the same author). Code is licensed under MIT; original textures and models are CC BY-NC-SA 4.0.
