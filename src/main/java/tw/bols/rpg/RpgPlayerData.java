package tw.bols.rpg;

import java.util.UUID;

public final class RpgPlayerData {
    public UUID uuid;
    public String playerName = "";
    public String playerClass = "none";
    public int level = 1;
    public long experience = 0;
    public int unspentPoints = 0;
    public int strength = 1;
    public int agility = 1;
    public int intelligence = 1;
    public int vitality = 1;
    public long gold = 0;
    public long lifetimeExperience = 0;
    public long monsterKills = 0;
    public boolean starterQuestClaimed = false;
    public long lastSkillUse = 0;
    public String equippedRelic = "";
    public String equippedTalisman = "";
    public String equippedRing = "";

    public RpgPlayerData() {}
    public RpgPlayerData(UUID uuid) { this.uuid = uuid; }

    public long experienceToNextLevel() { return 100L * level * level; }

    public int addExperience(long amount) {
        if (amount <= 0) return 0;
        lifetimeExperience = saturatedAdd(lifetimeExperience, amount);
        experience = saturatedAdd(experience, amount);
        int gainedLevels = 0;
        while (level < 100 && experience >= experienceToNextLevel()) {
            experience -= experienceToNextLevel();
            level++;
            unspentPoints += 5;
            gainedLevels++;
        }
        return gainedLevels;
    }

    private static long saturatedAdd(long current, long amount) {
        return current > Long.MAX_VALUE - amount ? Long.MAX_VALUE : current + amount;
    }

    public String classDisplayName() {
        return switch (playerClass) {
            case "warrior" -> "戰士";
            case "mage" -> "法師";
            case "archer" -> "弓箭手";
            case "assassin" -> "刺客";
            default -> "尚未選擇";
        };
    }
}
