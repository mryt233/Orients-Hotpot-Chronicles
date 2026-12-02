# Orient's Hotpot Chronicles · 之晗的火锅物语

<!-- 作者：mryt233 -->

**Minecraft 26.3 · Fabric / NeoForge · 0.4.1-beta**

[Releases / 发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [Gameplay guide / 游玩教程](https://github.com/mryt233/Orients-Hotpot-Chronicles#readme)

Local release candidate; not yet published. / 本地候选包，未上传。升级前请备份存档。

## Requirements and installation · 安装

| Loader | Minecraft | Requirement / 前置要求 | Java | Tested dedicated server / 实测独立服 |
|---|---|---|---|---|
| Fabric | 26.3 | Fabric Loader **0.19.5+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.160.3+** | 25+ | 26.3 · 0.20.1 + API 0.167.0+26.3 |
| NeoForge | 26.3 | NeoForge **26.3.0.76+** (no Fabric API) | 25+ | 26.3 · 26.3.0.117 |

Install the matching JAR on both client and server. Fabric needs the matching Fabric API; Forge and NeoForge do not. No separate framework download is needed.

客户端和服务端都把同一版本、对应加载器的单个 JAR 放进 `mods/`。Fabric 另装同版 Fabric API；Forge / NeoForge 不用。无需另下前置。

## Changes and differences · 本版改动与差异

Store a named kitchen knife at the right edge of the cutting board without losing chopping progress. Prep racks now support a server capacity policy and precise slot placement; taking hot cooked food bare-handed can scald you.

潜行可将自家铁菜刀插在砧板右上边沿，刀名、耐久、附魔和切捣进度保留。备菜架可按服主容量或数据包规则摆放；空手从受热汤区实际捞起熟菜可能烫伤。

- Gameplay, items, recipes and numbers are the same as the 1.21.1 build. Screens use this Minecraft version's own vanilla look (backgrounds, recipe book, creative-tab paging). / 玩法、物品、配方和数值与 1.21.1 主版本相同；界面背景、配方书、创造栏翻页等按本 MC 版本的原版样子显示。
- Adapted mouse and keyboard input to SDL, and migrated orange tree and wild-plant generation to the final 26.3 feature format. / 界面键鼠改用 SDL 输入；橙树与野植迁移到 26.3 正式版的世界生成格式。

## Verification · 本地验证

369 offline tests passed. The preceding binaries with identical code passed two dedicated-server boots; this rebuild changes textures only. / 369 项离线单测通过。相同代码的前一批双包各做两启（本批只换贴图）：旧水迁移、未知液体、独立刀栈与切捣进度均按样本核对，保存后正常退出。

No visual, multiplayer LAN or third-party pack test in this release check. / 本轮未做客户端画面、光影、真人联机或第三方真包同装实测。

## Files · 安装包

| File / 文件 | Bytes / 字节 | SHA-256 |
|---|---:|---|
| `orients_hotpot_chronicles-26.3-fabric-0.4.1-beta.jar` | 3,625,264 | `5b3c54acb6c2fe39e437aabefd07c29dca5e01cbe6bd26b73c9a98eacaecd492` |
| `orients_hotpot_chronicles-26.3-neoforge-0.4.1-beta.jar` | 3,489,138 | `4ccc688ab65fdb60fdad465477f4da33ccc46cab944673bc4eb0c88c9d969c14` |

## Other builds · 其他版本

| Minecraft | Loader | File / 文件 | Java |
|---|---|---|---|
| 1.21.1 | Fabric (main / 主版本) | `orients_hotpot_chronicles-1.21.1-fabric-0.4.1-beta.jar` | 21+ |
| 1.21.1 | NeoForge | `orients_hotpot_chronicles-1.21.1-neoforge-0.4.1-beta.jar` | 21+ |
| 26.3 | Fabric | `orients_hotpot_chronicles-26.3-fabric-0.4.1-beta.jar` | 25+ |
| 26.3 | NeoForge | `orients_hotpot_chronicles-26.3-neoforge-0.4.1-beta.jar` | 25+ |
| 26.2 | Fabric | `orients_hotpot_chronicles-26.2-fabric-0.4.1-beta.jar` | 25+ |
| 26.2 | NeoForge | `orients_hotpot_chronicles-26.2-neoforge-0.4.1-beta.jar` | 25+ |
| 26.1 – 26.1.2 | Fabric | `orients_hotpot_chronicles-26.1-fabric-0.4.1-beta.jar` | 25+ |
| 26.1.2 | NeoForge | `orients_hotpot_chronicles-26.1-neoforge-0.4.1-beta.jar` | 25+ |
| 1.20.1 | Fabric | `orients_hotpot_chronicles-1.20.1-fabric-0.4.1-beta.jar` | 17+ |
| 1.20.1 | Forge | `orients_hotpot_chronicles-1.20.1-forge-0.4.1-beta.jar` | 17+ |
| 1.16.5 | Fabric | `orients_hotpot_chronicles-1.16.5-fabric-0.4.1-beta.jar` | 8+ |
| 1.16.5 | Forge | `orients_hotpot_chronicles-1.16.5-forge-0.4.1-beta.jar` | 8+ |

## Build and license · 构建与许可

Fabric Loom + ModDevGradle; JDK 25 for the build and its Java toolchain. / Fabric Loom + ModDevGradle；构建与 Java 工具链均使用 JDK 25。

[MIT](LICENSE) (code / 代码) · [CC BY-NC-SA 4.0](ASSETS_LICENSE) (original assets / 原创资源)

作者：mryt233
