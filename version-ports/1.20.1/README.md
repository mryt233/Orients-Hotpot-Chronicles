# Orient's Hotpot Chronicles · 之晗的火锅物语

<!-- 作者：mryt233 -->

**Minecraft 1.20.1 · Fabric / Forge · 0.4.3-beta**

[Releases / 发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [Gameplay guide / 游玩教程](https://github.com/mryt233/Orients-Hotpot-Chronicles#readme)

每个游戏环境只选一个匹配的 JAR，客户端与服务端版本一致。Fabric 还需同版 Fabric API；Forge / NeoForge 不需要。1.21.1 自带 orient_framework 0.2.4，其他版本自带 0.2.2（1.16.5 Forge 平铺在同一包中），无需另装框架。26.1 两个包各自覆盖 26.1、26.1.1 和 26.1.2，请按游戏小版本配套加载器。

升级前请备份存档。旧档中切到一半的原料在区块首次加载时会整份掉落一次，常加载区块可能在玩家到达前触发。新版多刀配方在最后一刀一次出齐。

## 安装包 · Files

| Minecraft | 最低要求 / Minimums | 文件名 / Filename | 字节 / Bytes | SHA-256 |
| --- | --- | --- | ---: | --- |
| 1.20.1 | Fabric Loader 0.14.21+ / Fabric API 0.89.0+ · Java 17+ | `orients_hotpot_chronicles-1.20.1-fabric-0.4.3-beta.jar` | 3,797,579 | `036185ca6ba75dd811aedb2da561673968c814e14e61ee413b46f18ff49b13db` |
| 1.20.1 | Forge 47.0.0+ · Java 17+ | `orients_hotpot_chronicles-1.20.1-forge-0.4.3-beta.jar` | 3,811,203 | `26db0e379f1c317386d1c085e79cf9e9559fd45d6772db1906bae0643e2a179c` |

## 验证范围

本轮六线离线构建通过，单测直接调用原版漏斗抽取方法，验证拒收保留熟度和经验、成功后补料重置。内容工程 2524 项 Java 测试、移植前置 408 项测试通过，另有 241 项工具测试和 13 项查看器测试。12 个包逐一核验元数据、前置、三语指南与采样输出。26.1 三版核对了字体接口，不代表所有加载器组合均已实测。新包未重跑游戏客户端、独立服、光影或多人联机。1.16.5 不含铜制锅盘与新版木材家具，指南按该版材料列出；该版本原版平坦世界生成曾有异常记录。

## Build and license · 构建与许可

Fabric Loom + ModDevGradle LegacyForge; JDK 17 for the build and its Java toolchain. / Fabric Loom + ModDevGradle LegacyForge；构建与 Java 工具链均使用 JDK 17。

[MIT](LICENSE) (code / 代码) · [CC BY-NC-SA 4.0](ASSETS_LICENSE) (original assets / 原创资源)

作者：mryt233
