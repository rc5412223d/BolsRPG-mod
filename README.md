# Bols RPG

繁體中文 Minecraft Fabric 26.4 RPG 伺服器模組。

## 目標功能
1. 職業：戰士、法師、弓箭手、刺客與後續轉職。
2. 成長：等級、經驗、力量、敏捷、智力、體力與屬性點。
3. 技能：職業技能、冷卻與技能升級。
4. 裝備：稀有度、隨機詞條、強化與掉落。
5. 冒險：副本、BOSS、任務、NPC、金幣、商店與玩家交易。

## 開發環境
- Minecraft 26.4
- Fabric Loader 0.20.1
- Fabric API 0.169.3+26.4
- Fabric Loom 1.19
- Gradle 9.8.0
- Java 25

## 開發狀態
目前開始建立核心骨架。未完成的系統會明確標示，不會把尚未實作的功能當成已完成。

## 預定玩家指令
- `/rpg`：指令說明
- `/rpg profile`：角色面板
- `/rpg class`：職業
- `/rpg stats`：屬性
- `/rpg skill`：技能
- `/rpg quest`：任務
- `/rpg balance`：金幣

玩家資料預計保存在伺服器的 `config/bolsrpg/`，不需要外部資料庫。

## 建置
使用 Java 25 與 Gradle 9.8.0 執行：

```bash
gradle build
```

模組 JAR 會輸出至 `build/libs/`。
