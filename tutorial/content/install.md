<!-- mryt233 改（2026-12-09）：按 0.4.2-beta 六版本十二包同步发布口径更新。 -->
# 下载、安装与反馈

## 支持的版本 {#versions}

最新版 **0.4.2-beta** 同步支持 **Minecraft 1.21.1、1.20.1、1.16.5、26.1.x、26.2 与 26.3** 共六大版本线（12 个安装包）。除 `1.16.5 Forge` 采用单包扁平双模组声明（内置 `orient_framework 0.2.2`）外，其余 11 个 jar 均**内嵌前置框架 `orient_framework 0.2.2`**，无需另行下载框架，下载对应版本和加载器的单个 jar 直接放进 `mods` 就行：

| Minecraft | 加载器 | Java | 还需要装 |
| --- | --- | --- | --- |
| **1.21.1** | **Fabric**（教程用它演示，**0.4.2-beta**） | 21 或更高 | Fabric Loader 0.15.11+、同版 **Fabric API**（最低实测 0.101.2+1.21.1 / 0.116.14+1.21.1） |
| **1.21.1** | **NeoForge**（**0.4.2-beta**） | 21 或更高 | NeoForge 21.1.186 或更高 |
| **1.20.1** | **Fabric**（**0.4.2-beta**） | 17 或更高 | Fabric Loader 0.14.21+、**Fabric API**（0.89.0+1.20.1 起，实测 0.89.0 与 0.92.12） |
| **1.20.1** | **Forge**（**0.4.2-beta**） | 17 或更高 | Forge 47.0.0 以上（实测 47.0.0 独立服与 47.4.28 双端） |
| **1.16.5** | **Fabric**（**0.4.2-beta**） | 8 或更高 | Fabric Loader 0.20.1+、同版 **Fabric API**（0.42.0+1.16+ 起） |
| **1.16.5** | **Forge**（**0.4.2-beta**） | 8 或更高 | Forge 36.2.42 或更高（单包扁平双模组声明，内置 `orient_framework 0.2.2`） |
| **26.1 / 26.1.1 / 26.1.2** | **Fabric**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 与对应 26.1.x 小版本的 **Fabric API**（0.145.0+） |
| **26.1.2** | **NeoForge**（**0.4.2-beta**，仅 26.1.2） | 25 或更高 | NeoForge 26.1.2.71 或更高 |
| **26.2** | **Fabric / NeoForge**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 与对应 26.2 的 **Fabric API**（0.152.0+），或 NeoForge 26.2.0.57+ |
| **26.3** | **Fabric / NeoForge**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 与对应 26.3 的 **Fabric API**（0.160.3+），或 NeoForge 26.3.0.76+ |

