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
import javafx.scene.layout.StackPane;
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
    @FXML private BorderPane battleRoot;
    @FXML private StackPane battlefield;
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
        FadeTransition screenFade = new FadeTransition(Duration.millis(260), battlefield);
        screenFade.setFromValue(0.76);
        screenFade.setToValue(1.0);
        screenFade.play();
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
