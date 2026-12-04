package service;

import exception.InvalidMoveException;
import model.Card;
import model.GameState;
import model.Phase;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class GameEngine {
    private static final int HAND_SIZE = 6;

    private final GameState state;
    private final DeckService deckService;
    private final DiceService diceService;
    private final CombatService combatService;
    private final ScoreService scoreService;

    private int rollResult;
    private int lastBossDamage;
    private boolean started;

    public GameEngine(GameState state, DeckService deckService, DiceService diceService,
                      CombatService combatService, ScoreService scoreService) {
        this.state = Objects.requireNonNull(state, "Game state cannot be null");
        this.deckService = Objects.requireNonNull(deckService, "Deck service cannot be null");
        this.diceService = Objects.requireNonNull(diceService, "Dice service cannot be null");
        this.combatService = Objects.requireNonNull(combatService, "Combat service cannot be null");
        this.scoreService = Objects.requireNonNull(scoreService, "Score service cannot be null");
    }

    public void startGame() {
        if (started || state.getPhase() == Phase.GAME_OVER) {
            throw new IllegalStateException("The game has already started or ended");
        }
        if (state.getDeck().isEmpty() && state.getDiscard().isEmpty()
                && state.getPlayer().getHand().isEmpty()) {
            state.getDeck().addAll(deckService.createDeck());
        }
        drawToHandSize();
        if (state.getPlayer().getHand().size() != HAND_SIZE) {
            throw new IllegalStateException("The game must start with a 6-card hand");
        }
        started = true;
        startTurn();
    }

    public void discardCards(List<Card> cards) throws InvalidMoveException {
        requirePlayerChoice();
        validateSelectedCards(cards, 1, rollResult);
        lastBossDamage = 0;
        removeFromHand(cards);
        state.getDiscard().addAll(cards);
        drawReplacements(cards.size());
        completeTurn();
    }

    public int playCombo(List<Card> cards) throws InvalidMoveException {
        requirePlayerChoice();
        validateSelectedCards(cards, 1, rollResult);
        combatService.validateAttack(cards);

        lastBossDamage = 0;
        removeFromHand(cards);
        state.getDiscard().addAll(cards);
        drawReplacements(cards.size());

        int damage = combatService.calculateDamage(cards, state.getBoss(), state.getDifficulty());
        state.getBoss().takeDamage(damage);
        state.getScore().add(damage * 10);
        completeTurn();
        return damage;
    }

    public boolean checkEnd() {
        if (!state.getBoss().isAlive() || !state.getPlayer().isAlive()) {
            finishGame();
            return true;
        }
        return false;
    }

    public int getRollResult() {
        return rollResult;
    }

    public int getLastBossDamage() {
        return lastBossDamage;
    }

    public GameState getState() {
        return state;
    }

    private void startTurn() {
        state.setPhase(Phase.WAITING_FOR_ROLL);
        rollResult = diceService.roll();
        if (rollResult < 1 || rollResult > 6) {
            throw new IllegalStateException("Dice roll must be between 1 and 6");
        }
        state.setPhase(Phase.PLAYER_CHOICE);
    }

    private void completeTurn() {
        state.setPhase(Phase.WAITING_FOR_ROLL);
        if (state.getBoss().isAlive()) {
            lastBossDamage = state.getBoss().getDamage();
            state.getPlayer().takeDamage(lastBossDamage);
            state.getBoss().changeElement();
        }
        if (checkEnd()) {
            return;
        }
        state.nextTurn();
        startTurn();
    }

    private void validateSelectedCards(List<Card> cards, int minimum, int maximum)
            throws InvalidMoveException {
        if (cards == null || cards.size() < minimum || cards.size() > maximum) {
            throw new InvalidMoveException("Select between " + minimum + " and " + maximum + " cards");
        }
        Set<Card> uniqueCards = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Card card : cards) {
            if (card == null || !state.getPlayer().getHand().contains(card)) {
                throw new InvalidMoveException("Every selected card must be in your hand");
            }
            if (!uniqueCards.add(card)) {
                throw new InvalidMoveException("A card cannot be selected more than once");
            }
        }
    }

    private void removeFromHand(List<Card> cards) throws InvalidMoveException {
        for (Card card : cards) {
            if (!state.getPlayer().removeCard(card)) {
                throw new InvalidMoveException("A selected card is no longer in your hand");
            }
        }
    }

    private void drawToHandSize() {
        drawReplacements(HAND_SIZE - state.getPlayer().getHand().size());
    }

    private void drawReplacements(int count) {
        deckService.draw(count, state).forEach(state.getPlayer()::addCard);
        if (state.getPlayer().getHand().size() != HAND_SIZE) {
            throw new IllegalStateException("Unable to refill the player's hand to 6 cards");
        }
    }

    private void finishGame() {
        state.setPhase(Phase.GAME_OVER);
        int finalScore = scoreService.calculate(state);
        if (finalScore > scoreService.readHighScore()) {
            scoreService.saveHighScore(finalScore);
        }
    }

    private void requirePlayerChoice() throws InvalidMoveException {
        if (!started || state.getPhase() != Phase.PLAYER_CHOICE) {
            throw new InvalidMoveException("A player choice is not available right now");
        }
    }
}
