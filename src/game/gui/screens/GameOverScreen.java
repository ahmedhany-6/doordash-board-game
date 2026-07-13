package game.gui.screens;

import game.engine.Role;
import game.gui.AudioManager;
import game.gui.GameApp;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.io.File;
import java.util.Random;

public class GameOverScreen extends BorderPane {

    private static final String BG      = "#070C1A";
    private static final String PANEL   = "#0D1530";
    private static final String CYAN    = "#00D4FF";
    private static final String SCARER  = "#8B35FF";
    private static final String LAUGHER = "#FFD700";
    private static final String TEXT    = "#B8D8E8";
    private static final String DIM     = "#3A5070";
    private static final String GOLD    = "#FFD700";
    private static final String RED     = "#FF3355";

    public GameOverScreen(String winnerName, boolean playerWon, Role playerRole,
                          int playerEnergy, int opponentEnergy, boolean vsHuman) {
        setStyle("-fx-background-color: " + BG + ";");
        AudioManager.get().playBGM(playerWon ? "win.wav" : "lose.wav");
        buildContent(winnerName, playerWon, playerRole, playerEnergy, opponentEnergy, vsHuman);
    }

    private void buildTopBar() {
        HBox b = new HBox();
        b.setPrefHeight(4);
        b.setStyle("-fx-background-color: " + GOLD + ";");
        b.setEffect(new DropShadow(10, Color.web(GOLD)));
        setTop(b);
    }

    private void buildBottomBar() {
        HBox b = new HBox();
        b.setPrefHeight(4);
        b.setStyle("-fx-background-color: " + GOLD + ";");
        b.setEffect(new DropShadow(10, Color.web(GOLD)));
        setBottom(b);
    }

    private void buildContent(String winnerName, boolean playerWon, Role playerRole,
                              int playerEnergy, int opponentEnergy, boolean vsHuman) {
        // Winner's role determines which character image to show
        Role winnerRole = playerWon ? playerRole
                                    : (playerRole == Role.SCARER ? Role.LAUGHER : Role.SCARER);
        String imgFile  = winnerRole == Role.SCARER ? "sulley.png" : "mike.png";
        String accent   = playerWon ? GOLD : RED;
        String roleAccent = winnerRole == Role.SCARER ? SCARER : LAUGHER;

        // ── Character panel (left side) ───────────────────────────────────────
        StackPane charPanel = new StackPane();
        charPanel.setPrefWidth(380);
        charPanel.setMaxHeight(Double.MAX_VALUE);
        charPanel.setStyle("-fx-background-color: transparent;");

        // Base fill — binds to panel size so no dark strips show
        Rectangle bgRect = new Rectangle();
        bgRect.widthProperty().bind(charPanel.widthProperty());
        bgRect.heightProperty().bind(charPanel.heightProperty());
        bgRect.setFill(Color.web(winnerRole == Role.SCARER ? "#1C0038" : "#062014"));
        charPanel.getChildren().add(bgRect);

        // Colour tint overlay
        Rectangle grad = new Rectangle();
        grad.widthProperty().bind(charPanel.widthProperty());
        grad.heightProperty().bind(charPanel.heightProperty());
        grad.setFill(Color.web(roleAccent, 0.18));
        grad.setMouseTransparent(true);
        charPanel.getChildren().add(grad);

        // Role badge
        Label roleL = new Label(winnerRole == Role.SCARER ? "SCARER" : "LAUGHER");
        roleL.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + roleAccent + ";" +
            "-fx-background-color: " + roleAccent + "22;" +
            "-fx-border-color: " + roleAccent + "88; -fx-border-width: 1.5px;" +
            "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 5 18 5 18;"
        );
        roleL.setEffect(new DropShadow(8, Color.web(roleAccent)));

        VBox charContent = new VBox(24);
        charContent.setAlignment(Pos.CENTER);
        charContent.getChildren().add(roleL);

        ImageView charImg = loadImage(imgFile, 300);
        if (charImg.getImage() != null) {
            charContent.getChildren().add(charImg);
        } else {
            Label emoji = new Label(winnerRole == Role.SCARER ? "👹" : "👾");
            emoji.setStyle("-fx-font-size: 100px;");
            emoji.setEffect(new DropShadow(20, Color.web(roleAccent)));
            charContent.getChildren().add(emoji);
        }

        charPanel.getChildren().add(charContent);

        // Vertical glow divider
        VBox divider = new VBox();
        divider.setMinWidth(2);
        divider.setMaxWidth(2);
        divider.setMaxHeight(Double.MAX_VALUE);
        divider.setStyle("-fx-background-color: " + roleAccent + ";");
        divider.setEffect(new DropShadow(12, Color.web(roleAccent)));

