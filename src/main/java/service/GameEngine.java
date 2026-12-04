package service;

import exception.InvalidMoveException;
import model.Card;
import model.GameState;
import model.Phase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameEngine {
    private static final int ACTIONS_PER_ROUND = 3;
    private static final int HAND_SIZE = 5;

    private final GameState state;
    private final DeckService deckService;
    private final DiceService diceService;
    private final CombatService combatService;
    private final ScoreService scoreService;

    private int actionPoints;
    private boolean roundStarted;

    public GameEngine(GameState state, DeckService deckService, DiceService diceService,
                      CombatService combatService, ScoreService scoreService) {
        this.state = Objects.requireNonNull(state, "Game state cannot be null");
        this.deckService = Objects.requireNonNull(deckService, "Deck service cannot be null");
        this.diceService = Objects.requireNonNull(diceService, "Dice service cannot be null");
        this.combatService = Objects.requireNonNull(combatService, "Combat service cannot be null");
        this.scoreService = Objects.requireNonNull(scoreService, "Score service cannot be null");
    }

    public void startRound() {
        if (state.getPhase() == Phase.GAME_OVER || (roundStarted && state.getPhase() != Phase.WAITING_FOR_ROLL)) {
            throw new IllegalStateException("A new round cannot start in the current game phase");
        }

        if (state.getDeck().isEmpty() && state.getDiscard().isEmpty()
                && state.getPlayer().getHand().isEmpty() && state.getTable().isEmpty()) {
            state.getDeck().addAll(deckService.createDeck());
        }

        drawToHandSize();
        actionPoints = ACTIONS_PER_ROUND;
        state.setPhase(Phase.ACTIONS);
        roundStarted = true;
    }

    public void playCard(Card card) throws InvalidMoveException {
        requireActionsPhase();
        requireAction();
        if (state.getTable().size() >= 3) {
            throw new InvalidMoveException("An attack can contain at most 3 cards");
        }
        if (!state.getPlayer().getHand().contains(card)) {
            throw new InvalidMoveException("The selected card is not in your hand");
        }

        List<Card> proposedCombo = new ArrayList<>(state.getTable());
        proposedCombo.add(card);
        combatService.validateAttack(proposedCombo);
        state.getPlayer().removeCard(card);
        state.getTable().add(card);
        actionPoints--;
    }

    public void discardCard(Card card) throws InvalidMoveException {
        requireActionsPhase();
        requireAction();
        if (!state.getPlayer().removeCard(card)) {
            throw new InvalidMoveException("The selected card is not in your hand");
        }
        state.getDiscard().add(card);
        actionPoints--;
        drawToHandSize();
    }

    public int attack() throws InvalidMoveException {
        requireActionsPhase();
        combatService.validateAttack(state.getTable());
        int damage = combatService.calculateDamage(state.getTable(), state.getBoss(), state.getDifficulty());
        damage += diceService.roll();
        state.getBoss().takeDamage(damage);
        state.getScore().add(damage * 10);
        discardCombo();

        if (state.getBoss().isAlive()) {
            endRound();
        } else {
            finishGame();
        }
        return damage;
    }

    public void endRound() throws InvalidMoveException {
        requireActionsPhase();
        state.setPhase(Phase.WAITING_FOR_ROLL);
        discardCombo();
        bossAttack();
        if (checkEnd()) {
            return;
        }
        state.nextRound();
        startRound();
    }

    public boolean checkEnd() {
        if (!state.getBoss().isAlive() || !state.getPlayer().isAlive()) {
            finishGame();
            return true;
        }
        return false;
    }

    public int getActionPoints() {
        return actionPoints;
    }

    public GameState getState() {
        return state;
    }

    private void bossAttack() {
        int roll = diceService.roll();
        int damage = Math.max(1, state.getBoss().getDamage() + roll - 3);
        state.getPlayer().takeDamage(damage);
        state.getBoss().changeElement();
    }

    private void drawToHandSize() {
        int cardsNeeded = HAND_SIZE - state.getPlayer().getHand().size();
        if (cardsNeeded > 0) {
            deckService.draw(cardsNeeded, state).forEach(state.getPlayer()::addCard);
        }
    }

    private void discardCombo() {
        state.getDiscard().addAll(state.getTable());
        state.getTable().clear();
    }

    private void finishGame() {
        state.setPhase(Phase.GAME_OVER);
        int finalScore = scoreService.calculate(state);
        if (finalScore > scoreService.readHighScore()) {
            scoreService.saveHighScore(finalScore);
        }
    }

    private void requireActionsPhase() throws InvalidMoveException {
        if (state.getPhase() != Phase.ACTIONS) {
            throw new InvalidMoveException("Actions are only allowed during a player turn");
        }
    }

    private void requireAction() throws InvalidMoveException {
        if (actionPoints <= 0) {
            throw new InvalidMoveException("No action points remain");
        }
    }
}
