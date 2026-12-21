# Orient's Hotpot Chronicles · 之晗的火锅物语

<!-- 作者：mryt233 -->

**Minecraft 1.16.5 · Fabric / Forge · 0.4.3-beta**

[Releases / 发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [Gameplay guide / 游玩教程](https://github.com/mryt233/Orients-Hotpot-Chronicles#readme)

每个游戏环境只选一个匹配的 JAR，客户端与服务端版本一致。Fabric 还需同版 Fabric API；Forge / NeoForge 不需要。1.21.1 自带 orient_framework 0.2.4，其他版本自带 0.2.2（1.16.5 Forge 平铺在同一包中），无需另装框架。26.1 两个包各自覆盖 26.1、26.1.1 和 26.1.2，请按游戏小版本配套加载器。

升级前请备份存档。旧档中切到一半的原料在区块首次加载时会整份掉落一次，常加载区块可能在玩家到达前触发。新版多刀配方在最后一刀一次出齐。

## 安装包 · Files

| Minecraft | 最低要求 / Minimums | 文件名 / Filename | 字节 / Bytes | SHA-256 |
| --- | --- | --- | ---: | --- |
| 1.16.5 | Fabric Loader 0.20.1+ / Fabric API 0.42.0+1.16+ · Java 8+ | `orients_hotpot_chronicles-1.16.5-fabric-0.4.3-beta.jar` | 3,161,250 | `962e63a055b24aa6c55195c5fc532ef72044afc53799d3e7a6aac73ccf5b399a` |
| 1.16.5 | Forge 36.2.42–36.x · Java 8+ | `orients_hotpot_chronicles-1.16.5-forge-0.4.3-beta.jar` | 3,260,081 | `d1d9bc065d23abee90e29a0ca9ece4c25b995995463b2e1ec1bf9bb9dbcb5d89` |

## 验证范围

本轮六线离线构建通过，单测直接调用原版漏斗抽取方法，验证拒收保留熟度和经验、成功后补料重置。内容工程 2524 项 Java 测试、移植前置 408 项测试通过，另有 241 项工具测试和 13 项查看器测试。12 个包逐一核验元数据、前置、三语指南与采样输出。26.1 三版核对了字体接口，不代表所有加载器组合均已实测。新包未重跑游戏客户端、独立服、光影或多人联机。1.16.5 不含铜制锅盘与新版木材家具，指南按该版材料列出；该版本原版平坦世界生成曾有异常记录。

## Build and license · 构建与许可

JDK 17 for Gradle; Java 8 for compilation, tests and the game. / Gradle 用 JDK 17；编译、测试与游戏使用 Java 8。

[MIT](LICENSE) (code / 代码) · [CC BY-NC-SA 4.0](ASSETS_LICENSE) (original assets / 原创资源)

作者：mryt233
