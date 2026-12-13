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
    public boolean starterQuestClaimed = false;
    public long lastSkillUse = 0;

    public RpgPlayerData() {}
    public RpgPlayerData(UUID uuid) { this.uuid = uuid; }

    public long experienceToNextLevel() { return 100L * level * level; }

    public void addExperience(long amount) {
        if (amount <= 0) return;
        lifetimeExperience = Math.min(Long.MAX_VALUE - amount, lifetimeExperience) + amount;
        experience = Math.min(Long.MAX_VALUE - amount, experience) + amount;
        while (level < 100 && experience >= experienceToNextLevel()) {
            experience -= experienceToNextLevel();
            level++;
            unspentPoints += 5;
        }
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
