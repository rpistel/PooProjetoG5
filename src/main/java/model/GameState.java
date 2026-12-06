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
    private Fase phase;

    public GameState(Player player, Boss boss, Difficulty difficulty) {
        this.player = Objects.requireNonNull(player, "Player cannot be null");
        this.boss = Objects.requireNonNull(boss, "Boss cannot be null");
        this.score = new Score();
        this.difficulty = Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        this.deck = new ArrayList<>();
        this.discard = new ArrayList<>();
        this.turn = 1;
        this.phase = Fase.WAITING_FOR_ROLL;
    }

    public Player getPlayer() { return player; }
    public Boss getBoss() { return boss; }
    public Score getScore() { return score; }
    public Difficulty getDifficulty() { return difficulty; }
    public List<Card> getDeck() { return deck; }
    public List<Card> getDiscard() { return discard; }
    public int getTurn() { return turn; }
    public void setTurn(int turn) { this.turn = Math.max(1, turn); }
    public void nextTurn() { turn++; }
    public Fase getPhase() { return phase; }
    public void setPhase(Fase phase) { this.phase = Objects.requireNonNull(phase, "Fase cannot be null"); }
}
