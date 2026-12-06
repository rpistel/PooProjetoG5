package controller;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import model.Difficulty;
import model.GameState;
import service.ScoreService;

/**
 * Controller do ecrã de resultado: mostra vitória ou derrota, a pontuação e o
 * recorde, e permite voltar ao menu ou jogar de novo.
 */
public class ResultController {
    @FXML private Label titleLabel;
    @FXML private Label detailLabel;
    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private Label recordLabel;

    private ScreenManager screens;
    private Difficulty difficulty;

    /** Criado pelo {@code FXMLLoader}; só fica pronto depois de {@link #init}. */
    public ResultController() {
        // os componentes são injetados pelo FXMLLoader
    }

    /**
     * Liga o controller e preenche o ecrã com o resultado da partida. A
     * pontuação final vem do estado do jogo, já calculada pelo motor.
     *
     * @param screens      gestor de ecrãs, para navegar
     * @param scoreService serviço de onde se lê o recorde
     * @param state        estado final da partida
     */
    void init(ScreenManager screens, ScoreService scoreService, GameState state) {
        this.screens = screens;
        this.difficulty = state.getDifficulty();
        boolean victory = !state.getBoss().isAlive();
        titleLabel.setText(victory ? "Vitória!" : "Derrota");
        titleLabel.getStyleClass().add(victory ? "result-victory" : "result-defeat");
        detailLabel.setText(victory
                ? "Derrotaste o boss na ronda " + state.getTurn() + " (" + difficulty.label() + ")."
                : "O boss venceu na ronda " + state.getTurn() + " (" + difficulty.label() + ").");
        scoreLabel.setText("PONTUAÇÃO · " + state.getFinalScore());
        highScoreLabel.setText("RECORDE · " + scoreService.readHighScore());
        recordLabel.setVisible(state.isNewHighScore());
        recordLabel.setManaged(state.isNewHighScore());
    }

    @FXML
    private void onPlayAgain() {
        screens.showBattle(difficulty);
    }

    @FXML
    private void onBackToMenu() {
        screens.showMenu();
    }
}