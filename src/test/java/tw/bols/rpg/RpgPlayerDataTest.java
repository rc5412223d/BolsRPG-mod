package tw.bols.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;
import org.junit.jupiter.api.Test;

final class RpgPlayerDataTest {
    @Test
    void awardsFivePointsForFirstLevelUp() {
        RpgPlayerData data = new RpgPlayerData(UUID.randomUUID());

        int gainedLevels = data.addExperience(100);

        assertEquals(1, gainedLevels);
        assertEquals(2, data.level);
        assertEquals(0L, data.experience);
        assertEquals(5, data.unspentPoints);
        assertEquals(400L, data.experienceToNextLevel());
        assertEquals(100L, data.lifetimeExperience);
    }

    @Test
    void carriesExperienceAcrossMultipleLevels() {
        RpgPlayerData data = new RpgPlayerData(UUID.randomUUID());

        int gainedLevels = data.addExperience(500);

        assertEquals(2, gainedLevels);
        assertEquals(3, data.level);
        assertEquals(0L, data.experience);
        assertEquals(10, data.unspentPoints);
        assertEquals(500L, data.lifetimeExperience);
    }

    @Test
    void stopsLevelingAndExperienceAtLevelCap() {
        RpgPlayerData data = new RpgPlayerData(UUID.randomUUID());
        data.level = 99;
        data.experience = 100L * 99 * 99 - 1L;

        assertEquals(1, data.addExperience(1));
        assertEquals(100, data.level);
        assertEquals(0L, data.experience);
        assertEquals(5, data.unspentPoints);

        assertEquals(0, data.addExperience(5_000));
        assertEquals(0L, data.experience);
        assertEquals(5_001L, data.lifetimeExperience);
    }

    @Test
    void saturatesLifetimeExperienceInsteadOfOverflowing() {
        RpgPlayerData data = new RpgPlayerData(UUID.randomUUID());
        data.lifetimeExperience = Long.MAX_VALUE - 5L;

        data.addExperience(10L);

        assertEquals(Long.MAX_VALUE, data.lifetimeExperience);
        assertEquals(10L, data.experience);
    }

    @Test
    void normalizesInvalidPlayerDataAndPromotesStoredOverflow() {
        UUID expectedUuid = UUID.randomUUID();
        RpgPlayerData data = new RpgPlayerData(UUID.randomUUID());
        data.uuid = UUID.randomUUID();
        data.playerName = null;
        data.playerClass = null;
        data.level = 0;
        data.experience = 500L;
        data.unspentPoints = -20;
        data.strength = 0;
        data.agility = 9_999;
        data.intelligence = -4;
        data.vitality = 0;
        data.gold = -1L;
        data.lifetimeExperience = -2L;
        data.monsterKills = -3L;
        data.lastSkillUse = -1L;
        data.equippedRelic = "ring";
        data.equippedTalisman = "talisman";
        data.equippedRing = "unknown";

        data.normalize(expectedUuid);

        assertEquals(expectedUuid, data.uuid);
        assertEquals("", data.playerName);
        assertEquals("none", data.playerClass);
        assertEquals(3, data.level);
        assertEquals(0L, data.experience);
        assertEquals(10, data.unspentPoints);
        assertEquals(1, data.strength);
        assertEquals(496, data.agility);
        assertEquals(1, data.intelligence);
        assertEquals(1, data.vitality);
        assertEquals(0L, data.gold);
        assertEquals(0L, data.lifetimeExperience);
        assertEquals(0L, data.monsterKills);
        assertEquals(0L, data.lastSkillUse);
        assertEquals("", data.equippedRelic);
        assertEquals("talisman", data.equippedTalisman);
        assertEquals("", data.equippedRing);
        assertNotNull(data.classDisplayName());
    }
}
