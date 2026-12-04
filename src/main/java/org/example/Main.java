package org.example;

import exception.InvalidMoveException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import model.Boss;
import model.Card;
import model.Difficulty;
import model.Element;
import model.GameState;
import model.Player;
import service.CombatService;
import service.DeckService;
import service.DiceService;
import service.GameEngine;
import service.ScoreService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main extends Application {
    private final ScoreService scoreService = new ScoreService();
    private final List<ToggleButton> cardButtons = new ArrayList<>();

    private Stage primaryStage;
    private Button restartButton;
    private Button discardButton;
    private Button comboButton;
    private Label turnLabel;
    private Label difficultyLabel;
    private Label rollLabel;
    private Label rollHintLabel;
    private Label playerHealthLabel;
    private Label bossHealthLabel;
    private Label bossElementLabel;
    private Label scoreLabel;
    private Label highScoreLabel;
    private Label statusLabel;
    private ProgressBar playerHealthBar;
    private ProgressBar bossHealthBar;
    private HBox handPane;
    private TextArea battleLog;

    private GameState state;
    private GameEngine engine;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Combo Shift");
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        showMainMenu();
        stage.show();
    }

    private void showMainMenu() {
        primaryStage.setMinWidth(820);
        primaryStage.setWidth(1000);
        primaryStage.setHeight(800);
        BorderPane root = menuRoot();
        Label title = styledLabel("COMBO SHIFT",
                "-fx-text-fill: #f8fafc; -fx-font-size: 42px; -fx-font-weight: bold;");
        Label subtitle = styledLabel("Build elemental combos. Defeat the boss.",
                "-fx-text-fill: #94a3b8; -fx-font-size: 16px;");
        Button startButton = menuButton("Start Game", "#2563eb");
        Button quitButton = menuButton("Quit", "#475569");
        startButton.setOnAction(event -> showDifficultySelection());
        quitButton.setOnAction(event -> primaryStage.close());

        VBox menu = new VBox(18, title, subtitle, startButton, quitButton);
        menu.setAlignment(Pos.CENTER);
        root.setCenter(menu);
        primaryStage.setScene(new Scene(root, 1000, 800));
    }

    private void showDifficultySelection() {
        BorderPane root = menuRoot();
        Label title = styledLabel("CHOOSE DIFFICULTY",
                "-fx-text-fill: #f8fafc; -fx-font-size: 30px; -fx-font-weight: bold;");
        Label subtitle = styledLabel("Choose your challenge to begin.",
                "-fx-text-fill: #94a3b8; -fx-font-size: 15px;");
        Button easyButton = menuButton("Easy", "#15803d");
        Button mediumButton = menuButton("Medium", "#2563eb");
        Button hardButton = menuButton("Hard", "#b91c1c");
        Button backButton = menuButton("Back", "#475569");
        easyButton.setOnAction(event -> startNewGame(Difficulty.EASY));
        mediumButton.setOnAction(event -> startNewGame(Difficulty.MEDIUM));
        hardButton.setOnAction(event -> startNewGame(Difficulty.HARD));
        backButton.setOnAction(event -> showMainMenu());

        VBox menu = new VBox(16, title, subtitle, easyButton, mediumButton, hardButton, backButton);
        menu.setAlignment(Pos.CENTER);
        root.setCenter(menu);
        primaryStage.setScene(new Scene(root, 1000, 800));
    }

    private BorderPane menuRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: #0b1220; -fx-font-family: 'Segoe UI';");
        return root;
    }

    private Button menuButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefSize(240, 50);
        button.setStyle("-fx-background-color: " + color
                + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        return button;
    }

    private BorderPane createLayout() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #0b1220; -fx-font-family: 'Segoe UI';");

        restartButton = new Button("Restart game");
        restartButton.setOnAction(event -> showMainMenu());
        restartButton.setStyle("-fx-background-color: #334155; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 8;");

        scoreLabel = styledLabel("Score: 0",
                "-fx-text-fill: #f8fafc; -fx-font-size: 18px; -fx-font-weight: bold;");
        highScoreLabel = styledLabel("Best: 0",
                "-fx-text-fill: #facc15; -fx-font-size: 16px; -fx-font-weight: bold;");
        turnLabel = styledLabel("Turn 1", "-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");
        difficultyLabel = styledLabel("", "-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");
        Label title = styledLabel("COMBO SHIFT",
                "-fx-text-fill: #f8fafc; -fx-font-size: 19px; -fx-font-weight: bold;");
        HBox gameInfo = new HBox(10,
                turnLabel, styledLabel("·", "-fx-text-fill: #64748b;"), difficultyLabel);
        gameInfo.setAlignment(Pos.CENTER);
        VBox titleBox = new VBox(3, title, gameInfo);
        titleBox.setAlignment(Pos.CENTER);
        HBox headerActions = new HBox(14, highScoreLabel, restartButton);
        headerActions.setAlignment(Pos.CENTER_RIGHT);
        BorderPane header = new BorderPane();
        header.setLeft(scoreLabel);
        header.setCenter(titleBox);
        header.setRight(headerActions);
        BorderPane.setMargin(header, new Insets(0, 0, 18, 0));
        root.setTop(header);

        bossElementLabel = new Label();
        bossHealthLabel = styledLabel("", "-fx-text-fill: #e2e8f0; -fx-font-size: 15px;");
        HBox bossSummary = new HBox(16, bossElementLabel, bossHealthLabel);
        bossSummary.setAlignment(Pos.CENTER);
        bossHealthBar = new ProgressBar(1);
        bossHealthBar.setPrefWidth(460);
        bossHealthBar.setMaxWidth(460);
        bossHealthBar.setStyle("-fx-accent: #dc2626;");
        VBox bossPanel = new VBox(10, bossSummary, bossHealthBar);
        bossPanel.setAlignment(Pos.CENTER);

        handPane = new HBox(10);
        handPane.setAlignment(Pos.CENTER);
        Label handTitle = styledLabel("YOUR HAND",
                "-fx-text-fill: #f8fafc; -fx-font-size: 15px; -fx-font-weight: bold;");

        statusLabel = styledLabel("", "-fx-text-fill: #facc15; -fx-font-size: 13px;");
        rollLabel = styledLabel("1", "-fx-background-color: #f8fafc; -fx-text-fill: #0b1220; "
                + "-fx-font-size: 34px; -fx-font-weight: bold; -fx-alignment: center; "
                + "-fx-background-radius: 10;");
        rollLabel.setMinSize(64, 64);
        rollLabel.setMaxSize(64, 64);
        rollHintLabel = styledLabel("", "-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");
        rollHintLabel.setWrapText(true);
        rollHintLabel.setMaxWidth(260);
        VBox rollInfo = new VBox(4,
                styledLabel("DIE ROLL", "-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-weight: bold;"),
                rollHintLabel);
        HBox rollPanel = new HBox(12, rollLabel, rollInfo);
        rollPanel.setAlignment(Pos.CENTER_LEFT);

        playerHealthLabel = styledLabel("", "-fx-text-fill: #e2e8f0; -fx-font-size: 14px;");
        playerHealthBar = new ProgressBar(1);
        playerHealthBar.setPrefWidth(205);
        playerHealthBar.setMaxWidth(205);
        playerHealthBar.setStyle("-fx-accent: #16a34a;");
        VBox playerPanel = new VBox(8, playerHealthLabel, playerHealthBar);
        playerPanel.setAlignment(Pos.CENTER_LEFT);

        discardButton = new Button("Discard");
        discardButton.setOnAction(event -> discardSelectedCards());
        discardButton.setPrefSize(112, 54);
        discardButton.setStyle("-fx-background-color: #78716c; -fx-text-fill: white; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10;");

        comboButton = new Button("Play Combo");
        comboButton.setOnAction(event -> attackWithSelectedCards());
        comboButton.setPrefSize(126, 54);
        comboButton.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10;");
        HBox actions = new HBox(10, comboButton, discardButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        HBox bottomControls = new HBox(22, playerPanel, rollPanel, actions);
        bottomControls.setAlignment(Pos.CENTER);
        HBox.setHgrow(playerPanel, Priority.ALWAYS);

        VBox board = new VBox(18, bossPanel, handTitle, handPane, statusLabel, bottomControls);
        board.setAlignment(Pos.CENTER);
        root.setCenter(board);
        VBox elementGuide = createElementGuide();
        root.setRight(elementGuide);
        BorderPane.setAlignment(elementGuide, Pos.TOP_CENTER);
        BorderPane.setMargin(elementGuide, new Insets(0, 0, 0, 18));

        battleLog = new TextArea();
        battleLog.setEditable(false);
        battleLog.setWrapText(true);
        battleLog.setPrefRowCount(2);
        battleLog.setMaxHeight(64);
        battleLog.setStyle("-fx-control-inner-background: #111827; -fx-text-fill: #cbd5e1;");
        VBox logPanel = new VBox(5,
                styledLabel("BATTLE LOG", "-fx-text-fill: #94a3b8; -fx-font-size: 10px; -fx-font-weight: bold;"),
                battleLog);
        BorderPane.setMargin(logPanel, new Insets(12, 0, 0, 0));
        root.setBottom(logPanel);
        return root;
    }

    private VBox createElementGuide() {
        Label title = styledLabel("ELEMENT ADVANTAGES",
                "-fx-text-fill: #f8fafc; -fx-font-size: 13px; -fx-font-weight: bold;");
        Canvas cycle = new Canvas(240, 230);
        drawElementCycle(cycle);
        Label explanation = styledLabel(
                "Arrows point from the winner to the element it beats.\n"
                        + "Advantage: 1.5x damage.\nWeakness: 0.5x damage.",
                "-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");
        explanation.setWrapText(true);
        explanation.setMaxWidth(230);
        explanation.setTextAlignment(TextAlignment.CENTER);

        VBox guide = new VBox(10, title, cycle, explanation);
        guide.setAlignment(Pos.TOP_CENTER);
        guide.setPadding(new Insets(14, 8, 14, 8));
        guide.setMinWidth(272);
        guide.setPrefWidth(272);
        guide.setMaxWidth(272);
        guide.setStyle("-fx-background-color: #111827; -fx-background-radius: 12;");
        return guide;
    }

    private void drawElementCycle(Canvas canvas) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        Element[] elements = Element.values();
        double[] x = {120, 205, 205, 120, 35, 35};
        double[] y = {30, 75, 155, 200, 155, 75};
        double radius = 24;

        graphics.setStroke(Color.web("#cbd5e1"));
        graphics.setFill(Color.web("#cbd5e1"));
        graphics.setLineWidth(2);
        for (int i = 0; i < elements.length; i++) {
            int next = (i + 1) % elements.length;
            drawArrow(graphics, x[i], y[i], x[next], y[next], radius);
        }
        for (int i = 0; i < elements.length; i++) {
            drawElementNode(graphics, elements[i], x[i], y[i], radius);
        }
    }

    private void drawArrow(GraphicsContext graphics, double fromX, double fromY,
                           double toX, double toY, double radius) {
        double dx = toX - fromX;
        double dy = toY - fromY;
        double length = Math.hypot(dx, dy);
        double unitX = dx / length;
        double unitY = dy / length;
        double tipX = toX - unitX * (radius + 2);
        double tipY = toY - unitY * (radius + 2);
        double baseX = tipX - unitX * 8;
        double baseY = tipY - unitY * 8;
        double startX = fromX + unitX * (radius + 2);
        double startY = fromY + unitY * (radius + 2);
        double perpendicularX = -unitY * 4;
        double perpendicularY = unitX * 4;

        graphics.strokeLine(startX, startY, baseX, baseY);
        graphics.fillPolygon(
                new double[]{tipX, baseX + perpendicularX, baseX - perpendicularX},
                new double[]{tipY, baseY + perpendicularY, baseY - perpendicularY},
                3);
    }

    private void drawElementNode(GraphicsContext graphics, Element element,
                                 double centerX, double centerY, double radius) {
        graphics.setFill(Color.web(elementColor(element)));
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        graphics.setFill(Color.web(elementTextColor(element)));
        graphics.setFont(Font.font("Segoe UI", 9.5));
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.fillText(element.toString(), centerX, centerY + 3);
    }

    private Label styledLabel(String text, String style) {
        Label label = new Label(text);
        label.setStyle(style);
        return label;
    }

    private void startNewGame(Difficulty difficulty) {
        primaryStage.setMinWidth(1160);
        primaryStage.setScene(new Scene(createLayout(), 1200, 700));
        primaryStage.setWidth(1200);
        primaryStage.setHeight(700);
        Player player = new Player(100);
        int bossDamage = difficulty == Difficulty.HARD ? 22 : 16;
        Boss boss = new Boss(difficulty.getBossLife(), Element.WATER, bossDamage);
        state = new GameState(player, boss, difficulty);
        engine = new GameEngine(state, new DeckService(), new DiceService(),
                new CombatService(), scoreService);
        engine.startGame();
        battleLog.clear();
        appendLog("New " + displayName(difficulty) + " game started.");
        refreshView();
    }

    private String displayName(Difficulty difficulty) {
        String name = difficulty.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private void discardSelectedCards() {
        List<Card> selected = selectedCards();
        try {
            engine.discardCards(selected);
            appendLog("Discarded " + selected.size() + " card(s) and drew replacements.");
            logBossResponse();
            refreshView();
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
    }

    private void attackWithSelectedCards() {
        List<Card> selected = selectedCards();
        try {
            int damage = engine.playCombo(selected);
            appendLog("Combo dealt " + damage + " damage.");
            logBossResponse();
            refreshView();
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
    }

    private List<Card> selectedCards() {
        List<Card> selected = new ArrayList<>();
        List<Card> hand = state.getPlayer().getHand();
        for (int i = 0; i < cardButtons.size(); i++) {
            if (cardButtons.get(i).isSelected()) {
                selected.add(hand.get(i));
            }
        }
        return selected;
    }

    private void refreshView() {
        turnLabel.setText("Turn " + state.getTurn());
        difficultyLabel.setText(displayName(state.getDifficulty()));
        primaryStage.setTitle("Combo Shift - " + displayName(state.getDifficulty()));
        rollLabel.setText(Integer.toString(engine.getRollResult()));
        playerHealthLabel.setText(state.getPlayer().getLife() + " / " + state.getPlayer().getLifeMax() + " health");
        bossHealthLabel.setText(state.getBoss().getLife() + " / " + state.getBoss().getLifeMax() + " health");
        bossElementLabel.setText("BOSS · " + state.getBoss().getElement());
        bossElementLabel.setStyle(bossBadgeStyle(state.getBoss().getElement()));
        playerHealthBar.setProgress((double) state.getPlayer().getLife() / state.getPlayer().getLifeMax());
        bossHealthBar.setProgress((double) state.getBoss().getLife() / state.getBoss().getLifeMax());
        scoreLabel.setText("Score: " + state.getScore().getPoints());
        highScoreLabel.setText("Best: " + scoreService.readHighScore());

        renderHand();
        if (engine.checkEnd()) {
            discardButton.setDisable(true);
            comboButton.setDisable(true);
            statusLabel.setText(state.getBoss().isAlive() ? "Game over: the boss wins."
                    : "Victory! You defeated the boss.");
            appendLog(statusLabel.getText() + " Final score: " + scoreService.calculate(state));
            highScoreLabel.setText("Best: " + scoreService.readHighScore());
            return;
        }
        updateSelectionStatus();
    }

    private void renderHand() {
        cardButtons.clear();
        handPane.getChildren().clear();
        for (Card card : state.getPlayer().getHand()) {
            ToggleButton cardButton = new ToggleButton();
            cardButton.setPrefSize(112, 142);
            cardButton.setMinSize(112, 142);
            cardButton.setMaxSize(112, 142);
            cardButton.setAccessibleText(card.toString());
            String textColor = elementTextColor(card.getElement());
            Label elementLabel = styledLabel(card.getElement().toString(),
                    "-fx-text-fill: " + textColor + "; -fx-font-size: 15px; -fx-font-weight: bold;");
            Label valueLabel = styledLabel(Integer.toString(card.getValue()),
                    "-fx-text-fill: " + textColor + "; -fx-font-size: 34px; -fx-font-weight: bold;");
            VBox cardFace = new VBox(8, elementLabel, valueLabel);
            cardFace.setAlignment(Pos.CENTER);
            cardButton.setGraphic(cardFace);
            cardButton.setStyle(cardButtonStyle(card, false));
            cardButton.setOnAction(event -> {
                cardButton.setStyle(cardButtonStyle(card, cardButton.isSelected()));
                updateSelectionStatus();
            });
            cardButtons.add(cardButton);
            handPane.getChildren().add(cardButton);
        }
    }

    private String cardButtonStyle(Card card, boolean selected) {
        String border = selected
                ? "-fx-border-color: #f8fafc; -fx-border-width: 4; "
                : "-fx-border-color: transparent; -fx-border-width: 1; ";
        return "-fx-background-color: " + elementColor(card.getElement())
                + "; -fx-background-radius: 12; -fx-border-radius: 12; "
                + border + "-fx-padding: 4;";
    }

    private String bossBadgeStyle(Element element) {
        return "-fx-background-color: " + elementColor(element)
                + "; -fx-text-fill: " + elementTextColor(element)
                + "; -fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-padding: 12 20 12 20; -fx-background-radius: 10;";
    }

    private String elementColor(Element element) {
        return switch (element) {
            case WATER -> "#2563eb";
            case FIRE -> "#dc2626";
            case GRASS -> "#16a34a";
            case ROCK -> "#8b5e3c";
            case AIR -> "#7dd3fc";
            case THUNDER -> "#facc15";
        };
    }

    private String elementTextColor(Element element) {
        return switch (element) {
            case AIR, THUNDER -> "#0b1220";
            default -> "#ffffff";
        };
    }

    private void updateSelectionStatus() {
        if (engine == null || state.getPhase() == model.Phase.GAME_OVER) {
            return;
        }
        int selectedCount = (int) cardButtons.stream().filter(ToggleButton::isSelected).count();
        int roll = engine.getRollResult();
        discardButton.setText("Discard");
        comboButton.setText("Play Combo");
        discardButton.setDisable(selectedCount < 1 || selectedCount > roll);
        comboButton.setDisable(selectedCount < 1 || selectedCount > roll);
        String allowedCards = roll == 1 ? "1 card" : "up to " + roll + " cards";
        String cardWord = roll == 1 ? "card" : "cards";
        rollHintLabel.setText("Discard " + allowedCards + " or play a combo of " + allowedCards + ".");
        statusLabel.setText(selectedCount + " card(s) selected. Maximum per action: "
                + roll + " " + cardWord + ".");
    }

    private void logBossResponse() {
        if (state.getBoss().isAlive()) {
            appendLog("Boss retaliated for " + engine.getLastBossDamage() + " damage. "
                    + "Its element changed to " + state.getBoss().getElement() + ".");
        }
    }

    private void appendLog(String message) {
        battleLog.appendText(message + System.lineSeparator());
        battleLog.setScrollTop(Double.MAX_VALUE);
    }
}
