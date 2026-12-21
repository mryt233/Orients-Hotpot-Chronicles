<!-- 作者：mryt233；繁體中文在地化，原文：mryt233。 -->
<!-- mryt233 改：2026-12-20，0.4.3-beta。 -->
# 下載、安裝與回報

## 支援的版本 {#versions}

**0.4.3-beta** 的兩個安裝包皆適用於 **Minecraft 1.21.1**，已內嵌 `orient_framework 0.2.4`，無需另裝框架。請依載入器選一個 JAR 放進 `mods`，不要同時安裝兩個。Fabric 還需要對應版本的 **Fabric API**。

| Minecraft | 載入器 | Java | 還需要裝 |
| --- | --- | --- | --- |
| **1.21.1** | **Fabric**（教程用它示範，**0.4.3-beta**） | 21 或更高 | Fabric Loader 0.15.11+、同版 **Fabric API** |
| **1.21.1** | **NeoForge**（**0.4.3-beta**） | 21 或更高 | NeoForge 21.1.186 或更高 |

其他版本的安裝條件沿用 **0.4.2-beta** 的記錄，不代表這些版本已有 0.4.3-beta 安裝包。

| Minecraft | 載入器 | Java | 還需要裝 |
| --- | --- | --- | --- |
| **1.20.1** | **Fabric**（**0.4.2-beta**） | 17 或更高 | Fabric Loader 0.14.21+、**Fabric API**（0.89.0+1.20.1 起，實測 0.89.0 與 0.92.12） |
| **1.20.1** | **Forge**（**0.4.2-beta**） | 17 或更高 | Forge 47.0.0 以上（實測 47.0.0 獨立伺服器與 47.4.28 雙端） |
| **1.16.5** | **Fabric**（**0.4.2-beta**） | 8 或更高 | Fabric Loader 0.20.1+、同版 **Fabric API**（0.42.0+1.16+ 起） |
| **1.16.5** | **Forge**（**0.4.2-beta**） | 8 或更高 | Forge 36.2.42 或更高（單包扁平雙模組宣告，內建 `orient_framework 0.2.2`） |
| **26.1 / 26.1.1 / 26.1.2** | **Fabric**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 與對應 26.1.x 小版本的 **Fabric API**（0.145.0+） |
| **26.1.2** | **NeoForge**（**0.4.2-beta**，僅 26.1.2） | 25 或更高 | NeoForge 26.1.2.71 或更高 |
| **26.2** | **Fabric / NeoForge**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 與對應 26.2 的 **Fabric API**（0.152.0+），或 NeoForge 26.2.0.57+ |
| **26.3** | **Fabric / NeoForge**（**0.4.2-beta**） | 25 或更高 | Fabric Loader 0.19.5+ 與對應 26.3 的 **Fabric API**（0.160.3+），或 NeoForge 26.3.0.76+ |

**舊存檔升級前需要注意什麼？**

升級前請先備份存檔與設定。舊砧板上切到一半的原料會在所在區塊載入時整份掉出一次，記得及時撿起。連線時，用戶端與伺服器端請使用相同的模組版本。

- 從 `0.2.2-alpha`～`0.4.1-beta` 升級到 `0.4.2-beta` 時，既有櫃式沾醬台原地升級並新增 18 格下層儲物，無需重做；舊版開口大木桶殘留的廢棄清水（`water`）會自動清理（原有豆漿、木壓板、成品及未知擴充資料完整保留）；已擺放的落地架與桌面備菜架槽位原樣保留；**懸掛備菜架**改為左右 2 鉤後，舊檔溢出物品安全掉落在架下且完整保留元件；早期 **40 種舊預設火鍋桌**遷移為通用桌時完整保留堆疊數、自訂名稱與其他元件；砧板插刀槽與去皮耗兒魚紅湯配對標記相容存檔與重啟；
- 湯底、沾醬與舊乾貨泡發廢棄設定鍵會在讀取設定時自動靜默遷移與清理，重載零警告；升級前仍建議先備份存檔。
- **1.20.4 Fabric** 仍停在舊版 0.1.1-alpha，不再維護。
- **多人連線**：用戶端與伺服器端必須使用相同版本的模組，不要混用 `0.4.3-beta` 和 `0.4.2-beta`。

## 去哪裡下載 {#download}

| 來源 | 位址 | 說明 |
| --- | --- | --- |
| **CurseForge** | <https://www.curseforge.com/minecraft/mc-mods/orients-hotpot-chronicles> | 正常用 |
| **MC 百科** | <https://www.mcmod.cn/class/32185.html> | 中文模組百科：看介紹、留言討論 |
| **GitHub Releases** | <https://github.com/mryt233/Orients-Hotpot-Chronicles/releases> | 每個版本一頁，裡面放各載入器的 jar |

**依 Minecraft 版本與載入器核對檔名**：`orients_hotpot_chronicles-1.21.1-fabric-0.4.3-beta.jar` 或 `orients_hotpot_chronicles-1.21.1-neoforge-0.4.3-beta.jar`。

## 怎麼裝 {#install}

### Fabric（1.21.1 / 1.20.1 / 1.16.5 / 26.1.x / 26.2 / 26.3）

