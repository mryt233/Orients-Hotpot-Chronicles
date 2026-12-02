<div align="center">

<img src="common/src/main/resources/assets/orients_hotpot_chronicles/icon.png" width="128" alt="icon">

# 之晗的火锅物语 · Orient's Hotpot Chronicles

在 Minecraft 里吃一顿火锅：砌灶台、坐上锅、倒汤底、点火，备菜下锅涮熟，再用筷子蘸着料吃。

Have a hotpot dinner in Minecraft: build a stove, seat a pot on it, pour in a broth, light the fire, prep your ingredients, cook them and eat them with chopsticks and dipping sauce.

0.4.1-beta：Minecraft 26.3 · 26.2 · 26.1.x · 1.21.1 · 1.20.1 · 1.16.5（Fabric / NeoForge / Forge）· 作者 / Author：蘧白川 / Orient（GitHub：[@mryt233](https://github.com/mryt233)）

<p>
  <a href="LICENSE"><img src="https://img.shields.io/badge/Code-MIT-2ea44f?style=flat-square" alt="Source code license: MIT"></a>
  <a href="ASSETS_LICENSE"><img src="https://img.shields.io/badge/Assets-CC%20BY--NC--SA%204.0-7957d5?style=flat-square" alt="Original assets license: CC BY-NC-SA 4.0"></a>
</p>

<p><sub>源代码 / Source code：<a href="LICENSE">MIT</a> · 原创贴图、模型、音效等 / Original creative assets：<a href="ASSETS_LICENSE">CC BY-NC-SA 4.0</a></sub></p>

[简中书本教程](https://mryt233.github.io/Orients-Hotpot-Chronicles/zh-cn/?lang=zh_cn&v=book-20261203-8f14b868) / [繁中書本教學](https://mryt233.github.io/Orients-Hotpot-Chronicles/zh-tw/?lang=zh_tw&v=book-20261203-8f14b868) / [English Book Guide](https://mryt233.github.io/Orients-Hotpot-Chronicles/en/?lang=en&v=book-20261203-8f14b868) · [下载测试版 · Download Beta](#downloads) · [更新日志 · Changelog](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [反馈问题 · Report an Issue](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose)

</div>

![一桌火锅 · A full hotpot table](docs/images/full-table.jpg)

> [!WARNING]
> **测试版（Beta）**：本版为 `0.4.x` Beta 兼容迭代，沿用 `0.4.0-beta` 冻结的核心注册 ID、数据组件与数据包接口契约，升级前仍建议先备份存档。从旧版升级时，旧版开口大木桶残留的废弃清水（`water`）会自动清理并保留原有豆浆、木压板、成品与未知扩展数据；早期 40 种旧预设火锅桌迁移时完整保留堆叠数、自定义名称与组件；砧板新插刀槽兼容既有存档；悬挂备菜架多出的旧槽位与旧泡发配置键继续自动平滑迁移。本版同步回归 **Minecraft 1.16.5（Fabric / Forge，Java 8+）**。**联机时客户端和服务端必须都用 `0.4.1-beta`，不要和 `0.4.0-beta` 或更旧版本混连。**
>
> **Beta**: This `0.4.x` compatible Beta update preserves the registry IDs, data components, and datapack paths frozen in `0.4.0-beta`; backing up saves before updating is still recommended. Upgrading automatically cleans up retired plain water (`water`) left in older Open Wooden Vats while keeping existing soymilk, press lids, finished tofu, and unknown data intact; legacy preset hotpot tables preserve stack counts, custom names, and components; the new cutting board knife slot is save-compatible; and legacy hanging-rack slots and obsolete soaking options continue migrating smoothly. **Minecraft 1.16.5 (Fabric / Forge, Java 8+) also returns in this release.** **Use `0.4.1-beta` on both client and server; do not mix with `0.4.0-beta` or older builds.**

<a id="downloads"></a>

## 下载 · Downloads

请选择对应 Minecraft 版本和加载器的单个 JAR，客户端和服务端均须安装同版本。本版共 6 条版本线 × 2 加载器 = 12 个安装包：除 `1.16.5 Forge` 采用单包扁平双模组声明（内置 `orient_framework 0.2.2`）外，其余 11 包均内嵌 `orient_framework 0.2.2`；所有 Fabric 版仍需匹配 Minecraft 小版本的 [Fabric API](https://modrinth.com/mod/fabric-api)。

Install the matching single JAR on both client and server (12 JARs across 6 Minecraft version lines). Except for `1.16.5 Forge` (flat dual-mod declarations inside one JAR including `orient_framework 0.2.2`), all other 11 builds bundle `orient_framework 0.2.2`; Fabric builds still require Fabric API for the exact Minecraft version.

| Minecraft | 最低要求 / Minimums | 文件名 / Filename | 字节 / Bytes | SHA-256 |
| --- | --- | --- | ---: | --- |
| 1.21.1（主版本 / main） | Fabric Loader 0.15.11+、同版 Fabric API（最低实测 0.101.2+1.21.1）、Java 21+ | `orients_hotpot_chronicles-1.21.1-fabric-0.4.1-beta.jar` | 3,187,343 | `1237991478d57ebd8659d6b4ecac48523d1ec309bb67d11bfad6e0578c999e5a` |
| 1.21.1（主版本 / main） | NeoForge 21.1.186+、Java 21+ | `orients_hotpot_chronicles-1.21.1-neoforge-0.4.1-beta.jar` | 3,208,104 | `a97c44b8787ca00c36ba79572836e2f30242d0999f62fef103fadd5ed6d64cdf` |
| 1.20.1 | Fabric Loader 0.14.21+、同版 Fabric API 0.89.0+、Java 17+ | `orients_hotpot_chronicles-1.20.1-fabric-0.4.1-beta.jar` | 3,436,561 | `e97b1741b6098cb2ca7cde2220bc0ca2f87519fa864f0a33d8ce3fd8bcf88c32` |
| 1.20.1 | Forge 47.0.0+、Java 17+ | `orients_hotpot_chronicles-1.20.1-forge-0.4.1-beta.jar` | 3,527,116 | `0eb3dda50a1fa40607b731f17e895c914f837d5ebd994cbc2a4aeacf6b97169b` |
| 1.16.5 | Fabric Loader 0.20.1+、同版 Fabric API 0.42.0+1.16+、Java 8+ | `orients_hotpot_chronicles-1.16.5-fabric-0.4.1-beta.jar` | 2,925,695 | `1319258c83ab299edaf3e5c39523987075c5dc916582c45a2fd622b7a0bf986f` |
| 1.16.5 | Forge 36.2.42+、Java 8+（单包扁平双模组声明） | `orients_hotpot_chronicles-1.16.5-forge-0.4.1-beta.jar` | 3,004,537 | `99484f8c61a0cd4f6abc13816f64db5a883b09270f97a970b4ea8943826cb9e1` |
| 26.1 / 26.1.1 / 26.1.2 | Fabric Loader 0.19.5+、对应小版本的 Fabric API 0.145.0+、Java 25+ | `orients_hotpot_chronicles-26.1-fabric-0.4.1-beta.jar` | 3,634,975 | `97adaf8432bdda31b99592e7afd9b792d617210cf70517131040c602a1cb33b9` |
| 26.1.2（仅 / only） | NeoForge 26.1.2.71+、Java 25+ | `orients_hotpot_chronicles-26.1-neoforge-0.4.1-beta.jar` | 3,498,574 | `e1b562fe73babcfc93881704ba05b42408e44724a48b2ba7dbf015cbbe586242` |
| 26.2 | Fabric Loader 0.19.5+、同版 Fabric API 0.152.0+、Java 25+ | `orients_hotpot_chronicles-26.2-fabric-0.4.1-beta.jar` | 3,624,308 | `e790a2a86a0bf3b9588767cfee2b42ea8c564811e19232b55de395ed430dda94` |
| 26.2 | NeoForge 26.2.0.57+、Java 25+ | `orients_hotpot_chronicles-26.2-neoforge-0.4.1-beta.jar` | 3,487,788 | `671d1f7bf598589c7eec9cadabd6c94f78f123197e373a595c87cb934194fd64` |
| 26.3 | Fabric Loader 0.19.5+、同版 Fabric API 0.160.3+、Java 25+ | `orients_hotpot_chronicles-26.3-fabric-0.4.1-beta.jar` | 3,625,264 | `5b3c54acb6c2fe39e437aabefd07c29dca5e01cbe6bd26b73c9a98eacaecd492` |
| 26.3 | NeoForge 26.3.0.76+、Java 25+ | `orients_hotpot_chronicles-26.3-neoforge-0.4.1-beta.jar` | 3,489,138 | `4ccc688ab65fdb60fdad465477f4da33ccc46cab944673bc4eb0c88c9d969c14` |

[发布页总览 / Releases](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [0.4.0-beta 历史页 / Previous version][release-040]

[release-040]: https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.4.0-beta

[release-032]: https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.3.2-alpha

[release-031]: https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.3.1-alpha

**已停止维护**：[1.20.4 Fabric 0.1.1-alpha](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.1.1-alpha-mc1.20.4-fabric) 和旧的 1.20.1／1.21.1 NeoForge 单加载器移植（`0.1.4-alpha`）。保留旧下载，不再更新。

**Discontinued**: [1.20.4 Fabric 0.1.1-alpha](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.1.1-alpha-mc1.20.4-fabric) and the old standalone 1.20.1 / 1.21.1 NeoForge ports (`0.1.4-alpha`). Legacy downloads remain available but no longer receive updates.

> **本版终包验证：**六线共通过 2,227 项离线 Java 单测、156 项 Python 工具测试与契约/ABI 校验；12 份候选包完成 24 次隔离独立服两启冷重启验收（含 `1.20.1` 最低档 Forge `47.0.0` 与 `1.16.5` Java 8），终包逐包解包核验 10/10 更新贴图与 6,720 个类文件字节一致。
> 终包真实第三方实测中 **4 组完整通过**（`1.20.1 Forge` + `ldlib2 2.2.43` + `ViScriptRecipe 1.0.6.6` 8/8；`26.2 Fabric` + `Axiom 6.1.5`；`1.21.1` 双端 + 农夫乐事与森罗厨艺/酒馆 5/5；`1.21.1 NeoForge` + `Create 6.0.10` 四档）、**1 组部分通过**（`1.21.1 NeoForge` + `TofuCraftReload 12.20.10.1` 核心兼容/隔离/加工通过，3 处外方配方缺口已记）；`Diet` 与 `Tough As Nails` 缺官方 `1.21.1` 正式档保持契约校验。未在终包上实机重测真实光影、多真人联机或 `26.x` 第三方厨艺包。
>
> **Final JAR verification:** 2,227 offline Java unit tests, 156 Python tooling tests, contract/ABI checks, and 24 two-boot cold-restart dedicated-server runs across all 12 JARs passed (including `1.20.1` on minimum Forge `47.0.0` and `1.16.5` on Java 8), with 10/10 updated textures and all 6,720 class files byte-verified inside every final JAR.
> Live third-party testing on final JARs recorded **4 full passes** (`1.20.1 Forge` + `ldlib2 2.2.43` + `ViScriptRecipe 1.0.6.6` 8/8; `26.2 Fabric` + `Axiom 6.1.5`; `1.21.1` Fabric & NeoForge + Farmer's Delight + Kaleidoscope Cookery & Tavern 5/5; `1.21.1 NeoForge` + `Create 6.0.10` all 4 tiers) and **1 partial pass** (`1.21.1 NeoForge` + `TofuCraftReload 12.20.10.1` core compat/isolation/processing passed with 3 upstream recipe gaps documented). `Diet` and `Tough As Nails` lack official `1.21.1` release builds and remain contract-verified. Live shaders, extended multiplayer, and `26.x` culinary modpacks were not live-tested on final JARs.

[移植版源码与说明 · Port sources and notes](version-ports/README.md)

## 0.4.1-beta 更新 · What's new

- 新增砧板右手边沿插刀收纳（保留名称、耐久、附魔与组件，插拔不清切捣进度）、空手从受热汤区捞熟菜烫伤及进度「心急烫手」、备菜架容量策略（数据包规则 / 服主统一覆盖）、普通立方体 `2×2` 陈列与「满格自动转放」开关。
- 重绘 8 项贴图（生/炸/煮酥肉、宽粉/熟宽粉、红盖广口瓶芝麻酱及 `LabPBR` 副图、苕皮/熟苕皮），微调青果/番茄与三鲜底料/黄豆/蒜泥与指南图标；10 种语言补齐至 825 键并同步三语 7 分类 69 条目指南；同步回归 Minecraft 1.16.5（Java 8+，Fabric / Forge）。
- 修复副手无效蘸料返碗、旧木桶废弃清水清理、旧预设桌保留堆叠与组件、小游戏权限/邀请串扰、房主局域网同步、主菜单粒子设置串改、桌面备菜架光照、自定义燃料档位与长时涮煮截断等问题。

- Added cutting board right-edge knife storage (preserving names, durability, enchantments, and components without resetting cutting/pounding progress), bare-hand hot food scalding with the "Too Hot to Handle" advancement, prep rack capacity policies (data pack rules / server override), `2×2` ordinary cube rendering, and the "Auto-Overflow Full Slots" toggle.
- Redrew 8 textures (Raw/Crispy/Boiled Crispy Pork, Wide/Cooked Wide Potato Noodles, red-lid glass jar Sesame Paste with refreshed `LabPBR` maps, and Sweet/Cooked Sweet Potato Skin), refined unripe orange-leaf contrast, broth base shading, and guide icons; synced all 10 languages to 825 keys and trilingual 7-category / 69-entry guides; and brought back Minecraft 1.16.5 (Java 8+, Fabric / Forge).
- Fixed offhand invalid sauce bowl returns, wooden vat retired plain water cleanup, legacy preset table stack/component retention, minigame permission/invite guards, host-to-LAN balance syncing, title-screen particle edits resetting other configs, desktop rack lighting, custom fuel heat tiers, and long-cook capping.

## 0.4.0-beta 更新 · What's new

- 桌面备菜架贴合高矮桌，落地架三层等距；挂架改为左右双钩，旧栈优先整组填空钩，放不下的安全掉落。
- 公共食材标签接入同类配方；冷热豆腐不混用，甜椒和黑胡椒误标时也不会被用来加辣或做小米辣。野生植株可一键开关，也可单独关某一种。
- 可选联动：农夫乐事、森罗厨艺双向热源和切配，番茄酱与大骨汤倒入后退碗，森罗酒馆龙头可接本体饮料。增加机械动力燃烧室供热、Diet 五类营养与 Tough As Nails 三档饮水标签。

- Desktop racks now sit flush on low and tall tables, floor shelves are evenly spaced, and hanging racks use two hooks. Old stacks fill free hooks first; overflow drops safely.
- Shared ingredient tags connect matching recipes without mixing cold and hot tofu. Mislabeled bell peppers and black pepper cannot add heat or make chopped millet chili. Wild plants can be disabled together or individually.
- Optional links cover Farmers Delight and Kaleidoscope Cookery heating and cutting, bowl returns for tomato sauce and bone broth, and drinks on Kaleidoscope Tavern taps. Create burners, five Diet food groups and three Tough As Nails hydration tiers are also supported by optional data or rules.

## 0.3.2-alpha 更新 · What's new

- 三种备菜架支持任意非空物品、同物同数据叠放和五种陈列方式；容量与布局支持数据包热重载，绘制上限可调。
- 空主手可取菜，空架放行副手；潜行换拆材质与贴架放置分开。吊顶挂件贴合铁钩；补上旧版 Jade 兼容和掉落、模型缓存防护。

- All three prep racks accept any non-empty item, stack identical items, and use five layouts. Data-pack rules reload without a restart; drawing limits are configurable.
- Empty-hand retrieval no longer blocks the offhand. Sneaking separates material swaps from adjacent placement. Ceiling items align with hooks; older Jade integration and drop/model-cache safety were improved.

## 0.3.1-alpha 更新 · What's new

- **完整／精简模式**：设置中可切换预设并修改细项，指南随当前模式更新。
- **食材与种植**：新增生熟鸡爪和无骨鸡爪、独立橙树、9 种作物及对应野植；橡树不再掉橙子。
- **豆腐与家具**：小石磨可直接向相邻空大木桶流浆，点卤加木压板可压出两块冷豆腐。40 种旧桌归为两种通用桌，桌面和底座可各自换材质；新增三种备菜架，桌架均不可燃。干货无需泡发。
- **小游戏与画面**：新增快手抢吃、四轨音游及三首数据包曲目。改善锅内动画、橙叶画质、调料台和拆锅粒子，新增 71 组 LabPBR 材质贴图。

- **Full and Simple modes**: switch presets or customize individual options. The in-game guide updates with the active mode.
- **Ingredients and growing**: raw and cooked chicken feet and boneless chicken feet, a dedicated orange tree, and nine crops with wild counterparts. Oak leaves no longer drop oranges.
- **Tofu and furniture**: the stone mill drains into a neighboring empty wooden vat; add coagulant and a wooden press lid to make two cold tofu. Two base tables replace 40 old presets, with independently swappable tops and bases. Three new prep racks join the fireproof tables. Dried ingredients no longer need soaking.
- **Minigames and visuals**: a fast-eating challenge and a four-lane rhythm game with three data-pack tracks. Improved pot animations, orange leaves, sauce stations and break particles, plus 71 LabPBR material sets.

[完整发布说明 / Full release notes][release-031]

## 0.3.0-alpha 更新 · What's new

- **开放扩展**：汤底与蘸料支持数据包和子模组登记、重载与联机同步；新增通用汤碗，锅中专煮和捣制改为数据驱动。
- **设置与配置**：常用 / 高级界面重做，新增 37 项回血、冷锅、干杯、辣度和掉率配置。
- **物品与交互**：三款围裙重染保留耐久、附魔和改名；竹筷摆桌及架碗优化，蘸料台改为单列翻页，芝麻酱和蚝油可摆桌。
- **修复**：调整铁菜刀朝向，补充饮料摆桌音效，修复「作者推荐」进度与联机兼容判定。

- **Open registration**: broths and seasonings support data packs and add-ons with reload and multiplayer sync; a generic soup bowl, data-driven pot boiling and pounding are included.
- **Settings**: redesigned General / Advanced pages and 37 new warmth, cold-pot, cheers, spice and loot options.
- **Items and interactions**: three recolorable aprons retain durability, enchantments and custom names; improved chopsticks and bowl resting, single-column sauce station paging, and placeable sesame paste and oyster sauce.
- **Fixes**: iron knife orientation, drink placement sounds, Author's Pick advancement and client compatibility detection.

[完整发布说明 / Full release notes](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.3.0-alpha)

## 0.2.2-alpha 更新 · What's new

- **新食材**：酥肉（可二次下锅）、豆干、腐竹、宽粉、苕皮、金针菇、青菜、莲藕与藕片、鱿鱼卷、蛋炒饭、辣椒、折耳根等。
- **豆腐分冷热**：生的叫「豆腐（冷）」，下锅煮 10 秒变「豆腐（热）」，在锅里留满 30 秒会碎成「豆腐块（热）」。旧配置里的豆腐数值会自动迁移。
- **蘸料**：新增蚝油、芝麻酱、花生碎、小米辣、折耳根碎，共 15 种小料；蘸过的菜在说明里能看到蘸了什么、有什么效果。
- **红汤 4 档辣度**：拿辣椒右键红汤加辣，拿冰降辣；六种汤底各有专属效果，涮熟的菜和汤碗都带上。
- **布围裙**：穿上后吃特辣不会嘴上冒火，站在热源旁边不会被烫。
- **餐桌互动**：拿着饮料碰杯干杯；竹筷可以平放在桌上的迷你筷架上；条凳可以叠高当梯子爬，最多 16 层。
- **游戏内设置与指南**：从模组列表打开四页设置界面（含烟雾粒子强度滑块；Fabric 需装 Mod Menu）；火锅指南和网页教程内容一致，支持全文搜索。
- **可选适配**：JEI、REI 能查火锅、砧板、擀面杖的专属配方；Jade 指着锅、餐具、砧板、蘸料台时显示里面的东西。都不是必装。
- **其他**：独立的火锅进度页（24 条）；坐着夹锅里的菜按准星选格；灶台界面灶膛窗口条纹、26.x 筷子夹菜后物品格变暗等问题已修复。

- **New ingredients**: Crispy Pork (can go back into the pot), Dried Tofu, Tofu Skin, Wide Potato Noodles, Sweet Potato Skin, Enoki Mushroom, Bok Choy, Lotus Root and Lotus Root Slices, Squid Rolls, Egg Fried Rice, Chili Peppers, Houttuynia Root and more.
- **Cold and hot tofu**: raw tofu is now Tofu (Cold); 10 seconds in the pot turns it into Tofu (Hot), and after 30 seconds in the pot it breaks into Tofu Cube (Hot). Old tofu settings in the config file are migrated automatically.
- **Dipping sauce**: Oyster Sauce, Sesame Paste, Crushed Peanuts, Chopped Millet Chili and Minced Houttuynia bring the total to 15 seasonings. Dipped food now lists its seasonings and effects in the tooltip.
- **Four spice levels for the red broth**: right-click the red broth with a chili pepper to make it hotter, or with ice to cool it down. Each of the six broths gives its own effects to cooked food and soup bowls.
- **Cloth Apron**: no more flames from very spicy food, and no burning when standing next to heat sources.
- **At the table**: clink cups to toast, lay chopsticks on a small chopstick rest on the table, and stack benches up to 16 high to climb them like a ladder.
- **In-game settings and guide**: a four-tab settings screen from the mod list (with a smoke particle slider; Fabric needs Mod Menu). The in-game guide matches the online book guide and has full-text search.
- **Optional integrations**: JEI and REI show the hotpot, cutting board and rolling pin recipes; Jade shows what is inside pots, tableware, cutting boards and sauce stations. None of them are required.
- **Other**: a dedicated hotpot advancement tab (24 advancements); picking food from the pot while seated follows your crosshair; fixed the striped firebox window in the stove screen and dimmed inventory slots after picking up food with chopsticks on 26.x.

完整内容见[发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.2.2-alpha)和书本教程。 / See the [release page](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.2.2-alpha) and the book guide for the full list.

## 0.2.1-alpha 更新（含 0.2.0-alpha 全部内容）· What's new

- **NeoForge 版对加载器的要求降低了**：现在 **NeoForge 21.1.186 及以上**就能装（0.2.0-alpha 要求 21.1.265+）。之前很多玩家反馈加载器版本要求太高、装不上。
- Fabric 版要求不变：Fabric Loader 0.15.11+、Fabric API。
- 玩法、物品、配方和内嵌前置与 0.2.0-alpha 完全相同。已经在玩 0.2.0-alpha 的，如果 NeoForge 不低于 21.1.265，可以不更新。

- **Lower loader requirement for NeoForge**: the NeoForge build now runs on **NeoForge 21.1.186 or newer** (0.2.0-alpha required 21.1.265+). Many players could not use the mod because the requirement was too high.
- The Fabric build is unchanged: Fabric Loader 0.15.11+ and Fabric API.
- Gameplay, items, recipes and the built-in framework are exactly the same as 0.2.0-alpha. If you already play 0.2.0-alpha, you only need to update if your NeoForge is older than 21.1.265.

### 0.2.0-alpha 的全部更新（相对 0.1.4-alpha）· Everything new since 0.1.4-alpha

以下是相对 0.1.4-alpha 的变化。内部重构为多加载器 + 前置框架，玩法不变。

Changes since 0.1.4-alpha. Internally refactored into multiple loader modules and a prerequisite framework; existing gameplay is preserved.

### 新内容

- **火腿肠加工**：原版猪排在砧板上用菜刀加工成 1 份**猪肉末**；猪肉末 + 小麦合成 3 根**生火腿肠**。煮成**火腿肠**后切成 3 片**火腿肠片**，肠片还能再加热成**熟火腿肠片**；切石机也能切片，擀面杖制作猪肉丸的玩法保留。
- **可热重载的数值配置**：`config/orients_hotpot_chronicles.json` 可调整食物、饮料每口营养、汤底速度、燃料、蘸料及烹饪兜底数值。执行 `/orientshotpot reload` 即时生效；多人服由服务端同步，写错的项单独回退并提示原因。

### 调整

- **饱了也能吃**：本模组食物直接吃、用筷子吃、在锅界面吃都不再要求先饿肚子；满饥饿时饥饿值不再增加，饱和度仍按原版规则增长、最多到 20。可与 Always Eat 一起使用。
- **筷子放菜和架筷分开**：夹着食物潜行右键碗盘，优先放回食物；只有空筷子潜行右键才架到碗盘沿，普通右键仍用于吃菜。
- **漏斗按生熟分工**：上方漏斗只投放能煮的生食材，一格一份；锅或灶台下方的漏斗只取熟食，生食留在锅中。
- **画面更连贯**：多样食材轮换保持大小，只靠上下浮动换样；点火、熄火不再突然换成另一种菜，升温时气泡速度连续，高刷新率下运动更顺滑。
- **语言与提示**：补全配方查看器的自定义标签译名，校对多语言物品名称和繁中教程用词；配置警告、重载回执与断线提示跟随玩家语言。Fabric 网络版本不匹配时会明确提示安装与服务器相同的模组版本。

### 修复

- 修复远距离传送或死亡重生后的 `hasFire()` / `LIT` 客户端崩溃，以及高灶台、蘸料台在加载区块或进服时导致的服务器卡死。
- 修复灶膛燃料重启后消失、锅内未熟食材在重启后使用错误烹饪时间的问题；灶台和蘸料台界面在走远或方块被挖掉时会自动关闭。
- 修复篝火上的锅在界面显示「没有火」、挖高灶台上的锅时误拆整台灶或闪烁，以及 NeoForge 筷子夹菜崩溃。
- 砧板在切石机配方被整合包删除或覆盖后仍能加工基础食材；修复已接入的第三方汤底、燃料注册未被核心烹饪逻辑使用的问题。第三方组合的完整兼容性仍待验证。

### New

- **Ham sausage preparation**: cut a vanilla porkchop on a Cutting Board with the kitchen knife to get one **Minced Pork**. Craft it with wheat into three **Raw Ham Sausages**. Cook them into **Ham Sausage**, cut each into three **Ham Sausage Slices**, then heat the slices again for **Cooked Ham Sausage Slices**. The stonecutter also slices; pounding pork meatballs with the Rolling Pin is unchanged.
- **Reloadable numerical configuration**: configure food and per-sip drink nutrition, broth speeds, fuel, seasoning effects and fallback cooking values in `config/orients_hotpot_chronicles.json`. Run `/orientshotpot reload` to apply changes immediately. Servers sync the values to clients; invalid fields fall back individually with an explanation.

### Changes

- **Eat while full**: the mod's foods can be eaten directly, with chopsticks or in the pot screen even at full hunger. Hunger stops increasing when full; saturation still follows vanilla rules, up to 20. Works alongside Always Eat.
- **Returning food and resting chopsticks**: sneak-right-click a bowl or plate with food in the chopsticks to return the food. Only empty chopsticks rest on the rim; normal right-click still eats.
- **Hopper input and output**: hoppers above a pot insert only cookable raw food, one item per cell. Hoppers beneath the pot or stove extract only cooked food.
- **Smoother visuals**: cycling foods keep the same size and move below and above the broth. Lighting or extinguishing the fire no longer jumps to a different food; bubbles change speed smoothly and move smoothly at high refresh rates.
- **Languages and feedback**: translated custom recipe-viewer tags and reviewed multilingual item names and Traditional Chinese tutorial wording. Configuration warnings, reload responses and disconnect messages follow the player's language. Fabric reports incompatible network versions when joining a server.

### Fixes

- Fixed the `hasFire()` / `LIT` client crash after long-distance teleportation or respawning, and server freezes when loading chunks containing Tall Brick Stoves or Sauce Stations.
- Fixed lost stove fuel after restarting and incorrect cooking times for unfinished food after reloading. Stove and Sauce Station screens close when players move away or the block is removed.
- Fixed the pot screen showing no fire on a lit campfire, mining a pot on a tall stove breaking or flickering the stove, and NeoForge crashes when picking up food with chopsticks.
- Cutting Boards retain basic processing when a modpack removes or overrides stonecutting recipes. Registered third-party broth sources and fuels now reach the core cooking logic; full compatibility across third-party combinations remains unverified.

## 0.1.4-alpha 更新 · What's new

从 0.1.3-alpha-hotfix1 升级：虾、之晗可乐、玻璃杯、番茄 / 三鲜汤底、更多锅型、石料桌与交互修复。文件、依赖、测试范围及完整改动见[发布说明](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.1.4-alpha)。

Changes since 0.1.3-alpha-hotfix1: shrimp, Orient Cola, glass cups, Tomato and Three Delicacies broths, more pot layouts, stone tables and interaction fixes. See the [release notes](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.1.4-alpha) for files, requirements, testing and the full changelog.

## 0.1.3-alpha-hotfix1 更新 · What's new

0.1.3-alpha 没有单独发布，下面是从 0.1.2-alpha 到现在的全部更新。完整说明见[发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases/tag/v0.1.3-alpha-hotfix1)。

![四种分隔锅 · Four divided pots](docs/images/guide-pot-layouts.jpg)

### 新内容

- **鸳鸯锅和田字锅**：铜、铁各 4 种——S 形鸳鸯锅、O 形鸳鸯锅、直隔鸳鸯锅、田字火锅。九宫格火锅 + 一块同材质的锭合成：锭放锅**左边**出 S 形，放**下面**出 O 形，放**上面**出直隔，**左右各一块**出田字。每一边放一种汤底，**准星对着哪边就往哪边倒汤、舀汤**，每格的菜用自己那边的汤煮；收起来后物品图标上看得到每边是什么汤。
- **牛脊肉和吊龙**：杀牛、哞菇有 **25%** 概率掉牛脊肉，能烤成熟牛脊肉（和熟牛排一样顶饱）；在砧板（菜刀切）或切石机上切成 3 片**吊龙**，是下锅涮得最快的食材。
- **筷子新玩法**：拿竹筷 **Shift + 右键**锅打开锅界面；**直接右键**锅，从准星对着的那一格夹起一样熟食，再**按住右键**吃掉；夹着生食材右键锅还是下锅煮。
- **蘸料更方便**：用筷子吃东西时，蘸料拿在**主手或副手**都会自动蘸一口；筷子夹着菜右键**桌上摆着的蘸料碗**也能蘸。
- **端走单独摆放的锅**：地上、篝火上的锅，**空手 Shift + 右键**整锅连汤带菜收进背包。

### 调整

- 「浓汤」改名「**高汤**」；9 种语言的翻译重新校对了一遍。
- 新配方：砧板 = 两个原木横排，出 2 个；5 种小碟 = 「材料 碗 材料」横排，出 2 个（以前的配方和原版冲突）。
- 篝火上的锅底加了四根铁支架，火苗不再穿进锅里；冷锅里的食材不再闪烁，改成慢慢上下漂。
- 条凳反着放也能连成长凳。
- 砧板有了朝向；挖板上的食物只挖食物、不会连砧板一起挖掉；拿在手里看得见，物品栏图标不再发暗。
- 擀面杖换成带把手的样子；橙子饮料瓶上半截也加了「回」字纹。
- 蘸料台矮了一个活板门的高度，选中框只框你对着的那个小碗。
- 火锅只收能吃的东西，木头、铁器不会再被放进锅里。
- 创造物品栏里锅的顺序：先铁锅后铜锅，每种按九宫格、S 形、O 形、直隔、田字排。

### 修复

- 筷子从桌上的碗、盘子里夹起熟食后，按住右键吃会被当成「放回去」，菜来回跳。
- 砧板上放不了土豆和豆腐（0.1.2-alpha 出的问题）；砧板拿空后东西还显示着。
- 用筷子吃东西时碎屑是紫黑方块；挖植物蛋白饮料飞出橙子饮料的碎屑；植物蛋白饮料瓶盖闪烁。
- 两处和原版冲突的配方：1 个原木做砧板（和「原木 → 木板」冲突）、两个铁锭横排做铁小碟（和重质测重压力板冲突）。

### New

- **Yuanyang and four-grid hotpots**: four kinds each in copper and iron — S-Shaped, O-Shaped and Straight-Divider Yuanyang Hotpots, and the Four-Grid Hotpot. Craft a nine-grid hotpot with one ingot of the same metal: ingot to the **left** → S-shaped, **below** → O-shaped, **above** → straight divider, **one on each side** → four-grid. Each section holds its own broth — **pour and scoop on the side you aim at** — and every cell cooks in its own section's broth. Picked-up pots show each section's broth on the item icon.
- **Beef Loin and Beef Loin Slices**: cows and mooshrooms have a **25%** chance to drop Beef Loin. Cook it into Cooked Beef Loin (as filling as steak), or cut it on a Cutting Board (with the knife) or in a stonecutter into 3 **Beef Loin Slices**, the fastest food to cook in the pot.
- **New chopstick controls**: **Shift + right-click** a pot with Bamboo Chopsticks to open the pot screen; **right-click** to pick up a cooked food from the cell you are aiming at, then **hold right-click** to eat it. Right-clicking with raw food still puts it in the pot.
- **Easier dipping**: Dipping Sauce in **either hand** is dipped automatically when you eat with chopsticks; right-click a **dipping sauce bowl placed on a table** with food in your chopsticks to dip it too.
- **Pick up standalone pots**: **Shift + right-click with an empty hand** on a pot on the ground or a campfire to take the whole pot, broth and food included.

### Changes

- "Creamy Broth" is now "**Rich Stock**"; translations in 9 languages were reviewed.
- New recipes: Cutting Board = two logs side by side, makes 2; the five small dishes = "material, bowl, material" in a row, makes 2 (the old recipes clashed with vanilla).
- Pots on campfires stand on four iron legs, so the flames no longer poke through; food in a cold pot no longer flickers and gently bobs instead.
- Benches placed facing opposite ways still join into one long bench.
- Cutting Board: has a facing; mining the food on it no longer breaks the board; visible in hand; no longer dark in the inventory.
- The Rolling Pin now has handles; the Orange Drink bottle has the fret pattern on its upper half too.
- The Sauce Station is one trapdoor lower; the outline only frames the bowl you are looking at.
- Hotpots only accept food; wood, iron and other items can no longer be put in.
- Creative inventory order: iron pots first, then copper; each as nine-grid, S-shaped, O-shaped, straight-divider, four-grid.

### Fixes

- After picking up cooked food from a bowl or plate on a table with chopsticks, holding right-click to eat was treated as "put it back", so the food jumped back and forth.
- Potatoes and tofu could not go on the Cutting Board (broken in 0.1.2-alpha); items stayed visible on an emptied board.
- Purple-and-black crumbs when eating with chopsticks; orange drink particles when breaking a Plant Protein Drink; flickering Plant Protein Drink cap.
- Two recipes clashed with vanilla: one log made a Cutting Board (clashing with "log → planks"), and two iron ingots in a row made an iron small dish (clashing with the heavy weighted pressure plate).

<details>
<summary><b>0.1.2-alpha 更新 · What was new in 0.1.2-alpha</b></summary>

- **蘸料台与九种小料**：11 种木头与铁制蘸料台；味精、辣油、酸甜酱、蜂蜜、香油、醋、白糖、葱花、香菜碎末。右键打开总览，再进入补货界面放原料；拿碗点小碗打蘸料，一碗可蘸 9 口。
- **砧板、菜刀和擀面杖**：切肥牛卷、羊肉卷、土豆片和豆腐块；擀面杖在砧板上捣三下做肉丸（牛肉、猪肉、羊肉、鱼肉，还有香菜版），切石机也能切。
- **草掉食材**：打草获得小葱、香菜、黄豆；黄豆与水桶合成豆腐。
- **修复与调整**：改进中键复制、单个物品选中框、界面悬停提示；可燃木材的高桌、木制蘸料台和砧板会燃烧，绯红、诡异与铁制蘸料台不燃。

- **Sauce stations and nine seasonings**: stations in 11 wood types plus iron. Open the overview, enter the restock screen and add ingredients; use a bowl on a seasoning cup to make dipping sauce with 9 bites.
- **Cutting board, kitchen knife and rolling pin**: make fatty beef rolls, mutton rolls, potato slices and tofu cubes. Pound meat three times for beef, pork, mutton or fish meatballs, including cilantro variants; the stonecutter works for slicing too.
- **Ingredients from grass**: scallions, cilantro and soybeans; craft tofu with soybeans and a water bucket.
- **Fixes and adjustments**: improved pick-block, individual selection outlines and screen tooltips; flammable tall tables, wooden sauce stations and cutting boards can burn, while crimson, warped and iron sauce stations do not.

</details>

## 截图 · Screenshots

![游戏里的分隔锅：不同汤底同时沸腾 · Divided pots in game, different broths boiling side by side](docs/images/pots-in-game.jpg)

![先备菜，再下锅：砧板、菜刀、擀面杖和能加工的食材 · Prep first: cutting board, knife, rolling pin and what they make](docs/images/guide-preparation.jpg)

![蘸料台和九种小料 · The sauce station and nine seasonings](docs/images/guide-sauce.jpg)

![筷子和蘸料怎么用 · How to use chopsticks and dipping sauce](docs/images/guide-chopsticks.jpg)

![矮灶台和高灶台 · Brick stove and tall brick stove](docs/images/stoves.jpg)

![板凳和条凳都能坐 · Stools and benches you can sit on](docs/images/seating.jpg)

![两种饮料 · The two drinks](docs/images/drinks.jpg)

![沿墙一排桌子，边上菜边涮 · A row of tables along the wall](docs/images/night-hotpot.jpg)

*示意图用项目里的真实模型和贴图制作；其余为游戏截图。 · Diagrams are made from the mod's actual models and textures; the rest are in-game screenshots.*

## 特色 · Features

- **灶台和锅**：灶台用原版熔炉燃料烧火，铁锅、铜锅坐在灶台上煮。还有 1.5 格高的高灶台，配高火锅桌用。
- **六种汤底**：清汤（水桶）、高汤（牛奶桶）、菌汤（蘑菇煲）、红汤（岩浆桶），以及番茄、三鲜汤底。汤底不同，煮的快慢也不同：红汤最快，高汤最慢。
- **九宫格锅和分隔锅**：九宫格锅 9×9 = 81 格；鸳鸯锅、田字锅每一边一种汤底，铜、铁各一套。生食材按熔炉配方的时间煮熟，熟了拿出来能得到和熔炉一样的经验。
- **竹筷**：Shift + 右键锅打开锅界面，在界面里用筷子左键点熟食直接吃；直接右键锅从准星那格夹起熟食，按住右键吃；也能从盘子、碗里夹菜、把生菜放进锅里。
- **蘸料台和十种小料**：自己配一碗蘸料，主手或副手拿着，用筷子吃东西时自动蘸一口，不同小料有不同效果。
- **备菜**：砧板 + 铁菜刀切肥牛卷、羊肉卷、土豆片、豆腐块、吊龙；擀面杖捣丸子；切石机也能切。
- **新食材**：牛和哞菇掉毛肚、牛脊肉；打草掉小葱、香菜、黄豆，黄豆能做豆腐。
- **趁热吃**：锅不在烧着的灶台、点燃的篝火或灵魂篝火上时就是冷锅，吃冷锅里的东西有概率反胃。
- **围锅取暖**：灶台烧着火、上面有锅，或锅放在点燃的篝火、灵魂篝火上时，6 格内的玩家获得生命恢复 I。
- **不白烧燃料**：只有在煮生食材时才消耗燃料，光烧着保温不耗。
- **整锅带走**：挖下来或空手 Shift + 右键收起的锅连汤带菜，放下来原样都在。
- **火锅桌**：11 种原版木头，各有矮桌和高桌，互相拼接，也能和灶台拼成一整张大桌。
- **板凳和条凳**：11 种木头，条凳在同一条线上挨着放会连成长凳，能坐。
- **盘子**：石英、竹编、红陶、铜、铁 5 种材质 × 6 种大小，摆在桌上放菜，一格能叠 3 样。
- **碗**：原版的碗能摆在桌上装菜，能从锅里盛熟菜，锅里没有熟菜时还能盛一碗汤喝：清汤解反胃，高汤更顶饱，菌汤给生命恢复，红汤给力量（但会有点饿）。
- **饮料**：橙子饮料、植物蛋白饮料，一瓶喝 4 口，都能解红汤的饥饿；橙子饮料加速，植物蛋白饮料解反胃。能合成并摆在桌上，另有之晗可乐和玻璃杯。
- **篝火煮锅**：锅放在点着的篝火、灵魂篝火上也能煮，速度和灶台一样，不耗燃料，也给周围的人回血。
- **桌面摆件**：灯笼、花盆、蜡烛、蛋糕等小摆件放在火锅桌上会贴住桌面。
- **10 种语言**：简体中文、繁体中文、英语、日语、韩语、俄语、德语、法语、西班牙语、葡萄牙语（巴西）。

---

- **Stove and pots**: the stove burns vanilla furnace fuel; seat an iron or copper pot on it to cook. A 1.5-block Tall Brick Stove matches the tall hotpot tables.
- **Six broths**: Clear (water bucket), Rich Stock (milk bucket), Mushroom (mushroom stew), Red Oil (lava bucket), Tomato and Three Delicacies. Each cooks at a different speed: Red Oil is the fastest, Rich Stock the slowest.
- **Nine-grid and divided pots**: the nine-grid pot has 9×9 = 81 slots; yuanyang and four-grid pots hold one broth per section, in copper and iron. Raw food cooks in the time its furnace recipe takes and gives the same XP as a furnace.
- **Bamboo Chopsticks**: Shift + right-click a pot to open the pot screen, where left-clicking cooked food with the chopsticks eats it; right-click a pot to pick up cooked food from the aimed cell and hold right-click to eat. They also pick food up from plates and bowls and put raw food into the pot.
- **Sauce station and ten seasonings**: mix your own dipping sauce; hold it in either hand and it is dipped automatically when you eat with chopsticks. Each seasoning has its own effect.
- **Food prep**: Cutting Board + Iron Kitchen Knife for fatty beef rolls, mutton rolls, potato slices, tofu cubes and beef loin slices; pound meatballs with the Rolling Pin; the stonecutter slices too.
- **New ingredients**: cows and mooshrooms drop tripe and beef loin; grass drops scallions, cilantro and soybeans, and soybeans make tofu.
- **Eat it hot**: a pot that is not on a lit stove, campfire or soul campfire is a cold pot. Eating from a cold pot may give you Nausea.
- **Warm up around the pot**: a pot on a lit stove, campfire or soul campfire gives Regeneration I to players within 6 blocks.
- **No wasted fuel**: fuel is only used while raw food is cooking. Keeping the pot hot costs nothing.
- **Take the whole pot with you**: a mined pot, or one picked up with Shift + right-click on an empty hand, keeps its broth and food. Place it down and everything is still there.
- **Hotpot tables**: 11 vanilla wood types, each in a low and a tall version. Tables connect to each other and to the stove into one big table.
- **Stools and benches**: 11 wood types. Benches placed in a line join into a long bench you can sit on.
- **Plates**: 5 materials (quartz, bamboo, terracotta, copper, iron) × 6 sizes. Put them on the table and stack up to 3 foods in each slot.
- **Bowls**: vanilla bowls can be placed on tables to hold food, scoop cooked food out of the pot, or, when the pot has no cooked food, scoop a bowl of broth to drink: Clear cures Nausea, Rich Stock is more filling, Mushroom gives Regeneration, Red Oil gives Strength (and a little Hunger).
- **Drinks**: Orange Drink and Plant Protein Drink, 4 sips per bottle. Both cure the Hunger from Red Oil broth; Orange Drink gives Speed, Plant Protein Drink cures Nausea. They can be crafted and placed on tables; Orient Cola and Glass Cups are also available.
- **Campfire cooking**: a pot on a lit campfire or soul campfire cooks at stove speed, uses no fuel, and also heals nearby players.
- **Table decorations**: lanterns, flower pots, candles, cakes and other small decorations sit flush on hotpot tables.
- **10 languages**: English, Simplified Chinese, Traditional Chinese, Japanese, Korean, Russian, German, French, Spanish, Portuguese (Brazil).

## 版本支持 · Compatibility

运行下限见[下载表](#downloads)。下表记录最终安装包实际验证的加载器组合，不代表之间的所有版本均逐一测试。 / See the [download table](#downloads) for minimum requirements. The table below lists tested combinations, not every intermediate release.

| Minecraft | Fabric Loader + Fabric API（最低 / 较新） | Forge / NeoForge（最低 / 较新） |
| --- | --- | --- |
| 1.21.1 | `0.15.11` + `0.101.2+1.21.1` / `0.19.3` + `0.116.14+1.21.1` | NeoForge `21.1.186` / `21.1.265` |
| 1.20.1 | `0.14.21` + `0.89.0+1.20.1` / `0.20.1` + `0.92.12+1.20.1` | Forge `47.0.0` / `47.4.28` |
| 1.16.5 | `0.20.1` + `0.42.0+1.16+` | Forge `36.2.42` |
| 26.1.x | MC `26.1`：`0.19.5` + `0.145.0+26.1` / MC `26.1.2`：`0.20.1` + `0.155.3+26.1.2` | 仅 MC `26.1.2` / only: NeoForge `26.1.2.71` / `26.1.2.126` |
| 26.2 | `0.19.5` + `0.152.0+26.2` / `0.20.1` + `0.161.0+26.2` | NeoForge `26.2.0.57` / `26.2.0.93` |
| 26.3 | `0.19.5` + `0.160.3+26.3` / `0.20.1` + `0.167.0+26.3` | NeoForge `26.3.0.76` / `26.3.0.117` |

Forge 系第一档为独立服实测及接口核验，第二档为双端实测（`1.16.5` 为 Java 8 双端隔离服两启实测）。 / For Forge and NeoForge, the first version was run on a dedicated server and checked statically; the second was run on both sides (`1.16.5` passed Java 8 two-boot dedicated-server checks on both loaders).

**各版本的小差异**：1.16.5 因原版无铜不包含铜火锅与早期 40 张旧预设火锅桌（保留铁火锅、2 种通用换材质桌及适配裁剪后的指南），且使用 Java 8+。1.20.1 的锅热气用原版烟粒子调色；界面背景、配方书、创造栏翻页按各 Minecraft 版本的原版样子显示。26.3 适配 SDL 键鼠输入和新版世界生成格式。

**Differences between builds**: 1.16.5 uses Java 8+ and omits copper hotpots and the 40 legacy preset tables because vanilla 1.16.5 has no copper (retaining iron hotpots, the 2 universal swappable tables, and the tailored guide). 1.20.1 uses tinted vanilla smoke particles for pot steam. Screens follow each Minecraft version's vanilla layout. The 26.3 build uses SDL input and the updated world generation format.

### 和其他模组的兼容性 · Compatibility with other mods

**零硬依赖可选联动**：JEI、REI 16、Jade、Mod Menu、Axiom、农夫乐事、森罗物语（厨艺 / 酒馆）、机械动力（Create）、豆腐工艺（TofuCraftReload）、Diet、Tough As Nails 与公共食材标签（不装任何第三方模组均可完整游玩；各组合在本版终包上的实际实测与未测边界见上方「本版终包验证」与 Release 说明）。如果你发现和某个模组冲突（崩溃、显示不对、功能失效），欢迎[反馈](#反馈--feedback)！

**Zero-hard-dependency optional integrations**: JEI, REI 16, Jade, Mod Menu, Axiom, Farmer's Delight, Kaleidoscope Cookery / Tavern, Create, TofuCraftReload, Diet, Tough As Nails, and common ingredient tags (none are required; see "Final JAR verification" above and the Release notes for exact live-tested vs. untested boundaries). If you run into a conflict with another mod (crash, visual glitch, broken feature), please [let me know](#反馈--feedback)!

## 安装 · Installation

### Fabric

1. 选择对应 Minecraft 版本的 [Fabric Loader](https://fabricmc.net/use/) 和 [Fabric API](https://modrinth.com/mod/fabric-api)（具体版本要求见上面的「版本支持」）。
2. 从[下载表](#downloads)选择同版本 Fabric JAR，放入客户端和服务端的 `mods` 文件夹。

1. Install the [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api) matching your Minecraft version (see Compatibility above for the required versions).
2. Select the matching Fabric JAR from the [download table](#downloads) and put it in the `mods` folder on both client and server.

### Forge / NeoForge

1. Minecraft **1.16.5** 使用 [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html) **36.2.42+**，**1.20.1** 使用 [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) **47.0.0+**；Minecraft **1.21.1** 使用 [NeoForge](https://neoforged.net/) **21.1.186+**，**26.1.2** 使用 **26.1.2.71+**，**26.2** 使用 **26.2.0.57+**，**26.3** 使用 **26.3.0.76+**。
2. 从[下载表](#downloads)选择匹配加载器与 MC 版本的 JAR，放入客户端和服务端的 `mods` 文件夹。**Forge 和 NeoForge 版不需要 Fabric API。**

1. Use [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html) **36.2.42+** for Minecraft **1.16.5**, [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) **47.0.0+** for **1.20.1**, or [NeoForge](https://neoforged.net/) **21.1.186+** for **1.21.1**, **26.1.2.71+** for **26.1.2**, **26.2.0.57+** for **26.2**, or **26.3.0.76+** for **26.3**.
2. Select the matching JAR from the [download table](#downloads) and put it in the `mods` folder on both client and server. **These builds do not require Fabric API.**

Minecraft **26.x 使用 Java 25+**，**1.21.1 使用 Java 21+**，**1.20.1 使用 Java 17+**，**1.16.5 使用 Java 8+**。

Use **Java 25+ for Minecraft 26.x**, **Java 21+ for 1.21.1**, **Java 17+ for 1.20.1**, or **Java 8+ for 1.16.5**.

## 怎么玩 · How to play

更详细的图文说明见[简中书本教程](https://mryt233.github.io/Orients-Hotpot-Chronicles/zh-cn/?lang=zh_cn&v=book-20261203-8f14b868)。 / See the [online book guide](https://mryt233.github.io/Orients-Hotpot-Chronicles/en/?lang=en&v=book-20261203-8f14b868) for more pictures and details.

<details>
<summary><b>展开中文玩法</b></summary>

1. **摆灶台、坐锅**：拿锅右键灶台顶面，锅的两只耳朵会朝向你的左右两边。锅也能直接放在地上或篝火上。
2. **倒汤底**：拿着水桶（清汤）、牛奶桶（高汤）、蘑菇煲（菌汤）或岩浆桶（红汤）右键锅。鸳鸯锅、田字锅**准星对着哪一边就倒进哪一边**，每边可以放不同的汤。换汤底前，先用空桶右键清空旧汤底：清汤、高汤、红汤会返还对应的桶；菌汤会被倒掉，不返还蘑菇煲，手里仍是空桶。锅里原有的食材会掉出来。用碗盛菜或盛汤不会清空锅中的汤底。
3. **点火**：打开灶膛放燃料。锅里有汤、灶膛有燃料就会点着、沸腾。只有在煮生食材时才消耗燃料。
4. **下菜**：
   - 拿食材右键锅；或者拿竹筷 **Shift + 右键**锅打开锅界面，往格子里放；
   - 筷子夹着生食材右键锅，菜会放进准星对着的那个格子；
   - 拿着装了菜的盘子右键锅，生食材会整盘倒进去，熟的留在盘子里。

   只有可食用、能继续烹饪的食材能下锅；通常熟食不能再下锅，但火腿肠片可以再次加热成熟火腿肠片。分隔锅里每格的菜用自己那边的汤煮，没汤的那边不煮。
5. **吃**：
   - 拿竹筷**直接右键**锅，从准星对着的那一格夹起一样熟食，再**按住右键**吃掉；
   - 或者在锅界面里把筷子拿到鼠标上，左键点熟食就能吃掉；
   - 空手或拿碗右键锅，也能把熟食捞出来。
6. **蘸料**：拿碗右键蘸料台上有货的小碗打一碗蘸料（右键蘸料台打开总览，从总览进补货界面放原料）。蘸料拿在**主手或副手**，用筷子吃东西时自动蘸一口；筷子夹着菜右键**桌上摆着的蘸料碗**也能蘸。
7. **备菜**：把生牛肉、生羊肉、牛脊肉、土豆、豆腐放上砧板，用铁菜刀点一下就切（土豆一刀一片）；生肉、生鱼放砧板上用擀面杖捣三下出丸子。切石机也能切片。
8. **趁热吃**：锅不在烧着的灶台或篝火上就是冷锅，吃冷锅里的东西有概率反胃。
9. **围锅取暖**：灶台烧着火、上面有锅时（锅放在点着的篝火上也算），6 格内的玩家获得生命恢复 I。
10. **整锅带走**：对着锅挖只挖锅，对着灶身挖会挖掉整个灶台；地上、篝火上的锅也能**空手 Shift + 右键**收起来。汤和菜都装在锅物品里，放下来原样都在，物品提示里写着汤底和份数。
11. **盘子**：
    - 拿盘子右键桌面或地面摆上去，一格能摆好几个（比如 5 个小碟、2 个长盘，或者混着摆）；
    - 拿食物右键盘子放菜，每一格能叠 3 样；
    - 筷子右键盘子夹走最后放上去的那样；夹着食物普通右键会吃掉，饱了也能吃；潜行右键放回食物，空筷子潜行右键才架到碗盘沿；
    - 空手右键拿起整个盘子，菜跟着走；潜行 + 空手右键一次取出一样菜；
    - 挖只挖准星对着的那个盘子；鼠标中键能连菜一起复制盘子；
    - 装了菜的盘子，物品提示里会像收纳袋一样列出里面的菜。
12. **坐**：空手右键板凳或条凳坐下，点两块凳子的交界处能坐在中间，潜行起身。两个人之间至少隔一整格。
13. **掉落**：打牛或哞菇掉 1～3 个生毛肚，还有 25% 概率掉牛脊肉（抢夺能多掉，着火时掉熟的）；打草可能掉小葱、香菜、黄豆。
14. **碗**：空碗右键锅，优先盛准星所指格子的熟菜，不足时继续从其他格子取，每碗最多 3 份。全锅没有熟菜但有汤时，盛一碗汤，对着空气右键就能喝。拿碗右键桌面能摆上去，像盘子一样放菜；装了菜的碗右键锅，会把生菜倒进锅里。
15. **饮料**：对着空气右键喝一口，一瓶 4 口，喝完剩空瓶。拿饮料右键桌面能摆上去。
16. **篝火煮锅**：把锅直接放在点着的篝火或灵魂篝火上，倒汤下菜就能煮，不用燃料。

创造模式里有单独的分类页「之晗的火锅物语」，左边能切换子类：全部、厨具、餐具、桌凳、食物。

</details>

<details>
<summary><b>How to play (English)</b></summary>

1. **Stove and pot**: right-click the top of a stove with a pot. The pot's two handles face your left and right. Pots can also sit directly on the ground or on a campfire.
2. **Broth**: right-click the pot with a water bucket (Clear), milk bucket (Rich Stock), mushroom stew (Mushroom) or lava bucket (Red Oil). In yuanyang and four-grid pots, **the broth goes into the section you are aiming at**, so each section can hold a different broth. Before changing broth, empty the pot with an empty bucket. Clear, Rich Stock and Red Oil return the corresponding filled bucket; Mushroom is discarded without returning mushroom stew, and the bucket stays empty. Any food in the pot drops out. Serving food or broth with a bowl does not empty the pot's broth.
3. **Fire**: open the stove and put in fuel. With broth in the pot and fuel in the stove, it lights and boils. Fuel is only used while raw food is cooking.
4. **Adding food**:
   - right-click the pot with food, or **Shift + right-click** it with Bamboo Chopsticks to open the pot screen and put food into the slots;
   - right-click the pot with chopsticks holding raw food to put it into the cell you are aiming at;
   - right-click the pot with a plate of food to pour all the raw food in. Cooked food stays on the plate.

   Only edible food that can still be cooked can go in. Cooked food normally cannot go back in; Ham Sausage Slices are an exception and can be heated again into Cooked Ham Sausage Slices. In divided pots every cell cooks in its own section's broth; a section without broth doesn't cook.
5. **Eating**:
   - **right-click** the pot with Bamboo Chopsticks to pick up a cooked food from the cell you are aiming at, then **hold right-click** to eat it;
   - or, in the pot screen, hold the chopsticks on your cursor and left-click cooked food to eat it;
   - right-clicking the pot with an empty hand or a bowl also takes cooked food out.
6. **Dipping sauce**: use a bowl on a stocked seasoning cup of the Sauce Station to make Dipping Sauce (right-click the station for the overview, and restock from there). Hold the sauce in **either hand** and it is dipped automatically when you eat with chopsticks; you can also right-click a **dipping sauce bowl placed on a table** with food in your chopsticks.
7. **Food prep**: put raw beef, raw mutton, beef loin, potatoes or tofu on a Cutting Board and right-click with the Iron Kitchen Knife to cut (potatoes give one slice per cut); pound raw meat or fish three times with the Rolling Pin for meatballs. The stonecutter also slices.
8. **Eat it hot**: a pot that is not on a lit stove or campfire is a cold pot. Eating from a cold pot may give you Nausea.
9. **Warm up**: a lit stove with a pot on it (or a pot on a lit campfire) gives Regeneration I to players within 6 blocks.
10. **Take the whole pot**: aim at the pot to mine only the pot; aim at the stove body to mine the whole stove. Pots on the ground or a campfire can also be picked up with **Shift + right-click on an empty hand**. The broth and food are kept in the pot item and come back when you place it. The tooltip shows the broth and the number of servings.
11. **Plates**:
    - right-click a table top or the ground with a plate to place it. One block can hold several plates (for example 5 small dishes, 2 long plates, or a mix);
    - right-click a plate with food to put it on. Each slot stacks up to 3 foods;
    - right-click a plate with chopsticks to pick up the last food placed; right-click with food in the chopsticks to eat, even when full; sneak-right-click to put the food back;
    - right-click with an empty hand to pick up the whole plate with its food; sneak + right-click with an empty hand to take out one food at a time;
    - mining only breaks the plate you are aiming at; middle-click copies a plate together with its food;
    - a plate with food lists its contents in the tooltip, like a bundle.
12. **Sitting**: right-click a stool or bench with an empty hand to sit. Click where two seats meet to sit in the middle. Sneak to stand up. Two players sit at least one full block apart.
13. **Drops**: cows and mooshrooms drop 1–3 Raw Tripe and have a 25% chance to drop Beef Loin (Looting adds more, and they drop cooked if on fire); grass may drop scallions, cilantro and soybeans.
14. **Bowls**: right-click the pot with an empty bowl to scoop up to 3 cooked food items, starting with the cell you are aiming at and continuing through the others if needed. If the whole pot has no cooked food but has broth, you get a bowl of broth, which you drink by right-clicking the air. Right-click a table top to place a bowl and put food in it like a plate; right-clicking the pot with a bowl of food pours the raw food in.
15. **Drinks**: right-click the air to take a sip; 4 sips per bottle, leaving an empty bottle. Right-click a table top to place a drink.
16. **Campfire cooking**: place the pot directly on a lit campfire or soul campfire, add broth and food, and it cooks without fuel.

In Creative mode, the mod has its own tab, "Orient's Hotpot Chronicles", with sub-categories on the left: All, Cook, Dish, Furniture, Food.

</details>

## 合成表 · Recipes

下表列出基础工作台配方；熟食通过烹饪获得，切片也可以用砧板或切石机加工。表里的「空」表示那一格不放东西。

The table lists basic crafting-table recipes. Cook food with heat; slicing also works on the cutting board or in the stonecutter. "空 / empty" means leave that slot empty.

| 物品 · Item | 配方 · Recipe | 产出 · Output |
| --- | --- | --- |
| 灶台 · Brick Stove | 上排：圆石 ×3；下排：圆石、熔炉、圆石<br>Top: 3 cobblestone; bottom: cobblestone, furnace, cobblestone | 1 |
| 高灶台 · Tall Brick Stove | 灶台 + 红砖块（无序）<br>Stove + bricks (shapeless) | 1 |
| 铁制九宫格火锅 · Iron Nine-Grid Hotpot | 一排：铁锭、炼药锅、铁锭<br>One row: iron ingot, cauldron, iron ingot | 1 |
| 铜制九宫格火锅 · Copper Nine-Grid Hotpot | 上排：铜锭、空、铜锭；下排：铜锭、炼药锅、铜锭<br>Top: copper ingot, empty, copper ingot; bottom: copper ingot, cauldron, copper ingot | 1 |
| 太极鸳鸯锅 · Taiji Yuanyang Hotpot | 一排：锭、九宫格火锅（锭在左；铜锅配铜锭，铁锅配铁锭）<br>One row: ingot, nine-grid hotpot (ingot on the left; same metal) | 1 |
| 圆心鸳鸯锅 · Round-Center Yuanyang Hotpot | 竖排：九宫格火锅在上、锭在下<br>Column: nine-grid hotpot above, ingot below | 1 |
| 直隔鸳鸯锅 · Straight-Divider Yuanyang Hotpot | 竖排：锭在上、九宫格火锅在下<br>Column: ingot above, nine-grid hotpot below | 1 |
| 田字火锅 · Four-Grid Hotpot | 一排：锭、九宫格火锅、锭<br>One row: ingot, nine-grid hotpot, ingot | 1 |
| 竹筷 · Bamboo Chopsticks | 2×2 竹子<br>2×2 bamboo | 1 |
| 蘸料台 · Sauce Station | 上排：空、空、碗；中排：空、碗、木板；下排：碗、木板、木板（铁的用铁锭）<br>Top: empty, empty, bowl; middle: empty, bowl, planks; bottom: bowl, planks, planks (iron ingots for the iron one) | 1 |
| 砧板 · Cutting Board | 一排：任意原木 ×2<br>One row: 2 logs of any kind | 2 |
| 铁菜刀 · Iron Kitchen Knife | 上排：铁锭、铁锭；下排：木棍、空<br>Top: iron ingot, iron ingot; bottom: stick, empty | 1 |
| 擀面杖 · Rolling Pin | 竖排：原木在上、木棍在下<br>Column: log above, stick below | 1 |
| 豆腐 · Tofu | 黄豆 ×3 + 水桶（无序，水桶还回来）<br>3 soybeans + water bucket (shapeless, bucket returned) | 1 |
| 香菜丸子 · Cilantro meatballs | 同种生丸子 ×2 + 香菜（无序）<br>2 raw meatballs of one kind + cilantro (shapeless) | 2 |
| 火锅桌 · Hotpot Table | 同种木板 ×8 围一圈，中间放 1 个红砖<br>8 planks of one wood type around 1 brick | 4 |
| 高火锅桌 · Tall Hotpot Table | 上排：同种木板 ×3；下排：红砖块 ×3<br>Top: 3 planks; bottom: 3 bricks | 3 |
| 板凳 · Stool | 上排：同种木板 ×3；下排：木棍、空、木棍<br>Top: 3 planks; bottom: stick, empty, stick | 3 |
| 条凳 · Bench | 上排：同种木板 ×3；下面两排：木棍、空、木棍<br>Top: 3 planks; next two rows: stick, empty, stick | 3 |
| 小碟 · Small Dish | 一排：材料、碗、材料（下界石英 / 竹子 / 红砖 / 铜锭 / 铁锭）<br>One row: material, bowl, material (nether quartz / bamboo / brick / copper ingot / iron ingot) | 2 |
| 双格盘 · Two-Slot Plate | 同材质小碟 ×2 横排<br>2 small dishes of the same material in a row | 1 |
| 三格长盘 · Three-Slot Long Plate | 同材质小碟 ×3 横排<br>3 small dishes in a row | 1 |
| 四格方盘 · Four-Slot Square Plate | 同材质小碟 2×2<br>2×2 small dishes | 1 |
| 五格长盘 · Five-Slot Long Plate | 上排：小碟、空、小碟；下排：小碟 ×3<br>Top: dish, empty, dish; bottom: 3 dishes | 1 |
| 八格大盘 · Eight-Slot Platter | 同材质小碟 ×8 围一圈，中间空<br>8 small dishes in a ring, center empty | 1 |
| 熟毛肚 · Cooked Tripe | 熔炉、烟熏炉或营火烤生毛肚<br>Smelt Raw Tripe in a furnace, smoker or campfire | 1 |
| 熟牛脊肉 · Cooked Beef Loin | 熔炉、烟熏炉或营火烤牛脊肉<br>Smelt Beef Loin in a furnace, smoker or campfire | 1 |

## 从源码构建 · Building

使用 **JDK 21**，在仓库根目录执行：

Use **JDK 21** and run from the repository root:

```sh
./gradlew :fabric:build :neoforge:build
```

多模块结构：`framework/` 为前置框架，`common/` 为共享火锅内容，`fabric/` 与 `neoforge/` 为对应加载器入口；子模组 / 数据包扩展接入详见 [docs/开放登记说明.md](docs/开放登记说明.md) 与可运行示例工程 [experiments/hotpot-submod-sample/](experiments/hotpot-submod-sample/)。

The multi-module project contains the prerequisite framework in `framework/`, shared hotpot content in `common/`, and loader entry points in `fabric/` and `neoforge/`. For add-on / data pack registration details, see [docs/开放登记说明.md](docs/开放登记说明.md) and the sample add-on project in [experiments/hotpot-submod-sample/](experiments/hotpot-submod-sample/).

## 许可证 · License

《之晗的火锅物语》（Orient's Hotpot Chronicles）采用双许可证：

- **源代码 / Source code**：[MIT License](LICENSE) — 允许按照 MIT 条款使用、修改、移植和分发代码，包括商业使用；须保留版权和许可证声明。
- **原创非代码资源 / Original non-code assets**：[CC BY-NC-SA 4.0](ASSETS_LICENSE) — 原创贴图、模型、音效等允许依照协议非商业分享和改编，须署名并遵守相同方式共享条款。

编译后的 Mod JAR 可能同时包含代码和资源，两类内容分别受对应许可证约束。Minecraft 原版及第三方素材不属于本项目可自行授权的范围，仍遵循原权利人的条款。

The project uses separate licenses:

- **Source code:** [MIT License](LICENSE). Use, modification, ports, redistribution, and commercial use are permitted subject to the MIT terms, including retention of copyright and license notices.
- **Original non-code assets:** [CC BY-NC-SA 4.0](ASSETS_LICENSE). Original textures, models, sounds, and other creative assets may be shared and adapted for noncommercial purposes under its attribution and ShareAlike terms.

A compiled mod JAR may contain both code and assets; each part retains its applicable license. Minecraft and third-party materials are excluded from these grants and remain under their respective owners' terms.

Copyright © 2026 蘧白川 / Orient (GitHub: [mryt233](https://github.com/mryt233)).

## 反馈 · Feedback

遇到 bug、有疑问或建议，欢迎告诉我：

- **GitHub Issues**：[提交反馈](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose)（有报 bug、提建议、提问三种表单）
- **B 站**：蘧白川
- **邮箱**：orientcheung233@gmail.com
- **QQ 交流群**：248314791（作者没回就是在睡觉）

Found a bug, or have a question or an idea? Let me know:

- **GitHub Issues**: [open an issue](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose) (bug report, suggestion, or question)
- **Bilibili**: 蘧白川
- **Email**: orientcheung233@gmail.com
- **QQ group**: 248314791 (if I'm not replying, I'm probably asleep)

<!-- Modrinth 尚在审核；通过审核且项目公开可访问后补链接。CurseForge / MC百科 上架后再补链接。 -->

## 作者 · Credits

蘧白川 / Orient · GitHub：[@mryt233](https://github.com/mryt233)
