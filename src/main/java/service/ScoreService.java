package service;

import model.GameState;
import model.Score;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class ScoreService {
    private final Path highScoreFile;

    public ScoreService() {
        this(Paths.get("highscore.txt"));
    }

    public ScoreService(Path highScoreFile) {
        this.highScoreFile = Objects.requireNonNull(highScoreFile, "High score path cannot be null");
    }

    public int calculate(GameState state) {
        Objects.requireNonNull(state, "Game state cannot be null");
        int basePoints = state.getScore().getPoints();
        int remainingLife = state.getPlayer().getLife();
        int bossBonus = state.getBoss().isAlive() ? 0 : 500;
        int roundBonus = Math.max(0, 100 - state.getRound() * 5);
        return Math.addExact(Math.addExact(basePoints, remainingLife),
                Math.addExact(bossBonus, roundBonus));
    }

    public int readHighScore() {
        try {
            if (!Files.exists(highScoreFile)) {
                return 0;
            }
            String value = Files.readString(highScoreFile, StandardCharsets.UTF_8).trim();
            return value.isEmpty() ? 0 : Integer.parseInt(value);
        } catch (IOException | NumberFormatException exception) {
            throw new IllegalStateException("Could not read high score from " + highScoreFile, exception);
        }
    }

    public void saveHighScore(int points) {
        try {
            Path parent = highScoreFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(highScoreFile, Integer.toString(Math.max(0, points)),
                    StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save high score", exception);
        }
    }

    public void save(Score score) {
        saveHighScore(score.getPoints());
    }
}