:::tip
**本教程用 1.21.1 Fabric 演示。** `0.4.2-beta` 的六大版本线核心玩法、耗儿鱼全链、双款蘸料台与 18 格下层储物、灶台火闸、野生植株群系分布与倍率、配方索引提速、砧板插刀收纳、空手烫伤、备菜架规则与容量策略、共享食材标签、工艺、小游戏、换材质桌架与配置保持同步；其中 **1.16.5** 因原版无铜及 1.17+ 木材，不包含铜火锅、1.17+ 材质与早期 40 张旧预设火锅桌（保留铁火锅、9 种材质蘸料台、2 种通用换材质桌及适配裁剪后的三语指南）。其余受原版底层限制的差异见下面「[各版本有什么不一样](#ports)」。
:::

- **旧版存档与配置自动兼容**：
  - 从 `0.2.2-alpha`～`0.4.1-beta` 升级到 `0.4.2-beta` 时，既有柜式蘸料台原地升级并新增 18 格下层储物，无需重做；旧版开口大木桶残留的废弃清水（`water`）会自动清理（原有豆浆、木压板、成品及未知扩展数据完整保留）；已放置的落地架与桌面备菜架槽位原样保留；**悬挂备菜架**改为左右 2 钩后，旧档溢出物品安全掉落在架下且完整保留组件；早期 **40 种旧预设火锅桌**迁移为通用桌时完整保留堆叠数、自定义名称与其他组件；砧板插刀槽与去皮耗儿鱼红汤配对标记兼容存档与重启；
  - 汤底、蘸料与旧干货泡发废弃配置键会在读取配置时自动静默迁移与清理，重载零警告；升级前仍建议先备份存档。
- **1.20.4 Fabric** 仍停在旧版 0.1.1-alpha，不再维护。
- **多人联机要求**：`0.4.2-beta` 包含耗儿鱼与双款蘸料台/下层储物、灶台火闸状态、野生植株倍率、备菜架数据包规则与容量策略同步，**客户端和服务端必须使用同版本 `0.4.2-beta` jar**，不可与 `0.4.1-beta` 或更旧版本混连。

## 去哪里下载 {#download}

| 来源 | 地址 | 说明 |
| --- | --- | --- |
| **CurseForge** | <https://www.curseforge.com/minecraft/mc-mods/orients-hotpot-chronicles> | 正常用 |
| **MC 百科** | <https://www.mcmod.cn/class/32185.html> | 中文模组百科：看介绍、留言讨论 |
| **GitHub Releases** | <https://github.com/mryt233/Orients-Hotpot-Chronicles/releases> | 每个版本一页，里面放各加载器的 jar |

**下载认准两点：Minecraft 版本、加载器。** 文件名里写着，比如 `orients_hotpot_chronicles-1.21.1-fabric-0.4.2-beta.jar`、`orients_hotpot_chronicles-1.21.1-neoforge-0.4.2-beta.jar`、`orients_hotpot_chronicles-1.16.5-forge-0.4.2-beta.jar`、`orients_hotpot_chronicles-26.3-fabric-0.4.2-beta.jar`，选错版本进不去游戏。

## 怎么装 {#install}

### Fabric（1.21.1 / 1.20.1 / 1.16.5 / 26.1.x / 26.2 / 26.3）

1. 用 [Fabric Loader](https://fabricmc.net/use/) 装出对应版本的游戏（注意 Java 版本：`1.16.5` 用 Java 8+，`1.20.1` 用 Java 17+，`1.21.1` 用 Java 21+，`26.x` 用 Java 25+）。
2. 下载**同版本**的 [Fabric API](https://modrinth.com/mod/fabric-api)。
3. 把 Fabric API 和本模组 jar 放进 `.minecraft/mods`，启动游戏。（如想在模组列表里点「配置」调数值，可顺手装上 **Mod Menu**。）

### NeoForge（1.21.1 / 26.1.2 / 26.2 / 26.3）

1. 装好对应 Minecraft 版本的 [NeoForge](https://neoforged.net/)（1.21.1 需 21.1.186 或更高，26.1.x 仅支持 26.1.2 且需 26.1.2.71+，26.2 / 26.3 选用对应 MC 版本的 NeoForge）。
2. 把模组 NeoForge jar 放进 `mods` 文件夹，启动游戏。**不需要 Fabric API。**

### Forge（1.20.1 / 1.16.5）

1. 装好对应版本的 Forge：**1.20.1** 用 [Forge 47.0.0+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html)（Java 17+，实测 47.0.0 与 47.4.28）；**1.16.5** 用 [Forge 36.2.42+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html)（Java 8+）。
2. 把对应版本的模组 Forge jar 放进 `mods` 文件夹，启动游戏。**不需要 Fabric API**，也无需另装 `orient_framework`。

装好进创造模式物品栏，有「**之晗的火锅物语**」一页，左边有「全部 / 厨具 / 餐具 / 桌凳 / 食物」小标签帮你分类；打开模组设置即可按喜好切换**完整模式**或**精简模式**。

:::warn
模组已进入 **beta** 阶段。从 `0.1.0-alpha.1` 等很早期旧存档升级后东西可能丢失或变样，**先备份存档，最好在新存档玩**。
:::

## 各版本有什么不一样 {#ports}

`0.4.2-beta` 的 **1.21.1、1.20.1、1.16.5、26.1.x、26.2、26.3** 同步更新同一套核心玩法，仅存在受原版底层限制的差异：

| 项目 | 1.21.1 / 26.1.x / 26.2 / 26.3 | 1.20.1（Fabric / Forge） | 1.16.5（Fabric / Forge） |
| --- | --- | --- | --- |
| Java 与封装 | 1.21.1 用 Java 21+；26.x 用 Java 25+；单包内嵌 `orient_framework 0.2.2` | Java 17+；单包内嵌 `orient_framework 0.2.2` | **Java 8+**；Forge 为单包扁平双模组声明（内置 `orient_framework 0.2.2`），Fabric 内嵌框架 |
| 铜火锅与旧预设桌 | 完整包含铜/铁火锅，兼容 40 张早期旧预设桌迁移 | 完整包含铜/铁火锅，兼容 40 张早期旧预设桌迁移 | **不含铜火锅与 40 张早期旧预设桌**（原版无铜；保留铁火锅、2 种通用换材质桌与适配指南） |
| 锅里冒的热气 | 白烟粒子 | 云粒子 / 调色烟粒子（略大一点） | 原版云 / 烟粒子适配 |
| 吃完还碗 | 读食物自带属性 | 照原版与模组规则返还空碗 | 照原版与模组规则返还空碗 |
| 第三方联动实包验证 | 1.21.1 双端实测农夫乐事与森罗厨艺/酒馆；NeoForge 实测机械动力 `6.0.10` 四档全通、豆腐工艺 `12.20.10.1` 核心兼容通过（3 处外方配方缺口已记）；26.2 Fabric 实测 Axiom `6.1.5` 避让；Diet / Tough As Nails 缺 1.21.1 官方正式档仅做契约校验；26.x 未装第三方厨艺包 | 双端实测农夫乐事与森罗厨艺/酒馆；Forge 实测 `ldlib2 2.2.43` + `ViScriptRecipe 1.0.6.6` 8/8 通过 | Java 8 双端两启冷重启与存档持久化通过；未做第三方实包联动测试 |

## 反馈、交流 {#feedback}

遇到 bug、有疑问或建议，欢迎告诉作者：

| 渠道 | 联系方式 |
| --- | --- |
| **GitHub Issues** | [提交反馈](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose)（报 bug、提建议、提问） |
| **QQ 交流群** | **248314791**（作者没回就是在睡觉） |
| **B 站** | 蘧白川 |
| **邮箱** | orientcheung233@gmail.com |
| 项目主页 | <https://github.com/mryt233/Orients-Hotpot-Chronicles> |

**报 bug 请写清：**
1. 游戏版本、加载器（Fabric / Forge / NeoForge）、模组版本；
2. 做了什么操作、哪一步出问题；
3. 最好带截图，崩溃带上 `latest.log` 或崩溃报告。

模组作者：**蘧白川 / Orient**（之晗和 Orient 是同一人的中英文名）。代码是 MIT 许可证，原创贴图、模型是 CC BY-NC-SA 4.0。
