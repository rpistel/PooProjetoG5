package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceTest {
    @Test
    void attackCardDamageScalesModeratelyWithValue() {
        assertEquals(6, new AttackCard(Element.WATER, 1).baseDamage());
        assertEquals(11, new AttackCard(Element.WATER, 6).baseDamage());
    }

    @Test
    void difficultiesProvideDistinctSurvivalAndBossStats() {
        assertEquals(120, Difficulty.EASY.getPlayerLife());
        assertEquals(80, Difficulty.EASY.getBossLife());
        assertEquals(12, Difficulty.EASY.getBossDamage());

        assertEquals(100, Difficulty.NORMAL.getPlayerLife());
        assertEquals(100, Difficulty.NORMAL.getBossLife());
        assertEquals(16, Difficulty.NORMAL.getBossDamage());

        assertEquals(100, Difficulty.HARD.getPlayerLife());
        assertEquals(130, Difficulty.HARD.getBossLife());
        assertEquals(20, Difficulty.HARD.getBossDamage());
    }
}
