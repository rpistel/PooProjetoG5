package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameState {
    private final Player player;
    private final Boss boss;
    private final Score score;
    private final Difficulty difficulty;
    private final List<Card> deck;
    private final List<Card> discard;
    private int turn;
    private Fase fase;
    private int roll;
    private int actionPoints;
    private int lastBossDamage;
    private int finalScore;
    private boolean newHighScore;

    /**
     * Cria o estado inicial de uma partida: ronda 1, à espera do lançamento do dado.
     */
    public GameState(Player player, Boss boss, Difficulty difficulty) {
        this.player = Objects.requireNonNull(player, "O jogador não pode ser nulo");
        this.boss = Objects.requireNonNull(boss, "O boss não pode ser nulo");
        this.difficulty = Objects.requireNonNull(difficulty, "A dificuldade não pode ser nula");
        this.score = new Score();
        this.deck = new ArrayList<>();
        this.discard = new ArrayList<>();
        this.turn = 1;
        this.fase = Fase.WAITING_FOR_ROLL;
    }

    public Player getPlayer() { return player; }

    public Boss getBoss() { return boss; }

    /** Obtém a pontuação em curso (dano total) */
    public Score getScore() { return score; }

    /** Obtém o nível de dificuldade */
    public Difficulty getDifficulty() { return difficulty; }

    public List<Card> getDeck() { return deck; }

    public List<Card> getDiscard() { return discard; }

    /** Obtém o número da ronda atual, a começar em 1 */
    public int getTurn() { return turn; }

    /** Avança para a ronda seguinte. */
    public void nextTurn() { turn++; }

    public Fase getFase() { return fase; }

    public void setFase(Fase fase) {
        this.fase = Objects.requireNonNull(fase, "A fase não pode ser nula");
    }

    /** Obtém o resultado do dado nesta ronda, ou 0 se ainda não foi lançado */
    public int getRoll() { return roll; }

    /**
     * Regista o resultado do dado.
     *
     * @param roll valor do dado, ou 0 para limpar
     */
    public void setRoll(int roll) { this.roll = roll; }

    /** Obtém os pontos de ação que ainda restam nesta ronda */
    public int getActionPoints() { return actionPoints; }

    /**
     * Define os pontos de ação disponíveis.
     *
     * @param actionPoints pontos de ação (não negativos)
     */
    public void setActionPoints(int actionPoints) {
        this.actionPoints = Math.max(0, actionPoints);
    }

    public int getLastBossDamage() { return lastBossDamage; }

    /**
     * Regista o dano do último contra-ataque.
     *
     * @param lastBossDamage dano causado pelo boss
     */
    public void setLastBossDamage(int lastBossDamage) { this.lastBossDamage = lastBossDamage; }

    /** Obtém a pontuação final, calculada uma só vez no fim da partida */
    public int getFinalScore() { return finalScore; }

    /**
     * Regista a pontuação final.
     * @param finalScore pontuação final da partida
     */
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }

    /** Obtém {@code true} se a pontuação final superou o recorde */
    public boolean isNewHighScore() { return newHighScore; }

    /** Regista se a pontuação final superou o recorde */
    public void setNewHighScore(boolean newHighScore) { this.newHighScore = newHighScore; }
}
