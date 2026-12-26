<!-- 作者：mryt233，2026-12-26，mryt233 改 -->
# Orient's Hotpot Chronicles · 之晗的火锅物语

**Minecraft 26.1、26.1.1、26.1.2 · Fabric / NeoForge · 0.4.3-beta-hotfix1**

[发布页](https://github.com/mryt233/Orients-Hotpot-Chronicles/releases) · [游玩教程](https://github.com/mryt233/Orients-Hotpot-Chronicles#readme)

## 更新说明

这次热修基于 0.4.3-beta。双方都支持新通道时，每条同步配方都有独立长度。客户端跳过无法解析的单条配方后，还可以读取后面的正常配方。服务端合成规则保持不变。

建议客户端和服务端一起更新。连接旧版时仍支持原同步格式。新版客户端遇到空气或空原料集合时会尝试跳过异常配方。如果无法确认下一条配方的位置，指南或查询可能暂时缺少后续内容。旧客户端仍按旧版方式读取。

## 安装

请先备份存档，退出游戏并关闭要更新的服务器。使用 Java 25 或更高版本。根据 Minecraft 版本选择匹配的加载器，替换 `mods` 中原有的火锅包，只保留一份。Orient Framework 0.2.2 已内嵌。选择安装的加载器启动游戏。

- [Fabric Loader](https://fabricmc.net/use/installer/) 0.19.5+ 需要安装匹配游戏版本的 [Fabric API](https://modrinth.com/mod/fabric-api) 0.145.0+。
- [NeoForge](https://neoforged.net/) 选对应游戏版本的加载器。26.1 用 26.1.0.19-beta 起，26.1.1 用 26.1.1.15-beta 起，26.1.2 用 26.1.2.71 起。无需 Fabric API。

| 文件 | 字节 | SHA-256 |
| --- | ---: | --- |
| `orients_hotpot_chronicles-26.1-fabric-0.4.3-beta-hotfix1.jar` | 4,018,352 | `51d0dc19d955707087a811849a6781091b075c6d563a28fbbd350fccedd0b8f1` |
| `orients_hotpot_chronicles-26.1-neoforge-0.4.3-beta-hotfix1.jar` | 3,869,744 | `a308abcc0e3559b25fa6219a9c5b6bf5c3a14d70fbc271d893e8eef3ed961879` |

## 构建与验证

JDK 25、Fabric Loom 和 ModDevGradle。通过 541 项自动化测试。本机回环服使用 Fabric Loader 0.19.5 与 0.20.1，以及 NeoForge 26.1.0.19-beta、26.1.1.15-beta、26.1.2.126。未运行本系列图形客户端。未在反馈者的整合包或远程服务器上复验。

[MIT](LICENSE)（代码） · [CC BY-NC-SA 4.0](ASSETS_LICENSE)（原创资源）
