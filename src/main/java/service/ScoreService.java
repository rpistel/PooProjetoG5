package service;

import model.GameState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ScoreService {
    /** Máximo de rondas poupadas que contam para a pontuação. */
    public static final int MAX_SPARED_ROUNDS = 10;
    /** Pontos por cada ponto de vida que o jogador ainda tem no fim. */
    public static final int POINTS_PER_LIFE = 5;
    /** Pontos por cada ronda poupada. */
    public static final int POINTS_PER_SPARED_ROUND = 10;

    private static final Logger LOGGER = Logger.getLogger(ScoreService.class.getName());

    private final Path highScoreFile;

    /** Cria o serviço a usar o ficheiro {@code highscore.txt} da pasta atual. */
    public ScoreService() {
        this(Paths.get("highscore.txt"));
    }

    /**
     * Cria o serviço a usar um ficheiro dado.
     * */
    public ScoreService(Path highScoreFile) {
        this.highScoreFile = Objects.requireNonNull(highScoreFile,
                "O caminho do ficheiro não pode ser nulo");
    }

    /**
     * Calcula a pontuação de uma partida, em curso ou terminada.
     */
    public int calculate(GameState state) {
        Objects.requireNonNull(state, "O estado do jogo não pode ser nulo");
        int sparedRounds = Math.max(0, MAX_SPARED_ROUNDS - state.getTurn());
        double points = state.getScore().getTotalDamage()
                + (double) POINTS_PER_LIFE * state.getPlayer().getLife()
                + (double) POINTS_PER_SPARED_ROUND * sparedRounds;
        return (int) Math.round(points * state.getDifficulty().getScoreFactor());
    }

    /** Lê o recorde guardado. Nunca lança exceções */
    public int readHighScore() {
        try {
            if (!Files.exists(highScoreFile)) {
                return 0;
            }
            String text = Files.readString(highScoreFile, StandardCharsets.UTF_8).trim();
            if (text.isEmpty()) {
                return 0;
            }
            return Math.max(0, Integer.parseInt(text));
        } catch (IOException | NumberFormatException exception) {
            LOGGER.log(Level.WARNING, "Não foi possível ler o recorde de {0} ({1}); usa-se 0.",
                    new Object[]{highScoreFile, exception.toString()});
            return 0;
        }
    }

    /**
     * Grava um recorde. Nunca lança exceções.
     *
     * @param points pontuação a guardar (valores negativos contam como 0)
     * @return {@code true} se foi gravado, {@code false} se a gravação falhou
     */
    public boolean saveHighScore(int points) {
        try {
            Path parent = highScoreFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(highScoreFile, Integer.toString(Math.max(0, points)),
                    StandardCharsets.UTF_8);
            return true;
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "Não foi possível gravar o recorde em {0} ({1}).",
                    new Object[]{highScoreFile, exception.toString()});
            return false;
        }
    }

    /** Grava a pontuação só se superar o recorde atual */
    public boolean updateHighScore(int points) {
        if (points > readHighScore()) {
            return saveHighScore(points);
        }
        return false;
    }
}
