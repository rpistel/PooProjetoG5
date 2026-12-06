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
        List<Card> cards = List.of(new AttackCard(Element.WATER, 6));

        assertEquals(0.5, Element.WATER.damageMultiplierAgainst(Element.WATER));
        assertEquals(3, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
    }

    @Test
    void mixedAttackOnlyDealsDamageForTheAdvantagedElement() {
        Boss boss = new Boss(100, Element.WATER, 10);
        List<Card> cards = List.of(
                new AttackCard(Element.THUNDER, 1),
                new AttackCard(Element.FIRE, 6));

        assertEquals(2, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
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

        assertEquals(8, combatService.calculateDamage(cards, boss, Difficulty.NORMAL));
    }

    @Test
    void comboPreviewOnlyShowsComboFromTheWinningElement() {
        Boss boss = new Boss(100, Element.WATER, 10);
        List<Card> winningElementCombo = List.of(
                new AttackCard(Element.THUNDER, 2),
                new AttackCard(Element.THUNDER, 2),
                new AttackCard(Element.FIRE, 3));
        List<Card> losingElementCombo = List.of(
                new AttackCard(Element.THUNDER, 2),
                new AttackCard(Element.FIRE, 3),
                new AttackCard(Element.FIRE, 3));

        assertEquals(CombatService.SAME_ELEMENT,
                combatService.findComboForAttack(winningElementCombo, boss).orElseThrow());
        assertTrue(combatService.findComboForAttack(losingElementCombo, boss).isEmpty());
    }
}
