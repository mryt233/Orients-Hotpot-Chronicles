<!-- 作者：mryt233，2026-12-26，mryt233 改 -->
# Orient's Hotpot Chronicles · 之晗的火锅物语

**Minecraft 26.3 · Fabric / NeoForge · 0.4.3-beta-hotfix1**

[发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [游玩教程](https://github.com/mryt233/Orients-Hotpot-Chronicles#readme)

## 更新说明

这次热修基于 0.4.3-beta。双方都支持新通道时，每条同步配方都有独立长度。客户端跳过无法解析的单条配方后，还可以读取后面的正常配方。服务端合成规则保持不变。

建议客户端和服务端一起更新。连接旧版时仍支持原同步格式。新版客户端遇到空气或空原料集合时会尝试跳过异常配方。如果无法确认下一条配方的位置，指南或查询可能暂时缺少后续内容。旧客户端仍按旧版方式读取。

## 安装

请先备份存档，退出游戏并关闭要更新的服务器。使用 Java 25 或更高版本。根据 Minecraft 版本选择匹配的加载器，替换 `mods` 中原有的火锅包，只保留一份。Orient Framework 0.2.2 已内嵌。选择安装的加载器启动游戏。

- [Fabric Loader](https://fabricmc.net/use/installer/) 0.19.5+ 需要安装匹配游戏版本的 [Fabric API](https://modrinth.com/mod/fabric-api) 0.160.3+。
- [NeoForge](https://neoforged.net/) 选对应游戏版本的加载器。26.3.0.76+。无需 Fabric API。

| 文件 | 字节 | SHA-256 |
| --- | ---: | --- |
| `orients_hotpot_chronicles-26.3-fabric-0.4.3-beta-hotfix1.jar` | 4,010,108 | `e12fb14268d505b8d8ac343127c17f45f6eab4a686a485bf4cb747153b6d01b0` |
| `orients_hotpot_chronicles-26.3-neoforge-0.4.3-beta-hotfix1.jar` | 3,859,742 | `4348c6e148b1945fb25a3f3963c15269ed7e25a5358295a10716e12c168bb088` |

## 构建与验证

JDK 25、Fabric Loom 和 ModDevGradle。通过 543 项自动化测试。本机测试使用 Fabric Loader 0.20.1、Fabric API 0.170.0 和 NeoForge 26.3.0.117。仅 Fabric 运行图形客户端并验证模拟异常、单人进世界和重载。未在反馈者的整合包或远程服务器上复验。

[MIT](LICENSE)（代码） · [CC BY-NC-SA 4.0](ASSETS_LICENSE)（原创资源）
