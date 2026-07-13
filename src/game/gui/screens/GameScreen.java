package game.gui.screens;

import game.engine.Constants;
import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.Monster;
import game.gui.AudioManager;
import game.gui.GameApp;
import game.gui.GameController;
import game.gui.components.BoardView;
import game.gui.components.DiceView;
import game.gui.components.PlayerHUD;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import game.engine.Board;
import game.engine.cards.Card;
import javafx.scene.text.TextAlignment;
import java.util.Random;

public class GameScreen extends StackPane {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG      = "#05080F";
    private static final String PANEL   = "#0B1228";
    private static final String PANEL2  = "#060C1E";
    private static final String CYAN    = "#00D4FF";
    private static final String SCARER  = "#8B35FF";
    private static final String LAUGHER = "#FFD700";
    private static final String TEXT    = "#B8D8E8";
    private static final String DIM     = "#3A5070";
    private static final String GOLD    = "#FFD700";
    private static final String RED     = "#FF4455";

    // ── State ─────────────────────────────────────────────────────────────────
    private final BorderPane mainLayout = new BorderPane();
    private final GameController controller;
    private final String         playerColor;
    private final String         oppColor;
    private final boolean        vsHuman;
    private boolean actionLocked = false;
    private Timeline rollBtnPulse;
    private Timeline powerupBtnPulse;
    private Timeline  currentTypewriter;
    private Rectangle confusionOverlay;
    private Timeline  confusionPulse;

    // ── Components ────────────────────────────────────────────────────────────
    private Pane        boardContainer;
    private BoardView   boardView;
    private PlayerHUD   playerHUD;
    private PlayerHUD   opponentHUD;
    private DiceView    diceView;
    private TextArea    eventLog;
    private Label       statusLabel;
    private Label       winCondLabel;
    private Label       rollBtn;
    private Label       powerupBtn;
    private Label       turnLabel;
    private ProgressBar playerPosBar;
    private ProgressBar opponentPosBar;
    private Label       cardPileCountLabel;
    private Label       lastCardNameLabel;
    private Label       lastCardDescLabel;

    public GameScreen(GameController controller) {
        this.controller  = controller;
        this.playerColor = controller.getPlayerRole() == Role.SCARER ? SCARER : LAUGHER;
        this.oppColor    = controller.getPlayerRole() == Role.SCARER ? LAUGHER : SCARER;
        this.vsHuman     = controller.isVsHuman();
        setStyle("-fx-background-color: " + BG + ";");
        mainLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        getChildren().add(mainLayout);
        AudioManager.get().playBGM("game.wav");
        buildLayout();
        wireKeyHandlers();
        updateTurnIndicator();
        addScanlineOverlay();
        initConfusionOverlay();
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    private void buildLayout() {
        mainLayout.setTop(buildHeader());

        HBox body = new HBox(0);
        VBox boardPanel = buildBoardPanel();
        VBox rightPanel = buildRightPanel();
        HBox.setHgrow(boardPanel, Priority.ALWAYS);
        body.getChildren().addAll(boardPanel, rightPanel);
        mainLayout.setCenter(body);
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private VBox buildHeader() {
        HBox topBar = new HBox();
        topBar.setPrefHeight(3);
        topBar.setStyle("-fx-background-color: " + CYAN + ";");
        topBar.setEffect(new DropShadow(8, Color.web(CYAN, 0.9)));

        HBox bar = new HBox(16);
        bar.setPrefHeight(56);
        bar.setPadding(new Insets(0, 22, 0, 22));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + "22; -fx-border-width: 0 0 1 0;"
        );

        Label logo = new Label("DOORDASH");
        logo.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 26px; -fx-text-fill: " + CYAN + ";");
        logo.setEffect(new DropShadow(14, Color.web(CYAN, 0.65)));

        vline(bar);

        turnLabel = new Label("YOUR TURN");
        turnLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + playerColor + ";"
        );

        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);

