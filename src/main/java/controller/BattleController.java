package controller;

import exception.InvalidMoveException;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import model.Boss;
import model.Card;
import model.Combatant;
import model.ComboRule;
import model.Difficulty;
import model.Element;
import model.Fase;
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
import java.util.Objects;

/**
 Controller do ecrã de jogo. Recolhe as escolhas do jogador (lançar o dado,
 selecionar cartas, jogar, descartar, terminar a ronda), pede a operação ao
 {@link GameEngine} e atualiza a vista a partir do {@link GameState}. Não
 calcula dano nem aplica regras: as jogadas inválidas chegam como
 {@link InvalidMoveException} e a mensagem é mostrada ao jogador.
 */
public class BattleController {
    private static final double RESULT_DELAY_SECONDS = 1.4;

    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private Label turnLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label bossElementLabel;
    @FXML private Label bossHealthLabel;
    @FXML private ProgressBar bossHealthBar;
    @FXML private HBox handBox;
    @FXML private Label statusLabel;
    @FXML private Label comboLabel;
    @FXML private Canvas bossArtworkCanvas;
    @FXML private BorderPane battleRoot;
    @FXML private HBox battlefield;
    @FXML private Label rollLabel;
    @FXML private Label rollHintLabel;
    @FXML private Label playerHealthLabel;
    @FXML private ProgressBar playerHealthBar;
    @FXML private Button rollButton;
    @FXML private Button playButton;
    @FXML private Button discardButton;
    @FXML private Button endRoundButton;
    @FXML private TextArea battleLog;
    @FXML private Canvas elementCycleCanvas;

    private final List<ToggleButton> cardButtons = new ArrayList<>();
    private final CombatService combatService = new CombatService();
    private ScreenManager screens;
    private ScoreService scoreService;
    private GameState state;
    private GameEngine engine;
    private int highScore;
    private Element displayedBossElement;

    /** Criado pelo {@code FXMLLoader}; só fica pronto depois de {@link #init}. */
    public BattleController() {
        // os componentes são injetados pelo FXMLLoader
    }

    /**
     Liga o controller e começa uma partida nova.
     @param screens      gestor de ecrãs, para navegar
     @param scoreService serviço de pontuação partilhado
     @param difficulty   nível de dificuldade escolhido
     */
    void init(ScreenManager screens, ScoreService scoreService, Difficulty difficulty) {
        this.screens = screens;
        this.scoreService = scoreService;
        Player player = new Player(difficulty.getPlayerLife());
        Boss boss = new Boss(difficulty.getBossLife(), Element.WATER, difficulty.getBossDamage());
        state = new GameState(player, boss, difficulty);
        engine = new GameEngine(state, new DeckService(), new DiceService(),
                combatService, scoreService);
        engine.startGame();
        highScore = scoreService.readHighScore();
        drawElementCycle();
        appendLog("Nova partida (" + difficulty.label() + "). O boss começa com o elemento "
                + boss.getElement() + ".");
        refreshView();
    }

