package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceTest {
    @Test
    void attackCardDamageEqualsDisplayedValue() {
        for (int value = Card.MIN_VALUE; value <= Card.MAX_VALUE; value++) {
            assertEquals(value, new AttackCard(Element.WATER, value).baseDamage());
        }
    }

    @Test
    void difficultyOnlyChangesBossHealth() {
        assertEquals(100, Difficulty.EASY.getPlayerLife());
        assertEquals(60, Difficulty.EASY.getBossLife());
        assertEquals(16, Difficulty.EASY.getBossDamage());
        assertEquals(1.0, Difficulty.EASY.getMultiplier());
        assertEquals(1.0, Difficulty.EASY.getScoreFactor());

        assertEquals(100, Difficulty.NORMAL.getPlayerLife());
        assertEquals(80, Difficulty.NORMAL.getBossLife());
        assertEquals(16, Difficulty.NORMAL.getBossDamage());
        assertEquals(1.0, Difficulty.NORMAL.getMultiplier());
        assertEquals(1.0, Difficulty.NORMAL.getScoreFactor());

        assertEquals(100, Difficulty.HARD.getPlayerLife());
        assertEquals(100, Difficulty.HARD.getBossLife());
        assertEquals(16, Difficulty.HARD.getBossDamage());
        assertEquals(1.0, Difficulty.HARD.getMultiplier());
        assertEquals(1.0, Difficulty.HARD.getScoreFactor());
    }
}