        // ── Text content (right side) ─────────────────────────────────────────
        VBox textPanel = new VBox(26);
        textPanel.setAlignment(Pos.CENTER);
        textPanel.setMaxHeight(Double.MAX_VALUE);
        textPanel.setPadding(new Insets(60, 60, 60, 60));
        HBox.setHgrow(textPanel, Priority.ALWAYS);

        // Result title — bounces in
        String resultText;
        if (vsHuman && playerWon)       resultText = "PLAYER 1\nWINS!";
        else if (vsHuman && !playerWon) resultText = "PLAYER 2\nWINS!";
        else                            resultText = playerWon ? "VICTORY!" : "DEFEATED";
        String resultColor = playerWon ? GOLD : RED;
        Label result = new Label(resultText);
        result.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 100px; -fx-text-fill: " + resultColor + ";");
        pulseGlow(result, resultColor);
        bounceIn(result);

        // Winner name headline
        Label winnerL = new Label(winnerName.toUpperCase() + "  WINS");
        winnerL.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 24px;" +
            "-fx-text-fill: " + roleAccent + ";"
        );
        winnerL.setEffect(new DropShadow(12, Color.web(roleAccent, 0.55)));

        // Flavour text
        String flavour = playerWon
            ? "You reached position 99 with enough energy to power Monstropolis!"
            : "The opponent crossed the finish line first. Better luck next time!";
        Label flavourL = new Label(flavour);
        flavourL.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                          "-fx-text-fill: " + TEXT + "; -fx-wrap-text: true;");
        flavourL.setMaxWidth(540);
        flavourL.setWrapText(true);

        Rectangle div = new Rectangle(460, 1);
        div.setFill(Color.web(GOLD, 0.3));

        // Final energy stats — numbers count up
        String p1Label = vsHuman ? "P1 FINAL ENERGY" : "YOUR FINAL ENERGY";
        String p2Label = vsHuman ? "P2 FINAL ENERGY" : "OPP FINAL ENERGY";
        HBox stats = new HBox(24);
        stats.setAlignment(Pos.CENTER);
        Label p1Val = new Label("0");
        Label p2Val = new Label("0");
        stats.getChildren().addAll(
            energyStatBox(p1Label, p1Val, playerWon ? GOLD : DIM),
            energyStatBox(p2Label, p2Val, playerWon ? DIM  : GOLD)
        );
        countUp(p1Val, playerEnergy,   350);
        countUp(p2Val, opponentEnergy, 550);

        // Action buttons
        HBox buttons = new HBox(18);
        buttons.setAlignment(Pos.CENTER);
        Button again  = actionBtn("▶  PLAY AGAIN",    CYAN);
        Button swap   = actionBtn("⇄  SWITCH ROLE",   GOLD);
        Button menu   = actionBtn("⏏  MAIN MENU",     DIM);

        Role opposite = playerRole == Role.SCARER ? Role.LAUGHER : Role.SCARER;
        again.setOnAction(e -> GameApp.replayGame());
        swap.setOnAction(e  -> GameApp.navigateTo(MonsterSelectScreen.forPlayer1(opposite)));
        menu.setOnAction(e  -> GameApp.showMainMenu());

        buttons.getChildren().addAll(again, swap, menu);

        Label badge = new Label("You played as  " + playerRole + "  ·  " +
                                (playerWon ? "WINNER 🏆" : "RUNNER-UP"));
        badge.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-text-fill: " + DIM + ";");

        textPanel.getChildren().addAll(result, winnerL, flavourL, div, stats, buttons, badge);

        // ── Assemble ──────────────────────────────────────────────────────────
        HBox body = new HBox(charPanel, divider, textPanel);
        body.setMaxHeight(Double.MAX_VALUE);
        body.setFillHeight(true);

        // Particle burst overlay
        StackPane root = new StackPane(body);
        setCenter(root);

        // Fire particles after a short delay so layout is ready
        PauseTransition wait = new PauseTransition(Duration.millis(200));
        wait.setOnFinished(e -> spawnParticles(root, playerWon ? accent : RED));
        wait.play();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Button actionBtn(String text, String color) {
        Button b = new Button(text);
        String base =
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + color + "; -fx-background-color: " + color + "18;" +
            "-fx-border-color: " + color + "; -fx-border-width: 2px;" +
            "-fx-border-radius: 4px; -fx-background-radius: 4px;" +
            "-fx-padding: 11 26 11 26; -fx-cursor: hand;" +
            "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;" +
            "-fx-background-insets: 0;";
        b.setStyle(base);
        b.setEffect(new DropShadow(10, Color.web(color, 0.4)));
        b.setOnMouseEntered(e -> {
            b.setStyle(base + "-fx-background-color: " + color + "30;");
            b.setEffect(new DropShadow(20, Color.web(color, 0.75)));
        });
        b.setOnMouseExited(e -> {
            b.setStyle(base);
            b.setEffect(new DropShadow(10, Color.web(color, 0.4)));
        });
        return b;
    }

    private ImageView loadImage(String filename, double fitWidth) {
        ImageView iv = new ImageView();
        try {
            File f = new File("assets/images/" + filename);
            if (f.exists()) {
                Image img = new Image(f.toURI().toString());
                iv.setImage(img);
                iv.setFitWidth(fitWidth);
                iv.setPreserveRatio(true);
                iv.setSmooth(true);
            }
        } catch (Exception ignored) {}
        return iv;
    }

    private VBox energyStatBox(String title, Label valueL, String color) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setStyle(
            "-fx-background-color: " + color + "10;" +
            "-fx-border-color: " + color + "44; -fx-border-width: 1px;" +
            "-fx-border-radius: 6px; -fx-background-radius: 6px;" +
            "-fx-padding: 8 20 8 20;"
        );
        Label titleL = new Label(title);
        titleL.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 9px;" +
                        "-fx-font-weight: bold; -fx-text-fill: " + color + ";");
        valueL.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 32px; -fx-text-fill: " + color + ";");
        valueL.setEffect(new DropShadow(10, Color.web(color, 0.6)));
        box.getChildren().addAll(titleL, valueL);
        return box;
    }

    // ── Bounce-in animation ───────────────────────────────────────────────────

    private void bounceIn(javafx.scene.Node node) {
        node.setScaleX(0); node.setScaleY(0);
        Timeline tl = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(node.scaleXProperty(), 0.0),
                new KeyValue(node.scaleYProperty(), 0.0)),
            new KeyFrame(Duration.millis(380),
                new KeyValue(node.scaleXProperty(), 1.15, Interpolator.EASE_OUT),
                new KeyValue(node.scaleYProperty(), 1.15, Interpolator.EASE_OUT)),
            new KeyFrame(Duration.millis(500),
                new KeyValue(node.scaleXProperty(), 0.93),
                new KeyValue(node.scaleYProperty(), 0.93)),
            new KeyFrame(Duration.millis(600),
                new KeyValue(node.scaleXProperty(), 1.00),
                new KeyValue(node.scaleYProperty(), 1.00))
        );
        tl.play();
    }

    // ── Count-up number animation ─────────────────────────────────────────────

    private void countUp(Label label, int target, double delayMs) {
        int steps = Math.min(target, 60);
        double duration = 900;
        Timeline tl = new Timeline();
        for (int i = 0; i <= steps; i++) {
            final int val = (int) Math.round(target * (double) i / steps);
            tl.getKeyFrames().add(new KeyFrame(
                Duration.millis(duration * i / steps),
                e -> label.setText(String.valueOf(val))
            ));
        }
        tl.setDelay(Duration.millis(delayMs));
        tl.play();
    }

    // ── Particle burst ────────────────────────────────────────────────────────

    private void spawnParticles(StackPane root, String baseColor) {
        String[] colors = { GOLD, CYAN, baseColor, "#FF88AA", "#88FFCC", "#FFFFFF" };
        Random rng = new Random();
        double cx = root.getWidth()  / 2.0;
        double cy = root.getHeight() / 2.0;
        if (cx < 10 || cy < 10) { cx = 600; cy = 300; }

        for (int i = 0; i < 55; i++) {
            String col = colors[rng.nextInt(colors.length)];
            double r   = 4 + rng.nextDouble() * 7;
            Circle p   = new Circle(cx, cy, r);
            p.setFill(Color.web(col, 0.90));
            p.setEffect(new DropShadow(r * 2, Color.web(col)));
            root.getChildren().add(p);

            double angle   = rng.nextDouble() * Math.PI * 2;
            double dist    = 120 + rng.nextDouble() * 320;
            double tx      = Math.cos(angle) * dist;
            double ty      = Math.sin(angle) * dist;
            long   dur     = 700 + rng.nextInt(600);
            long   delay   = rng.nextInt(300);

            TranslateTransition tt = new TranslateTransition(Duration.millis(dur), p);
            tt.setToX(tx); tt.setToY(ty);
            tt.setInterpolator(Interpolator.EASE_OUT);

            FadeTransition ft = new FadeTransition(Duration.millis(dur), p);
            ft.setFromValue(0.90); ft.setToValue(0.0);

            ParallelTransition pt = new ParallelTransition(tt, ft);
            pt.setDelay(Duration.millis(delay));
            pt.setOnFinished(e -> root.getChildren().remove(p));
            pt.play();
        }
    }

    private void pulseGlow(Label label, String color) {
        DropShadow lo = new DropShadow(18, Color.web(color, 0.45));
        DropShadow hi = new DropShadow(55, Color.web(color, 1.0));
        hi.setSpread(0.22);
        Timeline t = new Timeline(
            new KeyFrame(Duration.ZERO,         e -> label.setEffect(lo)),
            new KeyFrame(Duration.seconds(1.0), e -> label.setEffect(hi)),
            new KeyFrame(Duration.seconds(2.0), e -> label.setEffect(lo))
        );
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();
    }
}