    @FXML
    private void onRoll() {
        try {
            int roll = engine.rollDice();
            appendLog("Dado: " + roll + " (pontos de ação).");
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
        refreshView();
    }

    @FXML
    private void onPlay() {
        List<Card> selected = selectedCards();
        try {
            int damage = engine.playCombo(selected);
            appendLog("Jogaste " + selected.size() + " carta(s): " + state.getBoss().describeHit(damage));
            logBossResponse();
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
        refreshView();
    }

    @FXML
    private void onDiscard() {
        List<Card> selected = selectedCards();
        try {
            engine.discardCards(selected);
            appendLog("Descartaste " + selected.size() + " carta(s) e compraste outras.");
            logBossResponse();
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
        refreshView();
    }

    @FXML
    private void onEndRound() {
        try {
            engine.endRound();
            appendLog("Terminaste a ronda.");
            logBossResponse();
        } catch (InvalidMoveException exception) {
            statusLabel.setText(exception.getMessage());
        }
        refreshView();
    }

    @FXML
    private void onRestart() {
        screens.showMenu();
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

    /** Atualiza a vista a partir do estado. Não altera o estado do jogo. */
    private void refreshView() {
        turnLabel.setText("RONDA " + state.getTurn());
        difficultyLabel.setText(state.getDifficulty().label());
        scoreLabel.setText("DANO · " + state.getScore().getTotalDamage());
        highScoreLabel.setText("RECORDE · " + highScore);
        showCombatant(state.getPlayer(), playerHealthLabel, playerHealthBar);
        showCombatant(state.getBoss(), bossHealthLabel, bossHealthBar);
        bossElementLabel.setText(state.getBoss().getElement().label().toUpperCase(Locale.ROOT));
        updateBossArtwork(state.getBoss().getElement());
        rollLabel.setText(state.getRoll() == 0 ? "–" : Integer.toString(state.getRoll()));
        renderHand();

        if (state.getFase() == Fase.GAME_OVER) {
            showGameOver();
            return;
        }
        updateControls();
    }

    /** Mostra vida e barra do jogador ou do boss. */
    private void showCombatant(Combatant combatant, Label label, ProgressBar bar) {
        String name = combatant instanceof Player ? "JOGADOR" : "GUARDIÃO";
        label.setText(name + "   " + combatant.getLife() + " / " + combatant.getLifeMax());
        bar.setProgress((double) combatant.getLife() / combatant.getLifeMax());
    }

    private void updateControls() {
        boolean choosing = state.getFase() == Fase.PLAYER_CHOICE;
        int selectedCount = selectedCards().size();
        boolean validSelection = choosing && selectedCount >= 1
                && selectedCount <= state.getActionPoints();
        rollButton.setDisable(choosing);
        playButton.setDisable(!validSelection);
        discardButton.setDisable(!validSelection);
        endRoundButton.setDisable(!choosing);

        if (choosing) {
            rollHintLabel.setText(state.getActionPoints() + " RESTANTES");
            statusLabel.setText(selectedCount == 0 ? "ESCOLHE CARTAS"
                    : selectedCount + " SELECIONADA(S)");
        } else {
            rollHintLabel.setText("LANÇA PARA AGIR");
            statusLabel.setText("À TUA VEZ");
        }
        updateComboPreview();
    }

    private void updateComboPreview() {
        List<Card> selected = selectedCards();
        ComboRule combo = combatService.findComboForAttack(selected, state.getBoss()).orElse(null);
        boolean hasCombo = combo != null;
        comboLabel.setVisible(hasCombo);
        comboLabel.setManaged(hasCombo);
        if (hasCombo) {
            comboLabel.setText("COMBO · " + combo.getName().toUpperCase(Locale.ROOT)
                    + " ×" + String.format(Locale.ROOT, "%.1f", combo.getMultiplier()));
        }
    }

    private void showGameOver() {
        rollButton.setDisable(true);
        playButton.setDisable(true);
        discardButton.setDisable(true);
        endRoundButton.setDisable(true);
        cardButtons.forEach(button -> button.setDisable(true));
        highScore = scoreService.readHighScore();
        highScoreLabel.setText("RECORDE · " + highScore);
        boolean victory = !state.getBoss().isAlive();
        statusLabel.setText(victory ? "Vitória! Derrotaste o boss." : "Derrota: o boss venceu.");
        appendLog(statusLabel.getText() + " Pontuação final: " + state.getFinalScore());
        PauseTransition pause = new PauseTransition(Duration.seconds(RESULT_DELAY_SECONDS));
        pause.setOnFinished(event -> screens.showResult(state));
        pause.play();
    }

    private void renderHand() {
        cardButtons.clear();
        handBox.getChildren().clear();
        for (Card card : state.getPlayer().getHand()) {
            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("card");
            setElementStyle(button, card.getElement());
            button.setAccessibleText(card.toString());
            Label elementLabel = new Label(card.getElement().label());
            elementLabel.getStyleClass().add("card-element");
            Label valueLabel = new Label(Integer.toString(card.getValue()));
            valueLabel.getStyleClass().add("card-value");
            Label sigil = new Label(elementSigil(card.getElement()));
            sigil.getStyleClass().add("card-sigil");
            VBox face = new VBox(2, sigil, valueLabel, elementLabel);
            face.setAlignment(javafx.geometry.Pos.CENTER);
            button.setGraphic(face);
            button.setOnAction(event -> updateControls());
            button.setOnMouseEntered(event -> animateCard(button, 1.045));
            button.setOnMouseExited(event -> animateCard(button, 1.0));
            cardButtons.add(button);
            handBox.getChildren().add(button);
        }
    }

    private void animateCard(ToggleButton button, double scale) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(120), button);
        transition.setToX(scale);
        transition.setToY(scale);
        transition.play();
    }

    private static String elementSigil(Element element) {
        return switch (element) {
            case WATER -> "≈";
            case FIRE -> "♨";
            case GRASS -> "❧";
            case ROCK -> "⬟";
            case AIR -> "〰";
            case THUNDER -> "ϟ";
        };
    }

    private void updateBossArtwork(Element element) {
        if (Objects.equals(displayedBossElement, element)) {
            return;
        }
        displayedBossElement = element;
        setThemeStyle(battleRoot, element);
        setThemeStyle(battlefield, element);
        drawBossArtwork(element);
        FadeTransition fade = new FadeTransition(Duration.millis(320), bossArtworkCanvas);
        fade.setFromValue(0.35);
        fade.setToValue(1.0);
        fade.play();
        FadeTransition screenFade = new FadeTransition(Duration.millis(260), battlefield);
        screenFade.setFromValue(0.76);
        screenFade.setToValue(1.0);
        screenFade.play();
    }

    private void drawBossArtwork(Element element) {
        GraphicsContext graphics = bossArtworkCanvas.getGraphicsContext2D();
        double centerX = bossArtworkCanvas.getWidth() / 2;
        double centerY = bossArtworkCanvas.getHeight() / 2 + 5;
        Color primary = Color.web(bossPrimary(element));
        Color light = Color.web(bossHighlight(element));
        graphics.clearRect(0, 0, bossArtworkCanvas.getWidth(), bossArtworkCanvas.getHeight());

        graphics.setFill(new javafx.scene.paint.RadialGradient(
                0, 0, centerX, centerY, 112, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, new Color(
                        primary.getRed(), primary.getGreen(), primary.getBlue(), 0.32)),
                new javafx.scene.paint.Stop(1, new Color(
                        primary.getRed(), primary.getGreen(), primary.getBlue(), 0.0))));
        graphics.fillOval(centerX - 100, centerY - 100, 200, 200);
        graphics.setStroke(new Color(light.getRed(), light.getGreen(), light.getBlue(), 0.5));
        graphics.setLineWidth(1.4);
        graphics.strokeOval(centerX - 88, centerY - 88, 176, 176);
        graphics.setStroke(new Color(light.getRed(), light.getGreen(), light.getBlue(), 0.22));
        graphics.strokeOval(centerX - 99, centerY - 99, 198, 198);

        drawBossElementFeatures(graphics, element, centerX, centerY, primary, light);

        graphics.setFill(Color.web("#101a1e"));
        graphics.fillOval(centerX - 48, centerY + 5, 96, 93);
        graphics.setFill(primary.darker());
        graphics.fillRoundRect(centerX - 43, centerY - 13, 86, 93, 28, 28);
        graphics.setFill(primary);
        graphics.fillRoundRect(centerX - 35, centerY - 35, 70, 64, 24, 24);
        graphics.setFill(light);
        graphics.fillRoundRect(centerX - 29, centerY - 31, 58, 12, 8, 8);

        graphics.setFill(Color.web("#182326"));
        graphics.fillOval(centerX - 22, centerY - 5, 44, 27);
        graphics.setFill(Color.web("#f5d894"));
        graphics.fillOval(centerX - 15, centerY + 4, 7, 5);
        graphics.fillOval(centerX + 8, centerY + 4, 7, 5);
        graphics.setStroke(new Color(light.getRed(), light.getGreen(), light.getBlue(), 0.9));
        graphics.setLineWidth(2);
        graphics.strokeLine(centerX - 9, centerY + 15, centerX + 9, centerY + 15);
        graphics.setFill(light);
        graphics.fillOval(centerX - 5, centerY - 51, 10, 10);
        graphics.setFill(new Color(light.getRed(), light.getGreen(), light.getBlue(), 0.7));
        graphics.fillOval(centerX - 54, centerY + 23, 18, 30);
        graphics.fillOval(centerX + 36, centerY + 23, 18, 30);
    }

    private void drawBossElementFeatures(GraphicsContext graphics, Element element,
                                         double x, double y, Color primary, Color light) {
        graphics.setFill(primary);
        graphics.setStroke(light);
        graphics.setLineWidth(5);
        switch (element) {
            case WATER -> {
                drawPolygon(graphics, new double[]{x - 34, x - 65, x - 45, x - 20},
                        new double[]{y - 11, y - 48, y - 40, y - 23});
                drawPolygon(graphics, new double[]{x + 34, x + 65, x + 45, x + 20},
                        new double[]{y - 11, y - 48, y - 40, y - 23});
                graphics.setStroke(light);
                graphics.setLineWidth(4);
                graphics.strokeArc(x - 73, y + 33, 146, 44, 15, 150, javafx.scene.shape.ArcType.OPEN);
                graphics.strokeArc(x - 60, y + 43, 120, 32, 190, 145, javafx.scene.shape.ArcType.OPEN);
                graphics.setFill(light);
                graphics.fillOval(x - 70, y - 23, 9, 9);
                graphics.fillOval(x + 61, y - 4, 7, 7);
            }
            case FIRE -> {
                drawPolygon(graphics, new double[]{x - 33, x - 48, x - 43, x - 24},
                        new double[]{y - 21, y - 70, y - 39, y - 30});
                drawPolygon(graphics, new double[]{x - 10, x - 18, x - 7},
                        new double[]{y - 30, y - 66, y - 37});
                drawPolygon(graphics, new double[]{x + 33, x + 48, x + 43, x + 24},
                        new double[]{y - 21, y - 70, y - 39, y - 30});
                drawPolygon(graphics, new double[]{x + 10, x + 18, x + 7},
                        new double[]{y - 30, y - 66, y - 37});
                graphics.setFill(light);
                graphics.fillOval(x - 62, y + 31, 23, 23);
                graphics.fillOval(x + 39, y + 31, 23, 23);
            }
            case GRASS -> {
                drawPolygon(graphics, new double[]{x - 34, x - 58, x - 45, x - 23},
                        new double[]{y - 18, y - 58, y - 55, y - 28});
                drawPolygon(graphics, new double[]{x + 34, x + 58, x + 45, x + 23},
                        new double[]{y - 18, y - 58, y - 55, y - 28});
                graphics.setStroke(light);
                graphics.setLineWidth(4);
                graphics.strokeLine(x - 56, y + 54, x - 71, y + 10);
                graphics.strokeLine(x + 56, y + 54, x + 71, y + 10);
                drawLeaf(graphics, x - 66, y + 15, -35, primary, light);
                drawLeaf(graphics, x + 66, y + 15, 35, primary, light);
                graphics.setFill(primary);
                graphics.fillOval(x - 48, y + 15, 19, 34);
                graphics.fillOval(x + 29, y + 15, 19, 34);
            }
            case ROCK -> {
                drawPolygon(graphics, new double[]{x - 47, x - 59, x - 49, x - 34},
                        new double[]{y + 6, y - 33, y - 57, y - 14});
                drawPolygon(graphics, new double[]{x + 47, x + 59, x + 49, x + 34},
                        new double[]{y + 6, y - 33, y - 57, y - 14});
                drawPolygon(graphics, new double[]{x - 25, x - 21, x - 9},
                        new double[]{y - 35, y - 65, y - 33});
                drawPolygon(graphics, new double[]{x + 25, x + 21, x + 9},
                        new double[]{y - 35, y - 65, y - 33});
                graphics.setFill(light);
                graphics.fillPolygon(new double[]{x - 12, x - 8, x - 3, x - 11},
                        new double[]{y - 57, y - 68, y - 56, y - 49}, 4);
            }
            case AIR -> {
                graphics.setStroke(primary);
                graphics.setLineWidth(12);
                graphics.beginPath();
                graphics.moveTo(x - 30, y - 7);
                graphics.bezierCurveTo(x - 98, y - 72, x - 82, y + 40, x - 40, y + 38);
                graphics.stroke();
                graphics.beginPath();
                graphics.moveTo(x + 30, y - 7);
                graphics.bezierCurveTo(x + 98, y - 72, x + 82, y + 40, x + 40, y + 38);
                graphics.stroke();
                graphics.setStroke(light);
                graphics.setLineWidth(3);
                graphics.strokeArc(x - 83, y - 59, 72, 90, 300, 225, javafx.scene.shape.ArcType.OPEN);
                graphics.strokeArc(x + 11, y - 59, 72, 90, 15, 225, javafx.scene.shape.ArcType.OPEN);
                graphics.setFill(light);
                graphics.fillOval(x - 73, y + 48, 7, 7);
                graphics.fillOval(x + 66, y - 27, 6, 6);
            }
            case THUNDER -> {
                drawPolygon(graphics, new double[]{x - 66, x - 43, x - 55, x - 32, x - 61, x - 51},
                        new double[]{y - 51, y - 51, y - 21, y - 21, y + 23, y - 9});
                drawPolygon(graphics, new double[]{x + 66, x + 43, x + 55, x + 32, x + 61, x + 51},
                        new double[]{y - 51, y - 51, y - 21, y - 21, y + 23, y - 9});
                graphics.setFill(light);
                graphics.fillOval(x - 56, y - 5, 12, 12);
                graphics.fillOval(x + 44, y - 5, 12, 12);
                graphics.setStroke(light);
                graphics.setLineWidth(3);
                graphics.strokeOval(x - 76, y - 77, 152, 152);
            }
        }
    }

    private void drawLeaf(GraphicsContext graphics, double x, double y, double rotation,
                          Color primary, Color light) {
        graphics.save();
        graphics.translate(x, y);
        graphics.rotate(rotation);
        graphics.setFill(primary.brighter());
        graphics.fillOval(-8, -20, 16, 36);
        graphics.setStroke(light);
        graphics.setLineWidth(1.5);
        graphics.strokeLine(0, -16, 0, 12);
        graphics.restore();
    }

    private void drawPolygon(GraphicsContext graphics, double[] x, double[] y) {
        graphics.fillPolygon(x, y, x.length);
    }

    private static String bossPrimary(Element element) {
        return switch (element) {
            case WATER -> "#378bb5";
            case FIRE -> "#d26745";
            case GRASS -> "#719d55";
            case ROCK -> "#928267";
            case AIR -> "#8bbab6";
            case THUNDER -> "#c3a23e";
        };
    }

    private static String bossHighlight(Element element) {
        return switch (element) {
            case WATER -> "#94e2e8";
            case FIRE -> "#ffd17c";
            case GRASS -> "#c1df82";
            case ROCK -> "#e2d4b0";
            case AIR -> "#e1fbec";
            case THUNDER -> "#fff09a";
        };
    }

    private void logBossResponse() {
        if (state.getLastBossDamage() > 0) {
            appendLog("O boss contra-atacou. " + state.getPlayer().describeHit(state.getLastBossDamage())
                    + " Passou ao elemento " + state.getBoss().getElement() + ".");
        }
    }

    private void appendLog(String message) {
        battleLog.appendText(message + System.lineSeparator());
        battleLog.setScrollTop(Double.MAX_VALUE);
    }

    private void drawElementCycle() {
        GraphicsContext graphics = elementCycleCanvas.getGraphicsContext2D();
        Element[] elements = Element.values();
        double[] x = {86, 121, 121, 86, 51, 51};
        double[] y = {15, 35, 75, 95, 75, 35};
        double radius = 11;
        graphics.setStroke(Color.web("#9eada9"));
        graphics.setFill(Color.web("#9eada9"));
        graphics.setLineWidth(1.4);
        for (int i = 0; i < elements.length; i++) {
            int next = (i + 1) % elements.length;
            drawArrow(graphics, x[i], y[i], x[next], y[next], radius);
        }
        for (int i = 0; i < elements.length; i++) {
            graphics.setFill(Color.web(canvasColor(elements[i])));
            graphics.fillOval(x[i] - radius, y[i] - radius, radius * 2, radius * 2);
            graphics.setStroke(Color.web("#263437"));
            graphics.setLineWidth(1);
            graphics.strokeOval(x[i] - radius, y[i] - radius, radius * 2, radius * 2);
            graphics.setFill(Color.web(elements[i] == Element.AIR || elements[i] == Element.THUNDER
                    ? "#1d3034" : "#fff8e9"));
            graphics.setFont(Font.font("Segoe UI", 6.5));
            graphics.setTextAlign(TextAlignment.CENTER);
            graphics.fillText(elements[i].label(), x[i], y[i] + 2.5);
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
        double baseX = tipX - unitX * 5;
        double baseY = tipY - unitY * 5;
        double startX = fromX + unitX * (radius + 2);
        double startY = fromY + unitY * (radius + 2);
        double perpX = -unitY * 2.5;
        double perpY = unitX * 2.5;
        graphics.strokeLine(startX, startY, baseX, baseY);
        graphics.fillPolygon(new double[]{tipX, baseX + perpX, baseX - perpX},
                new double[]{tipY, baseY + perpY, baseY - perpY}, 3);
    }

    private static String canvasColor(Element element) {
        return switch (element) {
            case WATER -> "#448fbd";
            case FIRE -> "#d87955";
            case GRASS -> "#77a86a";
            case ROCK -> "#a18a69";
            case AIR -> "#b4d7cf";
            case THUNDER -> "#e5c76b";
        };
    }

    private static String styleClassOf(Element element) {
        return "element-" + element.name().toLowerCase(Locale.ROOT);
    }

    private static void setElementStyle(javafx.scene.Node node, Element element) {
        for (Element each : Element.values()) {
            node.getStyleClass().remove(styleClassOf(each));
        }
        node.getStyleClass().add(styleClassOf(element));
    }

    private static void setThemeStyle(javafx.scene.Node node, Element element) {
        for (Element each : Element.values()) {
            node.getStyleClass().remove(themeClassOf(each));
        }
        node.getStyleClass().add(themeClassOf(element));
    }

    private static String themeClassOf(Element element) {
        return "theme-" + element.name().toLowerCase(Locale.ROOT);
    }

}
