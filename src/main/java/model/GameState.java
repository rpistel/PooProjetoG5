package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameState {
    private final Player player;
    private final Boss boss;
    private final Score score;
    private final Difficulty difficulty;
    private final List<Card> table;
    private final List<Card> deck;
    private final List<Card> discard;
    private int round;
    private Phase phase;

    public GameState(Player player, Boss boss, Difficulty difficulty) {
        this.player = Objects.requireNonNull(player, "Player cannot be null");
        this.boss = Objects.requireNonNull(boss, "Boss cannot be null");
        this.score = new Score();
        this.difficulty = Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        this.table = new ArrayList<>();
        this.deck = new ArrayList<>();
        this.discard = new ArrayList<>();
        this.round = 1;
        this.phase = Phase.ACTIONS;
    }

    public Player getPlayer() { return player; }
    public Boss getBoss() { return boss; }
    public Score getScore() { return score; }
    public Difficulty getDifficulty() { return difficulty; }
    public List<Card> getTable() { return table; }
    public List<Card> getDeck() { return deck; }
    public List<Card> getDiscard() { return discard; }
    public int getRound() { return round; }
    public void setRound(int round) { this.round = Math.max(1, round); }
    public void nextRound() { round++; }
    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = Objects.requireNonNull(phase, "Phase cannot be null"); }
}
