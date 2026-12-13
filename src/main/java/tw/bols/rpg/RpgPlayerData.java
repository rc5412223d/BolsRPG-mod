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

    /**
     * Repairs data loaded from older or manually edited JSON files.
     * The level cap and the maximum number of earned stat points are enforced here.
     */
    public void normalize(UUID expectedUuid) {
        uuid = expectedUuid;
        playerName = playerName == null ? "" : playerName.strip();
        if (playerName.length() > 16) playerName = playerName.substring(0, 16);

        if (!"none".equals(playerClass)
                && !"warrior".equals(playerClass)
                && !"mage".equals(playerClass)
                && !"archer".equals(playerClass)
                && !"assassin".equals(playerClass)) {
            playerClass = "none";
        }

        level = Math.max(1, Math.min(100, level));
        experience = Math.max(0L, experience);
        unspentPoints = Math.max(0, Math.min(495, unspentPoints));
        strength = Math.max(1, Math.min(496, strength));
        agility = Math.max(1, Math.min(496, agility));
        intelligence = Math.max(1, Math.min(496, intelligence));
        vitality = Math.max(1, Math.min(496, vitality));
        gold = Math.max(0L, gold);
        lifetimeExperience = Math.max(0L, lifetimeExperience);
        monsterKills = Math.max(0L, monsterKills);
        lastSkillUse = Math.max(0L, lastSkillUse);

        equippedRelic = "relic".equals(equippedRelic) ? equippedRelic : "";
        equippedTalisman = "talisman".equals(equippedTalisman) ? equippedTalisman : "";
        equippedRing = "ring".equals(equippedRing) ? equippedRing : "";

        // Bring any valid stored overflow forward to the correct level.
        while (level < 100 && experience >= experienceToNextLevel()) {
            experience -= experienceToNextLevel();
            level++;
            unspentPoints = Math.min(495, unspentPoints + 5);
        }
        if (level >= 100) experience = 0L;
    }

    public long experienceToNextLevel() {
        return 100L * level * level;
    }

    public int addExperience(long amount) {
        if (amount <= 0) return 0;
        lifetimeExperience = saturatedAdd(lifetimeExperience, amount);
        if (level >= 100) {
            experience = 0L;
            return 0;
        }

        experience = saturatedAdd(experience, amount);
        int gainedLevels = 0;
        while (level < 100 && experience >= experienceToNextLevel()) {
            experience -= experienceToNextLevel();
            level++;
            unspentPoints = Math.min(495, unspentPoints + 5);
            gainedLevels++;
        }
        if (level >= 100) experience = 0L;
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
