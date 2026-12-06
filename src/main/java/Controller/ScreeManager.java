package Controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Difficulty;
import model.GameState;
import service.ScoreService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;

/**
 Troca de ecrã. Carrega o ficheiro FXML de cada ecrã, entrega ao controller o
 que ele precisa e coloca o resultado na janela. Os controllers usam-no para
 navegar sem se conhecerem uns aos outros.
 */
public class ScreenManager {
    private static final String STYLESHEET = "/style.css";

    private final Stage stage;
    private final ScoreService scoreService;
    private Scene scene;

    /**
     Cria o gestor de ecrãs.
     @param stage        janela principal
     @param scoreService serviço partilhado pela aplicação para o recorde
     */
    public ScreenManager(Stage stage, ScoreService scoreService) {
        this.stage = Objects.requireNonNull(stage, "A janela não pode ser nula");
        this.scoreService = Objects.requireNonNull(scoreService, "O ScoreService não pode ser nulo");
    }

    /** Mostra o menu inicial (e a escolha da dificuldade). */
    public void showMenu() {
        FXMLLoader loader = load("/main-menu.fxml");
        MenuController controller = loader.getController();
        controller.init(this, scoreService);
        show(loader.getRoot());
    }

    /**
     Começa uma nova partida e mostra o ecrã de jogo.
     @param difficulty nível de dificuldade escolhido
     */
    public void showBattle(Difficulty difficulty) {
        FXMLLoader loader = load("/battle.fxml");
        BattleController controller = loader.getController();
        controller.init(this, scoreService, difficulty);
        show(loader.getRoot());
    }

    /**
     Mostra o ecrã de resultado de uma partida terminada
     */
    public void showResult(GameState state) {
        FXMLLoader loader = load("/result.fxml");
        ResultController controller = loader.getController();
        controller.init(this, scoreService, state);
        show(loader.getRoot());
    }

    private FXMLLoader load(String resource) {
        URL url = ScreenManager.class.getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Ficheiro de ecrã não encontrado: " + resource);
        }
        FXMLLoader loader = new FXMLLoader(url);
        try {
            loader.load();
        } catch (IOException exception) {
            throw new UncheckedIOException("Não foi possível carregar " + resource, exception);
        }
        return loader;
    }

    private void show(Parent root) {
        if (scene == null) {
            scene = new Scene(root, 1200, 760);
            URL css = ScreenManager.class.getResource(STYLESHEET);
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }
}