1. 用 [Fabric Loader](https://fabricmc.net/use/) 裝出對應版本的遊戲（注意 Java 版本：`1.16.5` 用 Java 8+，`1.20.1` 用 Java 17+，`1.21.1` 用 Java 21+，`26.x` 用 Java 25+）。
2. 下載**同版本**的 [Fabric API](https://modrinth.com/mod/fabric-api)。
3. 把 Fabric API 和本模組 jar 放進 `.minecraft/mods`，啟動遊戲。（如想在模組列表裡點「設定」調數值，可順手裝上 **Mod Menu**。）

### NeoForge（1.21.1 / 26.1.2 / 26.2 / 26.3）

1. 裝好對應 Minecraft 版本的 [NeoForge](https://neoforged.net/)（1.21.1 需 21.1.186 或更高，26.1.x 僅支援 26.1.2 且需 26.1.2.71+，26.2 / 26.3 選用對應 MC 版本的 NeoForge）。
2. 把模組 NeoForge jar 放進 `mods` 資料夾，啟動遊戲。**不需要 Fabric API。**

### Forge（1.20.1 / 1.16.5）

1. 裝好對應版本的 Forge：**1.20.1** 用 [Forge 47.0.0+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html)（Java 17+，實測 47.0.0 與 47.4.28）；**1.16.5** 用 [Forge 36.2.42+](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html)（Java 8+）。
2. 把對應版本的模組 Forge jar 放進 `mods` 資料夾，啟動遊戲。**不需要 Fabric API**，也無需另裝 `orient_framework`。

裝好進創造模式物品欄，有「**之晗的火鍋物語**」一頁，左邊有「全部 / 廚具 / 餐具 / 桌凳 / 食物」小標籤幫你分類；開啟模組設定即可依喜好切換**完整模式**或**精簡模式**。

:::warn
模組已進入 **beta** 階段。從 `0.1.0-alpha.1` 等很早期舊存檔升級後東西可能遺失或變樣，**先備份存檔，最好在新存檔玩**。
:::

## 各版本有什麼不一樣 {#ports}

其他版本的安裝條件沿用 **0.4.2-beta** 的記錄，不代表這些版本已有 0.4.3-beta 安裝包。

`0.4.2-beta` 的 **1.21.1、1.20.1、1.16.5、26.1.x、26.2、26.3** 同步更新同一套核心玩法，僅存在受原版底層限制的差異：

| 項目 | 1.21.1 / 26.1.x / 26.2 / 26.3 | 1.20.1（Fabric / Forge） | 1.16.5（Fabric / Forge） |
| --- | --- | --- | --- |
| Java 與封裝 | 1.21.1 用 Java 21+；26.x 用 Java 25+；單包內嵌 `orient_framework 0.2.2` | Java 17+；單包內嵌 `orient_framework 0.2.2` | **Java 8+**；Forge 為單包扁平雙模組宣告（內建 `orient_framework 0.2.2`），Fabric 內嵌框架 |
| 銅火鍋與舊預設桌 | 完整包含銅/鐵火鍋，相容 40 張早期舊預設桌遷移 | 完整包含銅/鐵火鍋，相容 40 張早期舊預設桌遷移 | **不含銅火鍋與 40 張早期舊預設桌**（原版無銅；保留鐵火鍋、2 種通用換材質桌與適配指南） |
| 鍋裡冒的熱氣 | 白煙粒子 | 雲粒子 / 調色煙粒子（略大一點） | 原版雲 / 煙粒子適配 |
| 吃完還碗 | 讀食物自帶屬性 | 依原版與模組規則返還空碗 | 依原版與模組規則返還空碗 |
| 第三方聯動實包驗證 | 1.21.1 雙端實測農夫樂事與森羅廚藝／酒館；NeoForge 實測機械動力 `6.0.10` 四檔全通、豆腐工藝 `12.20.10.1` 核心相容通過（3 處外方配方缺口已記）；26.2 Fabric 實測 Axiom `6.1.5` 避讓；Diet / Tough As Nails 缺 1.21.1 官方正式檔僅做契約校驗；26.x 未裝第三方廚藝包 | 雙端實測農夫樂事與森羅廚藝／酒館；Forge 實測 `ldlib2 2.2.43` + `ViScriptRecipe 1.0.6.6` 8/8 通過 | Java 8 雙端兩啟冷重啟與存檔持久化通過；未做第三方實包聯動測試 |

## 回報、交流 {#feedback}

遇到 bug、有疑問或建議，歡迎告訴作者：

| 管道 | 聯絡方式 |
| --- | --- |
| **GitHub Issues** | [提交回報](https://github.com/mryt233/Orients-Hotpot-Chronicles/issues/new/choose)（報 bug、提建議、提問） |
| **QQ 交流群** | **248314791**（作者沒回就是在睡覺） |
| **B 站** | 蘧白川 |
| **電子郵件** | orientcheung233@gmail.com |
| 專案主頁 | <https://github.com/mryt233/Orients-Hotpot-Chronicles> |

**報 bug 請寫清：**
1. 遊戲版本、載入器（Fabric / Forge / NeoForge）、模組版本；
2. 做了什麼操作、哪一步出問題；
3. 最好帶截圖，崩潰帶上 `latest.log` 或崩潰報告。

模組作者：**蘧白川 / Orient**（之晗和 Orient 是同一人的中英文名）。程式碼是 MIT 授權，原創貼圖、模型是 CC BY-NC-SA 4.0。