        HBox track = buildPositionTrack();

        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);

        String rc  = controller.getPlayerRole() == Role.SCARER ? SCARER : LAUGHER;
        String rs  = controller.getPlayerRole() == Role.SCARER ? "SCARER" : "LAUGHER";
        Label role = new Label("  " + rs + "  ");
        role.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + rc + "; -fx-background-color: " + rc + "22;" +
            "-fx-border-color: " + rc + "88; -fx-border-width: 1px;" +
            "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 3 10 3 10;"
        );
        role.setEffect(new DropShadow(6, Color.web(rc, 0.5)));

        vline(bar);

        Label menuBtn = actionLabel("⏏  MENU", DIM);
        menuBtn.setOnMouseClicked(e -> GameApp.showMainMenu());

        boolean initMuted = AudioManager.get().isMuted();
        Label muteBtn = actionLabel(initMuted ? "🔇  MUTED" : "🔊  SOUND", initMuted ? RED : DIM);
        muteBtn.setOnMouseClicked(e -> {
            AudioManager.get().toggleMute();
            boolean nowMuted = AudioManager.get().isMuted();
            String c = nowMuted ? RED : DIM;
            muteBtn.setText(nowMuted ? "🔇  MUTED" : "🔊  SOUND");
            muteBtn.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + c + "; -fx-background-color: " + c + "18;" +
                "-fx-border-color: " + c + "; -fx-border-width: 1.8px;" +
                "-fx-border-radius: 4px; -fx-background-radius: 4px;" +
                "-fx-padding: 10 14 10 14; -fx-cursor: hand; -fx-alignment: center;"
            );
            muteBtn.setEffect(new DropShadow(8, Color.web(c, 0.3)));
        });

        bar.getChildren().addAll(logo, turnLabel, sp1, track, sp2, role, muteBtn, menuBtn);
        return new VBox(topBar, bar);
    }

    private HBox buildPositionTrack() {
        HBox track = new HBox(10);
        track.setAlignment(Pos.CENTER);

        String pc = controller.getPlayerRole() == Role.SCARER ? SCARER : LAUGHER;
        String oc = controller.getPlayerRole() == Role.SCARER ? LAUGHER : SCARER;

        Label pL = new Label(vsHuman ? "P1" : "YOU");
        pL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: " + pc + ";");

        playerPosBar = new ProgressBar((double) controller.getPlayer().getPosition() / 99.0);
        playerPosBar.setPrefWidth(115); playerPosBar.setPrefHeight(7);
        playerPosBar.setStyle("-fx-accent: " + pc + "; -fx-control-inner-background: #060A16;");

        Label mid = new Label("RACE");
        mid.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + DIM + ";");

        opponentPosBar = new ProgressBar((double) controller.getOpponent().getPosition() / 99.0);
        opponentPosBar.setPrefWidth(115); opponentPosBar.setPrefHeight(7);
        opponentPosBar.setStyle("-fx-accent: " + oc + "; -fx-control-inner-background: #060A16;");

        Label oL = new Label(vsHuman ? "P2" : "OPP");
        oL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: " + oc + ";");

        track.getChildren().addAll(pL, playerPosBar, mid, opponentPosBar, oL);
        return track;
    }

    // ── Board panel (left — grows with window) ────────────────────────────────

    private VBox buildBoardPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(16, 12, 16, 16));
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setStyle("-fx-background-color: " + BG + ";");

        HBox boardHeader = new HBox(8);
        boardHeader.setAlignment(Pos.CENTER_LEFT);
        boardHeader.setPadding(new Insets(0, 0, 8, 0));

        VBox accent = new VBox();
        accent.setMinWidth(3); accent.setMaxWidth(3); accent.setPrefHeight(22);
        accent.setStyle("-fx-background-color: " + CYAN + ";");
        accent.setEffect(new DropShadow(8, Color.web(CYAN, 0.8)));

        Label boardTitle = new Label("  MONSTROPOLIS  BOARD");
        boardTitle.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 18px; -fx-text-fill: " + CYAN + ";");
        boardTitle.setEffect(new DropShadow(8, Color.web(CYAN, 0.4)));

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Label sub = new Label("FIRST TO  POS 99 + 1000 ENERGY  WINS  ★");
        sub.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";");

        boardHeader.getChildren().addAll(accent, boardTitle, sp, sub);

        boardView = new BoardView(controller);

        Group boardGroup = new Group(boardView, boardView.getOverlayPane());
        boardContainer = new Pane();
        spawnAmbientParticles(boardContainer);
        boardContainer.getChildren().add(boardGroup);
        VBox.setVgrow(boardContainer, Priority.ALWAYS);

        final double NAT = 670.0;

        Runnable scaleBoard = () -> {
            double cw = boardContainer.getWidth();
            double ch = boardContainer.getHeight();
            if (cw < 100 || ch < 100) return;
            double s = Math.max(0.35, Math.min(cw / NAT, ch / NAT));
            boardGroup.setScaleX(s);
            boardGroup.setScaleY(s);
            boardGroup.setTranslateX(cw / 2.0 - NAT / 2.0);
            boardGroup.setTranslateY(ch / 2.0 - NAT / 2.0);
        };
        boardContainer.widthProperty().addListener((obs, o, n)  -> scaleBoard.run());
        boardContainer.heightProperty().addListener((obs, o, n) -> scaleBoard.run());

        boardContainer.setOpacity(0);
        FadeTransition entrance = new FadeTransition(Duration.millis(700), boardContainer);
        entrance.setFromValue(0); entrance.setToValue(1.0);
        entrance.setDelay(Duration.millis(120));
        entrance.play();

        panel.getChildren().addAll(boardHeader, boardContainer, buildLegend());
        return panel;
    }

    private HBox buildLegend() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(4, 0, 0, 0));
        row.getChildren().addAll(
            legendItem("#041A08", "#00FF80", "Start"),
            legendItem("#041A26",  CYAN,     "Goal"),
            legendItem("#1C0838",  SCARER,   "Scarer Door"),
            legendItem("#072014",  LAUGHER,  "Laugher Door"),
            legendItem("#090A26",  "#5555FF","Card"),
            legendItem("#072028",  "#00C0A0","Conveyor"),
            legendItem("#240606",  RED,      "Sock"),
            legendItem("#1C1606",  GOLD,     "Monster")
        );
        return row;
    }

    private HBox legendItem(String bg, String border, String label) {
        HBox item = new HBox(4);
        item.setAlignment(Pos.CENTER_LEFT);
        Rectangle s = new Rectangle(12, 12);
        s.setFill(Color.web(bg)); s.setStroke(Color.web(border));
        s.setStrokeWidth(1.5); s.setArcWidth(3); s.setArcHeight(3);
        Label l = new Label(label);
        l.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";");
        item.getChildren().addAll(s, l);
        return item;
    }

    // ── Right panel (fixed width) ─────────────────────────────────────────────

    private VBox buildRightPanel() {
        VBox panel = new VBox(8);
        panel.setPrefWidth(700);
        panel.setMinWidth(700);
        panel.setMaxWidth(700);
        panel.setPadding(new Insets(14, 16, 14, 12));
        panel.setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + "25; -fx-border-width: 0 0 0 1;"
        );

        String p1Label = vsHuman ? "PLAYER 1" : "YOUR MONSTER";
        playerHUD = new PlayerHUD(controller.getPlayer(), true);
        Node playerCard = buildCard(p1Label, playerColor, playerHUD);

        HBox vsSep = buildVSSep();

        opponentHUD = new PlayerHUD(controller.getOpponent(), false);
        String oppAccent = controller.getOpponent().getRole() == Role.SCARER ? SCARER : LAUGHER;
        String p2Label = vsHuman ? "PLAYER 2" : "OPPONENT";
        Node opponentCard = buildCard(p2Label, oppAccent, opponentHUD);

        Node actionCard = buildActionCard();

        VBox cardPilePanel = buildCardPilePanel();

        VBox logCard = buildEventLogCard();
        VBox.setVgrow(logCard, Priority.ALWAYS);

        panel.getChildren().addAll(playerCard, vsSep, opponentCard, actionCard, cardPilePanel, logCard);
        return panel;
    }

    private Node buildCard(String title, String color, Node content) {
        HBox wrapper = new HBox(0);
        wrapper.setStyle(
            "-fx-background-color: #08111E;" +
            "-fx-border-color: " + color + "20; -fx-border-width: 1px;" +
            "-fx-border-radius: 5px; -fx-background-radius: 5px;"
        );
        wrapper.setEffect(new DropShadow(12, Color.web(color, 0.1)));

        VBox leftBar = new VBox();
        leftBar.setMinWidth(4); leftBar.setMaxWidth(4);
        leftBar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 5 0 0 5;");
        leftBar.setEffect(new DropShadow(8, Color.web(color, 0.8)));

        VBox body = new VBox(6);
        body.setPadding(new Insets(10, 14, 12, 12));
        HBox.setHgrow(body, Priority.ALWAYS);

        Label titleL = new Label(title);
        titleL.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px; -fx-text-fill: " + color + ";"
        );

        body.getChildren().addAll(titleL, content);
        wrapper.getChildren().addAll(leftBar, body);
        return wrapper;
    }

    private HBox buildVSSep() {
        HBox sep = new HBox(10);
        sep.setAlignment(Pos.CENTER);
        sep.setPadding(new Insets(1, 0, 1, 0));

        Region l = new Region(); l.setPrefHeight(1);
        l.setStyle("-fx-background-color: " + DIM + "44;");
        HBox.setHgrow(l, Priority.ALWAYS);

        Label vs = new Label("  ⚔  VERSUS  ⚔  ");
        vs.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + DIM + ";"
        );

        Region r = new Region(); r.setPrefHeight(1);
        r.setStyle("-fx-background-color: " + DIM + "44;");
        HBox.setHgrow(r, Priority.ALWAYS);

        sep.getChildren().addAll(l, vs, r);
        return sep;
    }

    private Node buildActionCard() {
        VBox content = new VBox(10);

        HBox diceRow = new HBox(18);
        diceRow.setAlignment(Pos.CENTER_LEFT);

        diceView = new DiceView();

        VBox statusBox = new VBox(6);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(statusBox, Priority.ALWAYS);

        String initStatus = vsHuman ? "🎲  Player 1 — press ROLL DICE" : "🎲  Your Turn — press ROLL DICE";
        statusLabel = new Label(initStatus);
        statusLabel.setStyle(
            "-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-text-fill: " + playerColor + ";"
        );
        statusLabel.setWrapText(true);

        winCondLabel = new Label(buildWinCondText());
        winCondLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + DIM + ";"
        );

        statusBox.getChildren().addAll(statusLabel, winCondLabel);
        diceRow.getChildren().addAll(diceView, statusBox);

        content.getChildren().addAll(diceRow, buildActionButtons());
        return buildCard("BATTLE  ROLL", GOLD, content);
    }

    private VBox buildEventLogCard() {
        HBox header = new HBox(6);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(6, 12, 6, 12));
        header.setStyle(
            "-fx-background-color: " + PANEL2 + ";" +
            "-fx-border-color: " + DIM + "33; -fx-border-width: 0 0 1 0;" +
            "-fx-background-radius: 4 4 0 0;"
        );

        for (String c : new String[]{RED, GOLD, LAUGHER}) {
            Rectangle dot = new Rectangle(8, 8);
            dot.setFill(Color.web(c));
            dot.setArcWidth(8); dot.setArcHeight(8);
            header.getChildren().add(dot);
        }

        Label title = new Label("   GAME  FEED  ──  EVENT  LOG");
        title.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + DIM + ";"
        );
        header.getChildren().add(title);

        eventLog = new TextArea();
        eventLog.setEditable(false);
        eventLog.setWrapText(true);
        VBox.setVgrow(eventLog, Priority.ALWAYS);
        eventLog.setStyle(
            "-fx-control-inner-background: #030810;" +
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-text-fill: " + TEXT + ";" +
            "-fx-background-color: #030810;" +
            "-fx-border-color: transparent; -fx-background-insets: 0;"
        );

        VBox box = new VBox(0);
        VBox.setVgrow(box, Priority.ALWAYS);
        box.setStyle(
            "-fx-background-color: #030810;" +
            "-fx-border-color: " + DIM + "44; -fx-border-width: 1px;" +
            "-fx-border-radius: 4px; -fx-background-radius: 4px;"
        );
        box.getChildren().addAll(header, eventLog);
        return box;
    }

    private HBox buildActionButtons() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        rollBtn = actionLabel("🎲  ROLL DICE", playerColor);
        rollBtn.setOnMouseClicked(e -> onRollDice());
        rollBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(rollBtn, Priority.ALWAYS);
        powerupBtn = actionLabel("⚡  USE POWERUP", GOLD);
        powerupBtn.setOnMouseClicked(e -> onUsePowerup());
        powerupBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(powerupBtn, Priority.ALWAYS);

        updatePowerupState();

        // Start roll-button throb immediately — player can roll straight away
        javafx.application.Platform.runLater(this::startRollBtnPulse);

        row.getChildren().addAll(rollBtn, powerupBtn);
        return row;
    }

    // ── Game action handlers ──────────────────────────────────────────────────

    private void onRollDice() {
        if (actionLocked || rollBtn.isDisabled()) return;
        lockActions(true);
        AudioManager.get().playSFX("dice.wav");
        diceView.setFinalValue(0);
        diceView.rollAnimate(() -> {
            boolean isP1 = controller.isPlayerTurn();
            Monster active  = isP1 ? controller.getPlayer()   : controller.getOpponent();
            Monster passive = isP1 ? controller.getOpponent() : controller.getPlayer();
            String  actColor = isP1 ? playerColor : oppColor;

            int activePosBefore     = active.getPosition();
            int activeEnergyBefore  = active.getEnergy();
            int passiveEnergyBefore = passive.getEnergy();

            setStatus("Rolling...", actColor);

            final int  cardsBefore = Board.getCards().size();
            final Card topCard     = cardsBefore > 0 ? Board.getCards().get(0) : null;

            final String log = safeExecute(isP1);
            int    roll = controller.getLastRoll();
            diceView.showValue(roll);

            final int   cardsAfter  = Board.getCards().size();
            final Card  drawnCard   = (cardsAfter == cardsBefore - 1 && topCard != null) ? topCard : null;
            final boolean cardWasDrawn = drawnCard != null ||
                (cardsBefore == 0 && cardsAfter == Board.getOriginalCards().size() - 1);

            int activePosAfter     = active.getPosition();
            int activeEnergyDelta  = active.getEnergy()  - activeEnergyBefore;
            int passiveEnergyDelta = passive.getEnergy() - passiveEnergyBefore;

            String turnLabel = vsHuman ? (isP1 ? "P1" : "P2") : "YOUR";
            appendLog(turnLabel + " ROLL: " + roll + "\n" + (log.isEmpty() ? "" : log), isP1);

            boardView.animateTokenHop(activePosBefore, activePosAfter, isP1, () -> {
                refreshAll();
                if (activeEnergyDelta != 0)
                    boardView.spawnFloatingLabel(activePosAfter,
                        (activeEnergyDelta > 0 ? "+" : "") + activeEnergyDelta + " E",
                        activeEnergyDelta > 0 ? LAUGHER : RED);
                if (passiveEnergyDelta != 0)
                    boardView.spawnFloatingLabel(passive.getPosition(),
                        (passiveEnergyDelta > 0 ? "+" : "") + passiveEnergyDelta + " E",
                        passiveEnergyDelta > 0 ? LAUGHER : RED);
                if (isP1 && activeEnergyDelta < 0)  screenFlash(RED);
                if (!isP1 && passiveEnergyDelta < 0) screenFlash(RED);
                parseAndNotify(log, activePosAfter);
                updateCardPile(drawnCard);
                if (cardWasDrawn) showCardDrawOverlay(drawnCard);

                Monster winner = controller.getWinner();
                if (winner != null) { endGame(winner); return; }

                if (vsHuman) {
                    boolean nextIsP1 = !isP1;
                    String nextLabel = nextIsP1 ? "PLAYER  1" : "PLAYER  2";
                    String nextColor = nextIsP1 ? playerColor : oppColor;
                    showHandoff(nextLabel, nextColor, () -> {
                        lockActions(false);
                        diceView.reset();
                        setStatus(nextLabel + "  —  press ROLL DICE", nextColor);
                        updateTurnIndicator();
                    });
                } else {
                    setStatus("AI is thinking...", DIM);
                    showTurnBanner("AI  TURN", DIM);
                    PauseTransition p = new PauseTransition(Duration.millis(1100));
                    p.setOnFinished(ev -> runAiTurn());
                    p.play();
                }
            });
        });
    }

    private void runAiTurn() {
        if (vsHuman) return; // 1v1: never auto-roll
        setStatus("AI rolling...", DIM);
        AudioManager.get().playSFX("dice.wav");
        diceView.rollAnimate(() -> {
            int oppPosBefore       = controller.getOpponent().getPosition();
            int oppEnergyBefore    = controller.getOpponent().getEnergy();
            int playerEnergyBefore = controller.getPlayer().getEnergy();

            final int  cardsBefore = Board.getCards().size();
            final Card topCard     = cardsBefore > 0 ? Board.getCards().get(0) : null;

            final String log = safeExecute(false);
            int roll = controller.getLastRoll();
            diceView.showValue(roll);

            final int   cardsAfter   = Board.getCards().size();
            final Card  drawnCard    = (cardsAfter == cardsBefore - 1 && topCard != null) ? topCard : null;
            final boolean cardWasDrawn = drawnCard != null ||
                (cardsBefore == 0 && cardsAfter == Board.getOriginalCards().size() - 1);

            int oppPosAfter       = controller.getOpponent().getPosition();
            int oppEnergyDelta    = controller.getOpponent().getEnergy() - oppEnergyBefore;
            int playerEnergyDelta = controller.getPlayer().getEnergy() - playerEnergyBefore;

            appendLog("AI ROLL: " + roll + "\n" + (log.isEmpty() ? "" : log), false);

            boardView.animateTokenHop(oppPosBefore, oppPosAfter, false, () -> {
                refreshAll();
                if (oppEnergyDelta != 0)
                    boardView.spawnFloatingLabel(oppPosAfter,
                        (oppEnergyDelta > 0 ? "+" : "") + oppEnergyDelta + " E",
                        oppEnergyDelta > 0 ? LAUGHER : RED);
                if (playerEnergyDelta != 0)
                    boardView.spawnFloatingLabel(controller.getPlayer().getPosition(),
                        (playerEnergyDelta > 0 ? "+" : "") + playerEnergyDelta + " E",
                        playerEnergyDelta > 0 ? LAUGHER : RED);
                if (playerEnergyDelta < 0) screenFlash(RED);
                parseAndNotify(log, oppPosAfter);
                updateCardPile(drawnCard);
                if (cardWasDrawn) showCardDrawOverlay(drawnCard);

                Monster winner = controller.getWinner();
                if (winner != null) { endGame(winner); return; }

                lockActions(false);
                diceView.reset();
                setStatus("Your Turn — press ROLL DICE", playerColor);
                showTurnBanner("YOUR  TURN", playerColor);
                updateTurnIndicator();
            });
        });
    }

    private void onUsePowerup() {
        if (actionLocked || powerupBtn.isDisabled()) return;
        try {
            String log = controller.usePowerup();
            Monster active = controller.isPlayerTurn() ? controller.getPlayer() : controller.getOpponent();
            appendLog("[POWERUP] " + (log.isEmpty() ? active.getName() + " used powerup!" : log), controller.isPlayerTurn());
            refreshAll();
            setPowerupDisabled(true);
            screenFlash(GOLD);
            boardView.spawnPowerupBurst(active.getPosition(),
                controller.isPlayerTurn() ? playerColor : oppColor);
        } catch (game.engine.exceptions.OutOfEnergyException e) {
            String reason = "Need " + Constants.POWERUP_COST + " energy — you have " +
                            controller.getPlayer().getEnergy() + ".";
            appendLog("[!] Not enough energy for powerup. " + reason, true);
            showToast("INVALID ACTION", "Cannot use powerup:\n" + reason, RED);
        }
    }

    // ── UI update helpers ─────────────────────────────────────────────────────

    private void refreshAll() {
        boardView.refresh();
        playerHUD.refresh(controller.getPlayer());
        opponentHUD.refresh(controller.getOpponent());
        playerPosBar.setProgress((double) controller.getPlayer().getPosition() / 99.0);
        opponentPosBar.setProgress((double) controller.getOpponent().getPosition() / 99.0);
        winCondLabel.setText(buildWinCondText());
        updatePowerupState();
        updateCardPile(null);
        updateConfusionTint();
    }

    private void updateConfusionTint() {
        if (confusionOverlay == null) return;
        boolean confused = controller.getPlayer().isConfused() || controller.getOpponent().isConfused();
        if (confused && !confusionOverlay.isVisible()) {
            confusionOverlay.setVisible(true);
            confusionPulse = new Timeline(
                new KeyFrame(Duration.ZERO,         new KeyValue(confusionOverlay.opacityProperty(), 0.35)),
                new KeyFrame(Duration.millis(900),  new KeyValue(confusionOverlay.opacityProperty(), 1.00)),
                new KeyFrame(Duration.millis(1800), new KeyValue(confusionOverlay.opacityProperty(), 0.35))
            );
            confusionPulse.setCycleCount(Animation.INDEFINITE);
            confusionPulse.play();
        } else if (!confused && confusionOverlay.isVisible()) {
            if (confusionPulse != null) { confusionPulse.stop(); confusionPulse = null; }
            confusionOverlay.setVisible(false);
        }
    }

    private void updateTurnIndicator() {
        boolean mine = controller.isPlayerTurn();
        String label = vsHuman
            ? (mine ? "PLAYER 1 TURN" : "PLAYER 2 TURN")
            : (mine ? "YOUR TURN"     : "AI TURN");
        String color = mine ? playerColor : (vsHuman ? oppColor : DIM);
        turnLabel.setText(label);
        turnLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + color + ";"
        );
        playerHUD.setActiveTurn(mine);
        opponentHUD.setActiveTurn(!mine);
    }

    private void appendLog(String text, boolean isPlayer) {
        String clean = text.trim();
        if (clean.isEmpty()) return;
        if (currentTypewriter != null) { currentTypewriter.stop(); currentTypewriter = null; }
        String prefix   = isPlayer ? "▶ " : "◀ ";
        String historic = eventLog.getText();
        String trimmed  = historic.length() > 2000 ? historic.substring(0, 1800) : historic;
        String entry    = prefix + clean + "\n─────────────────────────────\n";
        int typeLen = Math.min(entry.length(), 90);
        Timeline tl = new Timeline();
        for (int i = 1; i <= typeLen; i++) {
            final String partial = entry.substring(0, i);
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(i * 11), e -> {
                eventLog.setText(partial + trimmed);
                eventLog.setScrollTop(0);
            }));
        }
        tl.getKeyFrames().add(new KeyFrame(Duration.millis(typeLen * 11 + 1), e -> {
            eventLog.setText(entry + trimmed);
            eventLog.setScrollTop(0);
            currentTypewriter = null;
        }));
        currentTypewriter = tl;
        tl.play();
    }

    private void setStatus(String msg, String color) {
        Platform.runLater(() -> {
            statusLabel.setText(msg);
            statusLabel.setStyle(
                "-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-text-fill: " + color + ";"
            );
        });
    }

    private void lockActions(boolean locked) {
        actionLocked = locked;
        rollBtn.setDisable(locked);
        if (!locked) {
            updatePowerupState();
            startRollBtnPulse();
        } else {
            stopRollBtnPulse();
            stopPowerupBtnPulse();
        }
    }

    private void startRollBtnPulse() {
        stopRollBtnPulse();
        rollBtnPulse = new Timeline(
            new KeyFrame(Duration.ZERO,           e -> rollBtn.setEffect(new javafx.scene.effect.DropShadow(8,  javafx.scene.paint.Color.web(playerColor, 0.35)))),
            new KeyFrame(Duration.millis(700),    e -> rollBtn.setEffect(new javafx.scene.effect.DropShadow(28, javafx.scene.paint.Color.web(playerColor, 1.00)))),
            new KeyFrame(Duration.millis(1400),   e -> rollBtn.setEffect(new javafx.scene.effect.DropShadow(8,  javafx.scene.paint.Color.web(playerColor, 0.35))))
        );
        rollBtnPulse.setCycleCount(javafx.animation.Animation.INDEFINITE);
        rollBtnPulse.play();
    }

    private void stopRollBtnPulse() {
        if (rollBtnPulse != null) { rollBtnPulse.stop(); rollBtnPulse = null; }
        rollBtn.setEffect(new javafx.scene.effect.DropShadow(8, javafx.scene.paint.Color.web(playerColor, 0.30)));
    }

    private void startPowerupBtnPulse() {
        stopPowerupBtnPulse();
        powerupBtnPulse = new Timeline(
            new KeyFrame(Duration.ZERO,           e -> powerupBtn.setEffect(new javafx.scene.effect.DropShadow(8,  javafx.scene.paint.Color.web(GOLD, 0.30)))),
            new KeyFrame(Duration.millis(900),    e -> powerupBtn.setEffect(new javafx.scene.effect.DropShadow(24, javafx.scene.paint.Color.web(GOLD, 0.95)))),
            new KeyFrame(Duration.millis(1800),   e -> powerupBtn.setEffect(new javafx.scene.effect.DropShadow(8,  javafx.scene.paint.Color.web(GOLD, 0.30))))
        );
        powerupBtnPulse.setCycleCount(javafx.animation.Animation.INDEFINITE);
        powerupBtnPulse.play();
    }

    private void stopPowerupBtnPulse() {
        if (powerupBtnPulse != null) { powerupBtnPulse.stop(); powerupBtnPulse = null; }
        powerupBtn.setEffect(new javafx.scene.effect.DropShadow(8, javafx.scene.paint.Color.web(GOLD, 0.30)));
    }

    private void updatePowerupState() {
        Monster active = controller.isPlayerTurn() ? controller.getPlayer() : controller.getOpponent();
        boolean disabled = active.getEnergy() < Constants.POWERUP_COST
                        || controller.isPowerupUsedThisTurn();
        setPowerupDisabled(disabled);
    }

    private void setPowerupDisabled(boolean disabled) {
        powerupBtn.setDisable(disabled);
        powerupBtn.setOpacity(disabled ? 0.38 : 1.0);
        if (disabled) stopPowerupBtnPulse();
        else          startPowerupBtnPulse();
    }

    private String buildWinCondText() {
        Monster p = controller.getPlayer();
        String pos = p.getPosition() >= 99
            ? "✓ Pos 99" : "Pos " + p.getPosition() + "/99";
        String eng = p.getEnergy() >= Constants.WINNING_ENERGY
            ? "✓ Energy " + Constants.WINNING_ENERGY
            : "Energy " + p.getEnergy() + "/" + Constants.WINNING_ENERGY;
        return "WIN COND:  " + pos + "  +  " + eng;
    }

    private void endGame(Monster winner) {
        boolean playerWon = winner == controller.getPlayer();
        AudioManager.get().playSFX(playerWon ? "win.wav" : "lose.wav");
        showWinCelebration(playerWon);
        int playerEnergy   = controller.getPlayer().getEnergy();
        int opponentEnergy = controller.getOpponent().getEnergy();
        PauseTransition d = new PauseTransition(Duration.millis(1800));
        d.setOnFinished(e ->
            GameApp.showGameOver(winner.getName(), playerWon, controller.getPlayerRole(),
                                 playerEnergy, opponentEnergy, controller.isVsHuman())
        );
        d.play();
    }

    // ── Handoff overlay ───────────────────────────────────────────────────────

    private void showHandoff(String playerLabel, String color, Runnable onReady) {
        showTurnBanner(playerLabel + "  TURN", color);
        PauseTransition p = new PauseTransition(Duration.millis(1600));
        p.setOnFinished(e -> onReady.run());
        p.play();
    }

    // ── Turn banner (slides in briefly at board center) ───────────────────────

    private void showTurnBanner(String text, String color) {
        if (boardContainer == null) return;
        Label banner = new Label("  " + text + "  ");
        banner.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 20px;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-color: " + color + "1A;" +
            "-fx-border-color: " + color + "; -fx-border-width: 2px;" +
            "-fx-border-radius: 6px; -fx-background-radius: 6px;" +
            "-fx-padding: 5 22 5 22;"
        );
        banner.setEffect(new DropShadow(20, Color.web(color, 0.80)));
        banner.setOpacity(0);
        boardContainer.getChildren().add(banner);

        Platform.runLater(() -> {
            double bw = boardContainer.getWidth();
            double bh = boardContainer.getHeight();
            banner.applyCss(); banner.layout();
            banner.setLayoutX((bw - banner.getWidth())  / 2.0);
            banner.setLayoutY(bh * 0.36);
            banner.setTranslateY(-24);

            TranslateTransition slide = new TranslateTransition(Duration.millis(220), banner);
            slide.setToY(0);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(220), banner);
            fadeIn.setToValue(1.0);

            FadeTransition fadeOut = new FadeTransition(Duration.millis(280), banner);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> boardContainer.getChildren().remove(banner));

            new SequentialTransition(
                new ParallelTransition(slide, fadeIn),
                new PauseTransition(Duration.millis(1100)),
                fadeOut
            ).play();
        });
    }

    // ── Win celebration (expanding concentric rings) ──────────────────────────

    private void showWinCelebration(boolean playerWon) {
        if (boardContainer == null) return;
        String[] colors = { GOLD, CYAN, playerWon ? LAUGHER : RED, "#8B35FF", GOLD, CYAN };

        Platform.runLater(() -> {
            double cx   = boardContainer.getWidth()  / 2.0;
            double cy   = boardContainer.getHeight() / 2.0;
            double maxR = Math.min(boardContainer.getWidth(), boardContainer.getHeight()) * 0.44;

            for (int i = 0; i < colors.length; i++) {
                final int   idx   = i;
                final String col  = colors[i];
                Circle ring = new Circle(cx, cy, 8);
                ring.setFill(Color.TRANSPARENT);
                ring.setStroke(Color.web(col, 0.88));
                ring.setStrokeWidth(2.5);
                boardContainer.getChildren().add(ring);

                Timeline tl = new Timeline(
                    new KeyFrame(Duration.ZERO,
                        new KeyValue(ring.radiusProperty(),  8.0),
                        new KeyValue(ring.opacityProperty(), 0.88)),
                    new KeyFrame(Duration.millis(1300),
                        new KeyValue(ring.radiusProperty(),  maxR * (0.45 + idx * 0.09)),
                        new KeyValue(ring.opacityProperty(), 0.0))
                );
                tl.setDelay(Duration.millis(idx * 200));
                tl.setOnFinished(e -> boardContainer.getChildren().remove(ring));
                tl.play();
            }
        });
    }

    // ── Key handlers ──────────────────────────────────────────────────────────

    private void wireKeyHandlers() {
        sceneProperty().addListener((obs, old, newScene) -> {
            if (newScene == null) return;
            newScene.addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
                if (ev.getCode() == KeyCode.W) {
                    ev.consume();
                    controller.cheatTeleportPlayer();
                    refreshAll();
                    appendLog("[DEV] Player warped to position 99!", true);
                } else if (ev.getCode() == KeyCode.E) {
                    ev.consume();
                    controller.cheatBoostEnergy(1000);
                    refreshAll();
                    appendLog("[DEV] Player +1000 energy granted!", true);
                } else if (ev.getCode() == KeyCode.O) {
                    ev.consume();
                    controller.cheatTeleportOpponent();
                    refreshAll();
                    appendLog("[DEV] Opponent warped to position 99!", false);
                } else if (ev.getCode() == KeyCode.R) {
                    ev.consume();
                    controller.cheatBoostOpponentEnergy(1000);
                    refreshAll();
                    appendLog("[DEV] Opponent +1000 energy granted!", false);
                } else {
                    return;
                }
                if (!actionLocked) {
                    Monster winner = controller.getWinner();
                    if (winner != null) endGame(winner);
                }
            });
        });
    }

    // ── Toast notification ────────────────────────────────────────────────────

    private void showToast(String title, String body, String color) {
        if (boardContainer == null) return;
        VBox toast = new VBox(5);
        toast.setAlignment(Pos.CENTER);
        toast.setPadding(new Insets(10, 22, 10, 22));
        toast.setStyle(
            "-fx-background-color: #030810EE;" +
            "-fx-border-color: " + color + "; -fx-border-width: 2px;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;"
        );
        toast.setEffect(new DropShadow(22, Color.web(color, 0.85)));
        toast.setMouseTransparent(true);

        Label titleL = new Label(title);
        titleL.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 15px; -fx-text-fill: " + color + ";");
        Label bodyL = new Label(body);
        bodyL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: #B8D8E8;");
        bodyL.setWrapText(true);
        bodyL.setMaxWidth(320);
        toast.getChildren().addAll(titleL, bodyL);
        toast.setOpacity(0);
        boardContainer.getChildren().add(toast);

        Platform.runLater(() -> {
            toast.applyCss(); toast.layout();
            toast.setLayoutX((boardContainer.getWidth()  - toast.getWidth())  / 2.0);
            toast.setLayoutY( boardContainer.getHeight() * 0.18);
            FadeTransition fi = new FadeTransition(Duration.millis(200), toast);
            fi.setToValue(1.0);
            FadeTransition fo = new FadeTransition(Duration.millis(350), toast);
            fo.setToValue(0.0);
            fo.setOnFinished(e -> boardContainer.getChildren().remove(toast));
            new SequentialTransition(fi, new PauseTransition(Duration.millis(2600)), fo).play();
        });
    }

    // ── Post-turn notifications (card drawn, freeze, shield, monster) ─────────

    private void parseAndNotify(String log, int landedPos) {
        if (log == null || log.isEmpty()) return;
        String lower = log.toLowerCase();

        if (lower.contains("frozen") || lower.contains("skips")) {
            showToast("FROZEN!", firstMatchingLine(log, "frozen", "skips", "freeze"), "#44AAFF");
            screenFlash("#44AAFF");
            return;
        }
        if (lower.contains("shield blocked")) {
            showToast("SHIELD BLOCK!", firstMatchingLine(log, "shield"), GOLD);
            screenFlash(GOLD);
            return;
        }
        Cell cell = controller.getCellAt(landedPos);
        if (cell instanceof MonsterCell) {
            String info = firstMatchingLine(log, "encountered", "swapped", "energy");
            if (!info.isEmpty()) {
                showToast("MONSTER ENCOUNTER!", info, "#FF8800");
                boardView.spawnMonsterEncounter(landedPos);
            }
        }
    }

    private String firstMatchingLine(String log, String... keywords) {
        for (String line : log.split("\n")) {
            String lower = line.toLowerCase();
            for (String kw : keywords) {
                if (lower.contains(kw.toLowerCase())) return line.trim();
            }
        }
        return "";
    }

    // ── Factory helpers ───────────────────────────────────────────────────────

    private Label actionLabel(String text, String color) {
        Label b = new Label(text);
        b.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-color: " + color + "18;" +
            "-fx-border-color: " + color + "; -fx-border-width: 1.8px;" +
            "-fx-border-radius: 4px; -fx-background-radius: 4px;" +
            "-fx-padding: 10 14 10 14; -fx-cursor: hand;" +
            "-fx-alignment: center;"
        );
        b.setEffect(new DropShadow(8, Color.web(color, 0.3)));
        b.setOnMouseEntered(e -> { if (!b.isDisabled()) b.setEffect(new DropShadow(22, Color.web(color, 0.8))); });
        b.setOnMouseExited(e  -> b.setEffect(new DropShadow(8, Color.web(color, 0.3))));
        return b;
    }

    private void vline(HBox parent) {
        Rectangle r = new Rectangle(1, 26);
        r.setFill(Color.web(CYAN, 0.2));
        parent.getChildren().add(r);
    }

    // ── Safe turn execution (catches all exceptions so game never crashes) ─────

    private String safeExecute(boolean isP1) {
        try {
            return controller.executeTurnSafe(10);
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            appendLog("[!] " + msg, isP1);
            showToast("INVALID ACTION", msg, RED);
            return "";
        }
    }

    // ── Card pile panel ───────────────────────────────────────────────────────

    private VBox buildCardPilePanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10, 14, 12, 14));
        panel.setStyle(
            "-fx-background-color: #08111E;" +
            "-fx-border-color: " + GOLD + "20; -fx-border-width: 1px;" +
            "-fx-border-radius: 5px; -fx-background-radius: 5px;"
        );
        panel.setEffect(new DropShadow(8, Color.web(GOLD, 0.12)));

        HBox titleRow = new HBox(6);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox accent = new VBox();
        accent.setMinWidth(3); accent.setMaxWidth(3); accent.setPrefHeight(14);
        accent.setStyle("-fx-background-color: " + GOLD + ";");
        Label title = new Label("  CARD  DECK");
        title.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + GOLD + ";"
        );
        titleRow.getChildren().addAll(accent, title);

        HBox content = new HBox(14);
        content.setAlignment(Pos.CENTER_LEFT);

        StackPane deckIcon = buildDeckStackIcon();

        VBox info = new VBox(3);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);

        cardPileCountLabel = new Label(Board.getCards().size() + "  cards remaining");
        cardPileCountLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 15px; -fx-text-fill: " + GOLD + ";"
        );

        Label lastDrawnTitle = new Label("LAST DRAWN");
        lastDrawnTitle.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + DIM + ";"
        );

        lastCardNameLabel = new Label("— none yet —");
        lastCardNameLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + DIM + ";"
        );

        lastCardDescLabel = new Label("");
        lastCardDescLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + DIM + ";"
        );
        lastCardDescLabel.setWrapText(true);
        lastCardDescLabel.setMaxWidth(440);

        info.getChildren().addAll(cardPileCountLabel, lastDrawnTitle, lastCardNameLabel, lastCardDescLabel);
        content.getChildren().addAll(deckIcon, info);
        panel.getChildren().addAll(titleRow, content);
        return panel;
    }

    private StackPane buildDeckStackIcon() {
        StackPane stack = new StackPane();
        stack.setMinWidth(48); stack.setMaxWidth(48);
        stack.setMinHeight(60); stack.setMaxHeight(60);
        stack.setAlignment(Pos.CENTER);

        for (int i = 3; i >= 0; i--) {
            Rectangle card = new Rectangle(36, 50);
            card.setArcWidth(5); card.setArcHeight(5);
            card.setFill(Color.web(i == 0 ? "#0F1E3A" : "#0A1428"));
            card.setStroke(Color.web(GOLD, 0.15 + i * 0.15));
            card.setStrokeWidth(1.0);
            card.setTranslateX(i * 2.0);
            card.setTranslateY(i * -2.0);
            stack.getChildren().add(card);
        }

        Label sym = new Label("✦");
        sym.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 16px; -fx-text-fill: " + GOLD + ";");
        sym.setEffect(new DropShadow(8, Color.web(GOLD, 0.7)));
        stack.getChildren().add(sym);
        return stack;
    }

    private void updateCardPile(Card lastDrawn) {
        if (cardPileCountLabel == null) return;
        cardPileCountLabel.setText(Board.getCards().size() + "  cards remaining");
        if (lastDrawn != null) {
            String col = lastDrawn.isLucky() ? GOLD : RED;
            lastCardNameLabel.setText((lastDrawn.isLucky() ? "★  " : "☠  ") + lastDrawn.getName());
            lastCardNameLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + col + ";"
            );
            lastCardDescLabel.setText(lastDrawn.getDescription());
            lastCardDescLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + col + "88;"
            );
        }
    }

    // ── Card draw popup (matches showToast style, adds full card details) ────────

    private void showCardDrawOverlay(Card card) {
        if (boardContainer == null) return;
        String color = (card != null && card.isLucky()) ? GOLD : (card != null ? RED : GOLD);

        VBox toast = new VBox(6);
        toast.setAlignment(Pos.CENTER);
        toast.setPadding(new Insets(14, 26, 14, 26));
        toast.setStyle(
            "-fx-background-color: #030810EE;" +
            "-fx-border-color: " + color + "; -fx-border-width: 2px;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;"
        );
        toast.setEffect(new DropShadow(22, Color.web(color, 0.85)));
        toast.setMouseTransparent(false);

        Label titleL = new Label("✦  CARD  DRAWN  ✦");
        titleL.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 15px; -fx-text-fill: " + color + ";");

        if (card != null) {
            Label nameL = new Label(card.getName());
            nameL.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 22px; -fx-text-fill: " + color + ";");
            nameL.setWrapText(true);
            nameL.setTextAlignment(TextAlignment.CENTER);
            nameL.setMaxWidth(330);

            Rectangle div = new Rectangle(290, 1);
            div.setFill(Color.web(color, 0.35));

            Label descL = new Label(card.getDescription());
            descL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT + ";");
            descL.setWrapText(true);
            descL.setMaxWidth(330);
            descL.setTextAlignment(TextAlignment.CENTER);

            Label badgeL = new Label(card.isLucky() ? "★  LUCKY  CARD" : "☠  UNLUCKY  CARD");
            badgeL.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + color + "; -fx-background-color: " + color + "22;" +
                "-fx-border-color: " + color + "66; -fx-border-width: 1px;" +
                "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 2 10 2 10;"
            );

            Label dismissL = new Label("click to dismiss");
            dismissL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + DIM + ";");

            toast.getChildren().addAll(titleL, nameL, div, descL, badgeL, dismissL);
        } else {
            Label bodyL = new Label("A card was drawn and its effect applied.");
            bodyL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px; -fx-text-fill: " + TEXT + ";");
            bodyL.setWrapText(true);
            bodyL.setMaxWidth(330);
            Label dismissL = new Label("click to dismiss");
            dismissL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + DIM + ";");
            toast.getChildren().addAll(titleL, bodyL, dismissL);
        }

        toast.setOpacity(0);
        boardContainer.getChildren().add(toast);

        Platform.runLater(() -> {
            double bw = boardContainer.getWidth();
            double bh = boardContainer.getHeight();
            toast.applyCss();
            toast.layout();
            toast.setLayoutX((bw - toast.getWidth())  / 2.0);
            toast.setLayoutY(bh * 0.22);

            // 3-D card flip-in on Y axis
            javafx.scene.transform.Rotate flipY = new javafx.scene.transform.Rotate(
                -90, toast.getWidth() / 2.0, toast.getHeight() / 2.0, 0,
                javafx.scene.transform.Rotate.Y_AXIS);
            toast.getTransforms().add(flipY);
            toast.setOpacity(1.0);

            Timeline flipIn = new Timeline(
                new KeyFrame(Duration.ZERO,        new KeyValue(flipY.angleProperty(), -90, Interpolator.EASE_IN)),
                new KeyFrame(Duration.millis(320), new KeyValue(flipY.angleProperty(),   0, Interpolator.EASE_OUT))
            );

            FadeTransition fo = new FadeTransition(Duration.millis(350), toast);
            fo.setToValue(0.0);
            fo.setOnFinished(e -> boardContainer.getChildren().remove(toast));

            SequentialTransition seq = new SequentialTransition(
                flipIn, new PauseTransition(Duration.millis(3800)), fo
            );
            seq.play();

            toast.setOnMouseClicked(e -> {
                seq.stop();
                FadeTransition qf = new FadeTransition(Duration.millis(180), toast);
                qf.setToValue(0.0);
                qf.setOnFinished(ev -> boardContainer.getChildren().remove(toast));
                qf.play();
            });
        });
    }

    // ── Scanline overlay (CRT effect) ─────────────────────────────────────────

    private void addScanlineOverlay() {
        Canvas scanlines = new Canvas();
        scanlines.setMouseTransparent(true);
        scanlines.setOpacity(0.07);

        Runnable draw = () -> {
            double w = getWidth();
            double h = getHeight();
            if (w < 1 || h < 1) return;
            scanlines.setWidth(w);
            scanlines.setHeight(h);
            javafx.scene.canvas.GraphicsContext gc = scanlines.getGraphicsContext2D();
            gc.clearRect(0, 0, w, h);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1.0);
            for (double y = 0; y < h; y += 4) gc.strokeLine(0, y, w, y);
        };

        widthProperty().addListener((obs, o, n)  -> draw.run());
        heightProperty().addListener((obs, o, n) -> draw.run());
        getChildren().add(scanlines);
        Platform.runLater(draw);
    }

    // ── Confusion overlay ─────────────────────────────────────────────────────

    private void initConfusionOverlay() {
        confusionOverlay = new Rectangle();
        confusionOverlay.setFill(Color.web("#FF8800", 0.06));
        confusionOverlay.setMouseTransparent(true);
        confusionOverlay.setVisible(false);
        confusionOverlay.widthProperty().bind(widthProperty());
        confusionOverlay.heightProperty().bind(heightProperty());
        getChildren().add(confusionOverlay);
    }

    // ── Screen flash ──────────────────────────────────────────────────────────

    private void screenFlash(String color) {
        Rectangle flash = new Rectangle();
        flash.setFill(Color.web(color, 0.22));
        flash.setMouseTransparent(true);
        flash.widthProperty().bind(widthProperty());
        flash.heightProperty().bind(heightProperty());
        getChildren().add(flash);
        FadeTransition ft = new FadeTransition(Duration.millis(320), flash);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> {
            flash.widthProperty().unbind();
            flash.heightProperty().unbind();
            getChildren().remove(flash);
        });
        ft.play();
    }

    // ── Ambient background particles ──────────────────────────────────────────

    private void spawnAmbientParticles(Pane container) {
        Random rand = new Random();
        String[] cols = { CYAN, SCARER, LAUGHER, "#FFFFFF" };
        for (int i = 0; i < 26; i++) {
            double size = 2.5 + rand.nextDouble() * 3.5;
            String col  = cols[rand.nextInt(cols.length)];
            Circle p    = new Circle(size);
            p.setFill(Color.web(col, 0.08 + rand.nextDouble() * 0.10));
            p.setEffect(new DropShadow(size * 2.5, Color.web(col, 0.35)));
            p.setMouseTransparent(true);

            double startX = rand.nextDouble() * 670;
            double startY = rand.nextDouble() * 670;
            p.setCenterX(startX);
            p.setCenterY(startY);
            container.getChildren().add(p);

            double dur  = 5000 + rand.nextDouble() * 8000;
            double endX = startX + rand.nextDouble() * 120 - 60;
            double endY = startY + rand.nextDouble() * 120 - 60;
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(p.centerXProperty(), startX),
                    new KeyValue(p.centerYProperty(), startY),
                    new KeyValue(p.opacityProperty(), 0.0)),
                new KeyFrame(Duration.millis(dur * 0.20),
                    new KeyValue(p.opacityProperty(), 1.0, Interpolator.EASE_IN)),
                new KeyFrame(Duration.millis(dur * 0.80),
                    new KeyValue(p.opacityProperty(), 1.0)),
                new KeyFrame(Duration.millis(dur),
                    new KeyValue(p.centerXProperty(), endX, Interpolator.EASE_BOTH),
                    new KeyValue(p.centerYProperty(), endY, Interpolator.EASE_BOTH),
                    new KeyValue(p.opacityProperty(), 0.0, Interpolator.EASE_OUT))
            );
            tl.setDelay(Duration.millis(rand.nextDouble() * 4000));
            tl.setCycleCount(Animation.INDEFINITE);
            tl.setAutoReverse(true);
            tl.play();
        }
    }
}
