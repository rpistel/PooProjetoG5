package service;

import model.AttackCard;
import model.Boss;
import model.Card;
import model.Difficulty;
import model.Element;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatServiceTest {
    private final CombatService combatService = new CombatService();

    @Test
    void sameElementAsBossDealsHalfDamage() {
        Boss boss = new Boss(100, Element.WATER, 10);
        List<Card> cards = List.of(new AttackCard(Element.WATER, 1));

        assertEquals(0.5, Element.WATER.damageMultiplierAgainst(Element.WATER));
        assertEquals(3, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
    }

    @Test
    void mixedAttackOnlyDealsDamageForTheAdvantagedElement() {
        Boss boss = new Boss(100, Element.WATER, 10);
        List<Card> cards = List.of(
                new AttackCard(Element.THUNDER, 1),
                new AttackCard(Element.FIRE, 6));

        assertEquals(9, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
    }

    @Test
    void mixedElementsCannotFormACombo() {
        List<Card> cards = List.of(
                new AttackCard(Element.THUNDER, 3),
                new AttackCard(Element.FIRE, 3));

        assertTrue(combatService.findCombo(cards).isEmpty());
    }

    @Test
    void winningElementCardsCanFormAComboInMixedAttack() {
        Boss boss = new Boss(100, Element.WATER, 10);
        List<Card> cards = List.of(
                new AttackCard(Element.THUNDER, 2),
                new AttackCard(Element.THUNDER, 2),
                new AttackCard(Element.FIRE, 6));

        assertEquals(27, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
    }
}
