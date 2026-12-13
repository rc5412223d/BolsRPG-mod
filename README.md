# BolsRPG

繁體中文 Minecraft Fabric 26.4 RPG 伺服器模組。此專案採用**伺服器端模組 + 客戶端資源包**架構：玩家不需要安裝 BolsRPG 模組，只需接受伺服器資源包即可顯示自訂飾品外觀。

## 目前已實作

- 角色資料：職業、等級、經驗、力量、敏捷、智力、體力、金幣；讀取玩家 JSON 時會檢查並修復超出範圍的欄位。
- 成長：玩家擊敗敵對分類生物可獲得 RPG 經驗（包含不繼承 Monster 類別的敵對生物）；升級獲得屬性點。
- 經濟：金幣餘額、玩家轉帳、管理員發放。
- 新手委託：累積 RPG 經驗後領取金幣與經驗。
- 飾品：古代遺物、海潮護符、星光戒指。沿用原版物品 ID，透過 `minecraft:item_model` 顯示資源包外觀，伺服器以 `custom_data` 識別。
- 裝備欄：遺物、護符、戒指各一格；玩家可裝備、卸下，並保存至伺服器 JSON。死亡重生後會重新套用屬性。
- 屬性面板：顯示基礎屬性與已裝備飾品加成。

技能效果、完整戰鬥計算、隨機掉落、副本、NPC、商店與交易介面仍在後續開發，不會把尚未完成的功能標示成已完成。

## 環境

- Minecraft Java 26.4
- Fabric Loader 0.20.1
- Fabric API 0.169.3+26.4
- Fabric Loom 1.19.7
- Gradle 9.8.0
- Java 25

## 安裝

1. 將模組 JAR 放入伺服器的 `mods/` 資料夾。
2. 從本專案 `resourcepacks/bolsrpg-resource-pack/` 取得資源包，或使用建置輸出的 `BolsRPG-resource-pack-26.4.zip`。
3. 玩家可以手動啟用資源包；正式伺服器可將 ZIP 放在 HTTPS 直連網址，並在 `server.properties` 設定 `resource-pack`、`resource-pack-sha1`，需要強制下載時再設定 `require-resource-pack=true`。
4. 玩家不需要安裝 BolsRPG 客戶端模組；資源包是呈現自訂模型所必需。

## 指令

- `/rpg`：指令說明
- `/rpg profile`：角色資料
- `/rpg stats`：屬性（含飾品加成）
- `/rpg equipment`：飾品裝備欄
- `/rpg equip relic|talisman|ring`：手持對應飾品後裝備
- `/rpg unequip relic|talisman|ring`：卸下飾品
- `/rpg class warrior|mage|archer|assassin`：選擇職業
- `/rpg allocate strength|agility|intelligence|vitality <點數>`：分配屬性
- `/rpg quest`、`/rpg quest claim`：新手委託
- `/rpg balance`：查看金幣
- `/rpg pay <玩家> <數量>`：玩家轉帳
- `/rpg admin item <玩家> relic|talisman|ring`：管理員發放飾品
- `/rpg admin xp <玩家> <數量>`、`/rpg admin gold <玩家> <數量>`：管理員指令

## 玩家資料

玩家資料保存在伺服器的 `config/bolsrpg/players.json`，不需要外部資料庫。伺服器停止時會再保存一次。

## 建置與輸出

使用 Java 25 與 Gradle 9.8.0 執行：

```bash
gradle build --no-daemon
```

成功後會輸出：
- 模組 JAR：`build/libs/`
- 資源包 ZIP：`build/distributions/BolsRPG-resource-pack-26.4.zip`
- CI 會執行角色資料／升級單元測試，並驗證資源包 JSON、PNG CRC、模型／貼圖引用與 ZIP 完整性。
