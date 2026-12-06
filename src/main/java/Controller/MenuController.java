package Controller;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import model.Difficulty;
import service.ScoreService;

/**
 Controller do menu inicial: botões Jogar e Sair, recorde guardado e escolha
 da dificuldade. Não contém regras de jogo.
 */
public class MenuController {
    @FXML private VBox mainPane;
    @FXML private VBox difficultyPane;
    @FXML private Label highScoreLabel;

    private ScreenManager screens;

    /** Criado pelo {@code FXMLLoader}; só fica pronto depois de {@link #init}. */
    public MenuController() {
        // os componentes são injetados pelo FXMLLoader
    }

    /**
     Liga o controller ao resto da aplicação e mostra o recorde.
     @param screens      gestor de ecrãs, para navegar
     @param scoreService serviço de onde se lê o recorde
     */
    void init(ScreenManager screens, ScoreService scoreService) {
        this.screens = screens;
        highScoreLabel.setText("Recorde: " + scoreService.readHighScore());
        showMainPane();
    }

    @FXML
    private void onPlay() {
        mainPane.setVisible(false);
        mainPane.setManaged(false);
        difficultyPane.setVisible(true);
        difficultyPane.setManaged(true);
    }

    @FXML
    private void onQuit() {
        mainPane.getScene().getWindow().hide();
    }

    @FXML
    private void onBack() {
        showMainPane();
    }

    @FXML
    private void onEasy() {
        screens.showBattle(Difficulty.EASY);
    }

    @FXML
    private void onNormal() {
        screens.showBattle(Difficulty.NORMAL);
    }

    @FXML
    private void onHard() {
        screens.showBattle(Difficulty.HARD);
    }

    private void showMainPane() {
        mainPane.setVisible(true);
        mainPane.setManaged(true);
        difficultyPane.setVisible(false);
        difficultyPane.setManaged(false);
    }
}
