import controller.ScreenManager;
import javafx.application.Application;
import javafx.stage.Stage;
import service.ScoreService;

public class Main extends Application {

    public Main() {
        // sem estado para inicializar
    }

    /** Arranca a aplicação JavaFX */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Combo Shift");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setFullScreen(true);
        ScreenManager screens = new ScreenManager(stage, new ScoreService());
        screens.showMenu();
        stage.show();
    }
}