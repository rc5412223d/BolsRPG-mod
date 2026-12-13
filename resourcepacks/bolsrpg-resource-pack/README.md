# BolsRPG 資源包（Minecraft Java 26.4）

此資源包只負責飾品外觀。真正的物品識別、裝備欄、玩家屬性加成與資料保存由伺服器端 BolsRPG 模組處理。

## 設計

- 使用原版物品作為載體，不註冊新的物品 ID。
- 伺服器物品會設定 `minecraft:item_model`，分別指向 `bolsrpg:relic`、`bolsrpg:talisman`、`bolsrpg:ring`。
- `assets/bolsrpg/items/` 的定義檔會選取對應的模型與原創 PNG 貼圖。
- 伺服器端模組以原版 `custom_data` 識別飾品；不能只靠名稱判斷物品。
- 26.4 資源包格式為 104。

## 飾品

| 指令 ID | 外觀 | 屬性加成 |
| --- | --- | --- |
| `relic` | 古代遺物 | 智力 +2、體力 +1 |
| `talisman` | 海潮護符 | 敏捷 +2、體力 +2 |
| `ring` | 星光戒指 | 力量 +1、敏捷 +1 |

## 安裝

1. 將 ZIP 放入客戶端的 `resourcepacks` 資料夾。
2. 在 Minecraft「選項 → 資源包」啟用 BolsRPG 資源包。
3. 伺服器管理員可把同一個 ZIP 放到可直接下載的 HTTPS 位址，再設定伺服器資源包 URL 與 SHA-1，讓玩家加入時收到下載提示。

> 注意：這個 ZIP 是獨立資源包，不能只把它放在模組 JAR 裡就期待原版客戶端自動下載。伺服器的 resource-pack 設定需要實際下載網址和 SHA-1。
