package service;

import exception.InvalidMoveException;
import model.Card;
import model.Fase;
import model.GameState;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class GameEngine {
    /** Número de cartas na mão (a mesa) em todos os momentos. */
    public static final int HAND_SIZE = 6;

    private final GameState state;
    private final DeckService deckService;
    private final DiceService diceService;
    private final CombatService combatService;
    private final ScoreService scoreService;
    private boolean started;

    /**
     * Cria o motor de uma partida.
     * -  estado inicial da partida
     * -  serviço do baralho
     * -  serviço do dado
     * -  serviço de combate
     * -  serviço de pontuação
     */
    public GameEngine(GameState state, DeckService deckService, DiceService diceService,
                      CombatService combatService, ScoreService scoreService) {
        this.state = Objects.requireNonNull(state, "O estado do jogo não pode ser nulo");
        this.deckService = Objects.requireNonNull(deckService, "O DeckService não pode ser nulo");
        this.diceService = Objects.requireNonNull(diceService, "O DiceService não pode ser nulo");
        this.combatService = Objects.requireNonNull(combatService, "O CombatService não pode ser nulo");
        this.scoreService = Objects.requireNonNull(scoreService, "O ScoreService não pode ser nulo");
    }

    /**
     * Começa a partida: cria o baralho, dá as seis cartas e fica à espera do dado.
     */
    public void startGame() {
        if (started || state.getFase() == Fase.GAME_OVER) {
            throw new IllegalStateException("A partida já começou ou já terminou");
        }
        state.getDeck().addAll(deckService.createDeck());
        drawReplacements(HAND_SIZE);
        started = true;
        state.setFase(Fase.WAITING_FOR_ROLL);
    }

    /**
     * Lança o dado; o resultado passa a ser o número de pontos de ação da ronda.
     */
    public int rollDice() throws InvalidMoveException {
        requireStarted();
        if (state.getFase() == Fase.GAME_OVER) {
            throw new InvalidMoveException("O jogo já terminou.");
        }
        if (state.getFase() != Fase.WAITING_FOR_ROLL) {
            throw new InvalidMoveException("Já lançaste o dado nesta ronda.");
        }
        int roll = diceService.roll();
        if (roll < 1 || roll > DiceService.FACES) {
            throw new IllegalStateException("O dado tem de dar um valor entre 1 e " + DiceService.FACES);
        }
        state.setRoll(roll);
        state.setActionPoints(roll);
        state.setFase(Fase.PLAYER_CHOICE);
        return roll;
    }

    /**
     * Descarta cartas e compra outras para as substituir. Cada carta custa um
     * ponto de ação. A ronda continua, a não ser que os pontos se esgotem.
     * @param cards cartas a descartar (entre 1 e os pontos de ação que restam)
     * @throws InvalidMoveException se a jogada não for permitida
     */
    public void discardCards(List<Card> cards) throws InvalidMoveException {
        requirePlayerChoice();
        validateSelectedCards(cards);
        state.setLastBossDamage(0);
        moveToDiscardAndRefill(cards);
        state.setActionPoints(state.getActionPoints() - cards.size());
        if (state.getActionPoints() == 0) {
            completeRound();
        }
    }

    /**
     * Joga cartas como ataque ao boss. Cada carta custa um ponto de ação. As
     * cartas jogadas são substituídas e a ronda termina.
     *
     * @param cards cartas a jogar (entre 1 e os pontos de ação que restam)
     * @return o dano causado ao boss
     * @throws InvalidMoveException se a jogada não for permitida
     */
    public int playCombo(List<Card> cards) throws InvalidMoveException {
        requirePlayerChoice();
        validateSelectedCards(cards);
        combatService.validateAttack(cards);

        int damage = combatService.calculateDamage(cards, state.getBoss(), state.getDifficulty());
        state.setLastBossDamage(0);
        moveToDiscardAndRefill(cards);
        state.setActionPoints(state.getActionPoints() - cards.size());
        state.getBoss().takeDamage(damage);
        state.getScore().addDamage(damage);
        completeRound();
        return damage;
    }

    /**
     * Termina a ronda sem gastar mais pontos de ação (que se perdem).
     *
     * @throws InvalidMoveException se o dado ainda não foi lançado ou o jogo acabou
     */
    public void endRound() throws InvalidMoveException {
        requirePlayerChoice();
        state.setLastBossDamage(0);
        completeRound();
    }

    /**
     * Verifica se a partida terminou e, na primeira vez que termina, fecha-a:
     * calcula a pontuação final e atualiza o recorde.
     * @return {@code true} se o boss ou o jogador já não têm vida
     */
    public boolean checkEnd() {
        if (state.getFase() == Fase.GAME_OVER) {
            return true;
        }
        if (state.getBoss().isAlive() && state.getPlayer().isAlive()) {
            return false;
        }
        finishGame();
        return true;
    }

    //Indica se a partida já terminou, sem alterar nada
    public boolean isGameOver() {
        return state.getFase() == Fase.GAME_OVER;
    }

    // Estado da partida
    public GameState getState() {
        return state;
    }

    private void completeRound() {
        if (state.getBoss().isAlive()) {
            state.setLastBossDamage(state.getBoss().getDamage());
            state.getPlayer().takeDamage(state.getBoss().getDamage());
            state.getBoss().changeElement();
        }
        if (checkEnd()) {
            return;
        }
        state.nextTurn();
        state.setRoll(0);
        state.setActionPoints(0);
        state.setFase(Fase.WAITING_FOR_ROLL);
    }

    private void finishGame() {
        state.setFase(Fase.GAME_OVER);
        state.setActionPoints(0);
        int finalScore = scoreService.calculate(state);
        state.setFinalScore(finalScore);
        state.setNewHighScore(scoreService.updateHighScore(finalScore));
    }

    private void requireStarted() throws InvalidMoveException {
        if (!started) {
            throw new InvalidMoveException("A partida ainda não começou.");
        }
    }

    private void requirePlayerChoice() throws InvalidMoveException {
        requireStarted();
        switch (state.getFase()) {
            case GAME_OVER -> throw new InvalidMoveException("O jogo já terminou.");
            case WAITING_FOR_ROLL ->
                    throw new InvalidMoveException("Lança o dado antes de jogar ou descartar cartas.");
            default -> { }
        }
    }

    private void validateSelectedCards(List<Card> cards) throws InvalidMoveException {
        if (cards == null || cards.isEmpty()) {
            throw new InvalidMoveException("Seleciona pelo menos uma carta.");
        }
        if (cards.size() > state.getActionPoints()) {
            throw new InvalidMoveException("Só tens " + state.getActionPoints()
                    + (state.getActionPoints() == 1 ? " ponto" : " pontos")
                    + " de ação. Cada carta gasta um ponto.");
        }
        Set<Card> unique = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Card card : cards) {
            if (card == null || !state.getPlayer().getHand().contains(card)) {
                throw new InvalidMoveException("Todas as cartas escolhidas têm de estar na tua mão.");
            }
            if (!unique.add(card)) {
                throw new InvalidMoveException("Não podes escolher a mesma carta duas vezes.");
            }
        }
    }

    private void moveToDiscardAndRefill(List<Card> cards) {
        for (Card card : cards) {
            state.getPlayer().removeCard(card);
        }
        state.getDiscard().addAll(cards);
        drawReplacements(cards.size());
    }

    private void drawReplacements(int count) {
        deckService.draw(count, state).forEach(state.getPlayer()::addCard);
        if (state.getPlayer().getHand().size() != HAND_SIZE) {
            throw new IllegalStateException("Não foi possível manter a mão com " + HAND_SIZE + " cartas");
        }
    }
}
