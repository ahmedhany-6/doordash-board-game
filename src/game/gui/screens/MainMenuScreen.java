package game.gui.screens;

import game.engine.Role;
import game.gui.AudioManager;
import game.gui.GameApp;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.io.File;

public class MainMenuScreen extends BorderPane {

    private static final String BG      = "#04060E";
    private static final String CYAN    = "#00D4FF";
    private static final String SCARER  = "#8B35FF";
    private static final String LAUGHER = "#FFD700";
    private static final String GOLD    = "#FFD700";
    private static final String TEXT    = "#B8D8E8";
    private static final String DIM     = "#3A5070";
    private static final String WHITE   = "#FFFFFF";
    private static final String RED     = "#FF4455";

    private boolean muted = false;

    public static MainMenuScreen create() { return new MainMenuScreen(); }

    private MainMenuScreen() {
        setStyle("-fx-background-color: " + BG + ";");
        AudioManager.get().playBGM("menu.wav");

        StackPane root = new StackPane();

        // ── Background image — cover scaling (no distortion, crops to fit) ────
        try {
            File bgFile = new File("assets/images/menu_bg.png");
            if (!bgFile.exists()) bgFile = new File("assets/images/menu_bg.jpg");
            if (bgFile.exists()) {
                Image bgImg = new Image(bgFile.toURI().toString());
                root.setBackground(new Background(new BackgroundImage(
                    bgImg,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true)
                )));
            } else {
                System.err.println("[BG] File not found: " + bgFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("[BG] Failed to load background: " + e.getMessage());
        }

        // Dark overlay so cards and text stay readable over the city scene
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(Color.web("#000000", 0.35));
        overlay.setMouseTransparent(true);

        // ── Main content ──────────────────────────────────────────────────────
        BorderPane inner = new BorderPane();
        inner.setStyle("-fx-background-color: transparent;");
        inner.setTop(buildTopBar());
        inner.setCenter(buildCenter());
        inner.setBottom(buildFooter());

        // Outer cyberpunk frame
        Rectangle frame = new Rectangle();
        frame.widthProperty().bind(root.widthProperty().subtract(10));
        frame.heightProperty().bind(root.heightProperty().subtract(10));
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web(CYAN));
        frame.setStrokeWidth(2.0);
        frame.setArcWidth(8);
        frame.setArcHeight(8);
        frame.setEffect(new DropShadow(20, Color.web(CYAN, 0.75)));
        frame.setMouseTransparent(true);

        // Corner bracket decorations
        Label tlC = corner("┌"); StackPane.setAlignment(tlC, Pos.TOP_LEFT);     StackPane.setMargin(tlC, new Insets(5));
        Label trC = corner("┐"); StackPane.setAlignment(trC, Pos.TOP_RIGHT);    StackPane.setMargin(trC, new Insets(5));
        Label blC = corner("└"); StackPane.setAlignment(blC, Pos.BOTTOM_LEFT);  StackPane.setMargin(blC, new Insets(5));
        Label brC = corner("┘"); StackPane.setAlignment(brC, Pos.BOTTOM_RIGHT); StackPane.setMargin(brC, new Insets(5));

        root.getChildren().addAll(overlay, inner, frame, tlC, trC, blC, brC);
        setCenter(root);
    }

    // ── Top eyebrow ───────────────────────────────────────────────────────────

    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(16, 0, 0, 0));

        Region lLine = new Region();
        lLine.setPrefHeight(1);
        lLine.setMaxWidth(280);
        lLine.setStyle("-fx-background-color: linear-gradient(to right, transparent, " + CYAN + "55);");
        HBox.setHgrow(lLine, Priority.SOMETIMES);

        Label eyebrow = new Label("·· WELCOME TO MONSTROPOLIS ··");
        eyebrow.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "; -fx-padding: 0 18 0 18;"
        );
        eyebrow.setEffect(new DropShadow(8, Color.web(CYAN, 0.6)));

        Region rLine = new Region();
        rLine.setPrefHeight(1);
        rLine.setMaxWidth(280);
        rLine.setStyle("-fx-background-color: linear-gradient(to left, transparent, " + CYAN + "55);");
        HBox.setHgrow(rLine, Priority.SOMETIMES);

        bar.getChildren().addAll(lLine, eyebrow, rLine);
        return bar;
    }

    // ── Center: title + cards ─────────────────────────────────────────────────

    private VBox buildCenter() {
        VBox center = new VBox(22);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(0, 20, 0, 20));
        center.getChildren().addAll(buildTitleBlock(), buildCardsRow());
        return center;
    }

    private VBox buildTitleBlock() {
        VBox block = new VBox(4);
        block.setAlignment(Pos.CENTER);

        Text title = new Text("DOORDASH");
        title.setFont(Font.font("Creepster", 96));
        title.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0.0,  Color.web(CYAN)),
            new Stop(0.42, Color.web("#6040FF")),
            new Stop(1.0,  Color.web(SCARER))
        ));
        pulseTextGlow(title, CYAN);

        HBox tagline = new HBox(10);
        tagline.setAlignment(Pos.CENTER);
        Label scare = bigLabel("SCARE",     SCARER,  32);
        Label vs    = bigLabel("vs",        TEXT,    20);
        Label laugh = bigLabel("LAUGH",     LAUGHER, 32);
        Label td    = bigLabel("TOUCHDOWN", WHITE,   32);
        scare.setEffect(new DropShadow(16, Color.web(SCARER,  0.8)));
        laugh.setEffect(new DropShadow(16, Color.web(LAUGHER, 0.8)));
        tagline.getChildren().addAll(scare, vs, laugh, td);

        Region sep = new Region();
        sep.setPrefHeight(1);
        sep.setPrefWidth(500);
        sep.setStyle("-fx-background-color: " + CYAN + "44;");

        Label choose = new Label("CHOOSE YOUR ROLE  &  START THE GAME");
        choose.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "99;"
        );

        block.getChildren().addAll(title, tagline, sep, choose);
        return block;
    }

    private HBox buildCardsRow() {
        HBox row = new HBox(0);
        row.setAlignment(Pos.CENTER);

        StackPane scarerCard = buildCard(
            Role.SCARER, "sulley.png",
            SCARER, SCARER,
            "#060120", "#0C0335",
            "SCARER", "EMBRACE THE POWER\nOF SCREAMS",
            false
        );

        VBox divider = buildLightningDivider();

        StackPane laugherCard = buildCard(
            Role.LAUGHER, "mike.png",
            LAUGHER, LAUGHER,
            "#010E04", "#03180A",
            "LAUGHER", "UNLEASH THE ENERGY\nOF LAUGHTER",
            true
        );

        row.getChildren().addAll(scarerCard, divider, laugherCard);

        // Slide cards up from below on load
        slideUpEntrance(scarerCard,  0);
        slideUpEntrance(divider,    80);
        slideUpEntrance(laugherCard,160);

        return row;
    }

    private void slideUpEntrance(javafx.scene.Node node, double delayMs) {
        node.setOpacity(0);
        node.setTranslateY(40);
        FadeTransition ft = new FadeTransition(Duration.millis(420), node);
        ft.setFromValue(0); ft.setToValue(1.0);
        TranslateTransition tt = new TranslateTransition(Duration.millis(420), node);
        tt.setFromY(40); tt.setToY(0);
        tt.setInterpolator(Interpolator.EASE_OUT);
        ParallelTransition pt = new ParallelTransition(ft, tt);
        pt.setDelay(Duration.millis(delayMs));
        pt.play();
    }

    private StackPane buildCard(Role role, String imgFile,
                                 String textColor, String borderColor,
                                 String bgDark, String bgMid,
                                 String roleStr, String desc,
                                 boolean imageOnLeft) {
        StackPane card = new StackPane();
        card.setPrefWidth(470);
        card.setPrefHeight(250);
        card.setCursor(Cursor.HAND);

        Rectangle bg = new Rectangle();
        bg.widthProperty().bind(card.widthProperty());
        bg.heightProperty().bind(card.heightProperty());
        bg.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0.0, Color.web(bgDark, 0.82)),
            new Stop(0.5, Color.web(bgMid,  0.82)),
            new Stop(1.0, Color.web(bgDark, 0.82))
        ));
        bg.setStroke(Color.web(borderColor));
        bg.setStrokeWidth(2.5);
        bg.setArcWidth(18);
        bg.setArcHeight(18);

        Rectangle innerTint = new Rectangle();
        innerTint.widthProperty().bind(card.widthProperty());
        innerTint.heightProperty().bind(card.heightProperty());
        innerTint.setFill(Color.web(textColor, 0.04));
        innerTint.setArcWidth(18);
        innerTint.setArcHeight(18);
        innerTint.setMouseTransparent(true);

        HBox content = new HBox(16);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20, 32, 20, 32));

        VBox textCol = new VBox(8);
        textCol.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        Label roleLabel = new Label(roleStr);
        roleLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 50px; -fx-text-fill: " + textColor + ";"
        );
        roleLabel.setEffect(new DropShadow(22, Color.web(textColor, 0.9)));

        Label descLabel = new Label(desc);
        descLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT + ";"
        );
        textCol.getChildren().addAll(roleLabel, descLabel);

        ImageView charImg = loadImage(imgFile, 0, 190);
        // Breathing scale animation on character image
        ScaleTransition breath = new ScaleTransition(Duration.seconds(2.4), charImg);
        breath.setFromX(1.00); breath.setToX(1.06);
        breath.setFromY(1.00); breath.setToY(1.06);
        breath.setAutoReverse(true);
        breath.setCycleCount(Timeline.INDEFINITE);
        breath.setInterpolator(Interpolator.EASE_BOTH);
        breath.play();

        StackPane imgBox = new StackPane(charImg);
        imgBox.setPrefWidth(190);
        imgBox.setMinWidth(190);
        imgBox.setAlignment(Pos.CENTER);
        if (charImg.getImage() == null) {
            // JavaFX shape fallback — no emoji
            Circle fallbackCircle = new Circle(42);
            fallbackCircle.setFill(Color.web(textColor, 0.18));
            fallbackCircle.setStroke(Color.web(textColor, 0.7));
            fallbackCircle.setStrokeWidth(3);
            fallbackCircle.setEffect(new DropShadow(20, Color.web(textColor)));
            Label fb = new Label(role == Role.SCARER ? "S" : "L");
            fb.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 48px; -fx-text-fill: " + textColor + ";");
            imgBox.getChildren().addAll(fallbackCircle, fb);
        }

        if (imageOnLeft) {
            content.getChildren().addAll(imgBox, textCol);
        } else {
            content.getChildren().addAll(textCol, imgBox);
        }

        Rectangle hoverTint = new Rectangle();
        hoverTint.widthProperty().bind(card.widthProperty());
        hoverTint.heightProperty().bind(card.heightProperty());
        hoverTint.setFill(Color.web(textColor, 0.0));
        hoverTint.setArcWidth(18);
        hoverTint.setArcHeight(18);
        hoverTint.setMouseTransparent(true);

        card.getChildren().addAll(bg, innerTint, content, hoverTint);
        card.setEffect(new DropShadow(18, Color.web(borderColor, 0.45)));

        card.setOnMouseEntered(e -> {
            hoverTint.setFill(Color.web(textColor, 0.10));
            card.setEffect(new DropShadow(40, Color.web(borderColor, 0.95)));
        });
        card.setOnMouseExited(e -> {
            hoverTint.setFill(Color.web(textColor, 0.0));
            card.setEffect(new DropShadow(18, Color.web(borderColor, 0.45)));
        });
        card.setOnMouseClicked(e -> {
            AudioManager.get().playSFX("select.wav");
            GameApp.navigateTo(MonsterSelectScreen.forPlayer1(role));
        });

        return card;
    }

    private VBox buildLightningDivider() {
        VBox div = new VBox(4);
        div.setAlignment(Pos.CENTER);
        div.setPrefWidth(62);
        div.setMinWidth(62);

        Region topLine = new Region();
        topLine.setPrefWidth(2);
        topLine.setPrefHeight(60);
        topLine.setStyle("-fx-background-color: linear-gradient(to bottom, transparent, " + SCARER + ");");
        topLine.setEffect(new DropShadow(8, Color.web(SCARER, 0.8)));

        Label bolt = new Label("⚡");
        bolt.setStyle("-fx-font-size: 32px;");
        DropShadow lo = new DropShadow(12, Color.web("#FFFFFF", 0.55));
        DropShadow hi = new DropShadow(36, Color.web("#FFFFFF", 0.95));
        hi.setSpread(0.18);
        Timeline t = new Timeline(
            new KeyFrame(Duration.ZERO,         ev -> bolt.setEffect(lo)),
            new KeyFrame(Duration.seconds(0.9), ev -> bolt.setEffect(hi)),
            new KeyFrame(Duration.seconds(1.8), ev -> bolt.setEffect(lo))
        );
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();

        Region botLine = new Region();
        botLine.setPrefWidth(2);
        botLine.setPrefHeight(60);
        botLine.setStyle("-fx-background-color: linear-gradient(to top, transparent, " + GOLD + ");");
        botLine.setEffect(new DropShadow(8, Color.web(GOLD, 0.8)));

        div.getChildren().addAll(topLine, bolt, botLine);
        return div;
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    private VBox buildFooter() {
        Region topLine = new Region();
        topLine.setPrefHeight(1);
        topLine.setStyle("-fx-background-color: " + CYAN + "44;");

        HBox footer = new HBox(0);
        footer.setPrefHeight(54);
        footer.setPadding(new Insets(0, 14, 0, 14));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: rgba(2,4,10,0.82);");

        // ── SETTINGS: speaker icon toggles between SOUND ON / SOUND OFF ──────
        Polygon speakerBody = buildSpeakerBody();
        Arc[]  waves  = buildSoundWaves();
        Line[] muteX  = buildMuteLines();
        Group speakerGroup = new Group(speakerBody, waves[0], waves[1], muteX[0], muteX[1]);

        Label settingsLbl = new Label("SOUND  ON");
        settingsLbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + WHITE + ";"
        );

        StackPane settingsBtn = buildIconBtn(speakerGroup, settingsLbl, CYAN);
        settingsBtn.setOnMouseClicked(e -> {
            muted = !muted;
            AudioManager.get().toggleMute();
            waves[0].setVisible(!muted);
            waves[1].setVisible(!muted);
            muteX[0].setVisible(muted);
            muteX[1].setVisible(muted);
            settingsLbl.setText(muted ? "SOUND  OFF" : "SOUND  ON");
            settingsLbl.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 10px;" +
                "-fx-font-weight: bold; -fx-text-fill: " + (muted ? RED : WHITE) + ";"
            );
        });

        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);

        // ── CENTER M logo ─────────────────────────────────────────────────────
        HBox centerLogo = buildCenterLogo();

        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);

        // ── INSTRUCTIONS: info icon ───────────────────────────────────────────
        Node infoIcon = buildInfoIcon();
        Label instrLbl = new Label("HOW TO PLAY");
        instrLbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 10px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + WHITE + ";"
        );
        StackPane instrBtn = buildIconBtn(infoIcon, instrLbl, CYAN);
        instrBtn.setOnMouseClicked(e -> GameApp.navigateTo(InstructionsScreen.create()));

        footer.getChildren().addAll(settingsBtn, sp1, centerLogo, sp2, instrBtn);

        HBox botBar = new HBox();
        botBar.setPrefHeight(3);
        botBar.setStyle("-fx-background-color: " + CYAN + ";");
        botBar.setEffect(new DropShadow(8, Color.web(CYAN, 0.85)));

        return new VBox(topLine, footer, botBar);
    }

    // ── Icon button factory ───────────────────────────────────────────────────

    private StackPane buildIconBtn(Node icon, Label textLabel, String accentColor) {
        StackPane btn = new StackPane();
        btn.setCursor(Cursor.HAND);
        btn.setPrefWidth(130);
        btn.setPrefHeight(36);
        btn.setMinWidth(130);
        btn.setMinHeight(36);

        Rectangle bg = new Rectangle();
        bg.widthProperty().bind(btn.widthProperty());
        bg.heightProperty().bind(btn.heightProperty());
        bg.setFill(Color.web("#000819", 0.90));
        bg.setStroke(Color.web(accentColor));
        bg.setStrokeWidth(2.0);
        bg.setArcWidth(12);
        bg.setArcHeight(12);

        Rectangle tint = new Rectangle();
        tint.widthProperty().bind(btn.widthProperty());
        tint.heightProperty().bind(btn.heightProperty());
        tint.setFill(Color.web(accentColor, 0.0));
        tint.setArcWidth(12);
        tint.setArcHeight(12);
        tint.setMouseTransparent(true);

        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        content.setMouseTransparent(true);
        content.setSpacing(6);
        content.getChildren().addAll(icon, textLabel);

        btn.getChildren().addAll(bg, tint, content);
        btn.setEffect(new DropShadow(10, Color.web(accentColor, 0.40)));

        btn.setOnMouseEntered(e -> {
            tint.setFill(Color.web(accentColor, 0.12));
            btn.setEffect(new DropShadow(26, Color.web(accentColor, 1.0)));
        });
        btn.setOnMouseExited(e -> {
            tint.setFill(Color.web(accentColor, 0.0));
            btn.setEffect(new DropShadow(10, Color.web(accentColor, 0.40)));
        });
        return btn;
    }

    // ── Speaker icon ──────────────────────────────────────────────────────────

    private Polygon buildSpeakerBody() {
        // Trapezoid: rectangular body (x 0–5) + widening cone (x 5–11)
        Polygon body = new Polygon(0.0, 4.0, 5.0, 4.0, 11.0, 0.0, 11.0, 14.0, 5.0, 10.0, 0.0, 10.0);
        body.setFill(Color.web(CYAN));
        return body;
    }

    private Arc[] buildSoundWaves() {
        Arc w1 = new Arc(14, 7, 4.5, 5.5, -55, 110);
        w1.setType(ArcType.OPEN);
        w1.setFill(Color.TRANSPARENT);
        w1.setStroke(Color.web(CYAN));
        w1.setStrokeWidth(1.6);
        w1.setStrokeLineCap(StrokeLineCap.ROUND);

        Arc w2 = new Arc(14, 7, 8.0, 9.0, -55, 110);
        w2.setType(ArcType.OPEN);
        w2.setFill(Color.TRANSPARENT);
        w2.setStroke(Color.web(CYAN, 0.5));
        w2.setStrokeWidth(1.6);
        w2.setStrokeLineCap(StrokeLineCap.ROUND);

        return new Arc[]{w1, w2};
    }

    private Line[] buildMuteLines() {
        Line l1 = new Line(12, 1, 23, 13);
        l1.setStroke(Color.web(RED));
        l1.setStrokeWidth(2.5);
        l1.setStrokeLineCap(StrokeLineCap.ROUND);
        l1.setVisible(false);

        Line l2 = new Line(23, 1, 12, 13);
        l2.setStroke(Color.web(RED));
        l2.setStrokeWidth(2.5);
        l2.setStrokeLineCap(StrokeLineCap.ROUND);
        l2.setVisible(false);

        return new Line[]{l1, l2};
    }

    // ── Info icon ─────────────────────────────────────────────────────────────

    private Node buildInfoIcon() {
        Circle ring = new Circle(7);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web(CYAN));
        ring.setStrokeWidth(1.5);
        ring.setEffect(new DropShadow(5, Color.web(CYAN, 0.7)));

        Label i = new Label("i");
        i.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
        );
        return new StackPane(ring, i);
    }

    // ── Center M logo ─────────────────────────────────────────────────────────

    private HBox buildCenterLogo() {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(dot(0.5), dot(0.35), dot(0.2));

        StackPane mBtn = new StackPane();
        mBtn.setCursor(Cursor.HAND);
        mBtn.setPrefWidth(72);
        mBtn.setPrefHeight(44);
        mBtn.setMinWidth(72);
        mBtn.setMinHeight(44);

        Rectangle mBg = new Rectangle();
        mBg.widthProperty().bind(mBtn.widthProperty());
        mBg.heightProperty().bind(mBtn.heightProperty());
        mBg.setFill(Color.web("#000819", 0.90));
        mBg.setStroke(Color.web(CYAN));
        mBg.setStrokeWidth(2.0);
        mBg.setArcWidth(12);
        mBg.setArcHeight(12);

        Rectangle mTint = new Rectangle();
        mTint.widthProperty().bind(mBtn.widthProperty());
        mTint.heightProperty().bind(mBtn.heightProperty());
        mTint.setFill(Color.web(CYAN, 0.0));
        mTint.setArcWidth(12);
        mTint.setArcHeight(12);
        mTint.setMouseTransparent(true);

        VBox mContent = new VBox(3);
        mContent.setAlignment(Pos.CENTER);
        mContent.setMouseTransparent(true);

        Label mLetter = new Label("M");
        mLetter.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 17px; -fx-text-fill: " + WHITE + ";"
        );
        mLetter.setEffect(new DropShadow(8, Color.web(CYAN, 0.7)));

        mContent.getChildren().addAll(mLetter, buildEyeIcon());
        mBtn.getChildren().addAll(mBg, mTint, mContent);
        mBtn.setEffect(new DropShadow(10, Color.web(CYAN, 0.40)));

        mBtn.setOnMouseEntered(e -> {
            mTint.setFill(Color.web(CYAN, 0.12));
            mBtn.setEffect(new DropShadow(26, Color.web(CYAN, 1.0)));
        });
        mBtn.setOnMouseExited(e -> {
            mTint.setFill(Color.web(CYAN, 0.0));
            mBtn.setEffect(new DropShadow(10, Color.web(CYAN, 0.40)));
        });

        row.getChildren().addAll(mBtn, dot(0.2), dot(0.35), dot(0.5));
        return row;
    }

    // ── Eye icon (Monsters Inc. style) ────────────────────────────────────────

    private Node buildEyeIcon() {
        Ellipse outer = new Ellipse(12, 4.5);
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(Color.web(CYAN));
        outer.setStrokeWidth(1.5);

        Circle iris = new Circle(3.5);
        iris.setFill(Color.web(CYAN, 0.22));
        iris.setStroke(Color.web(CYAN));
        iris.setStrokeWidth(1.0);

        Circle pupil = new Circle(1.5);
        pupil.setFill(Color.web(CYAN));

        StackPane eye = new StackPane(outer, iris, pupil);
        eye.setEffect(new DropShadow(6, Color.web(CYAN, 0.8)));
        return eye;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Rectangle dot(double opacity) {
        Rectangle d = new Rectangle(5, 5);
        d.setFill(Color.web(CYAN, opacity));
        d.setArcWidth(5);
        d.setArcHeight(5);
        return d;
    }

    private Label bigLabel(String text, String color, int size) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        return l;
    }

    private Label corner(String symbol) {
        Label l = new Label(symbol);
        l.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 30px;" +
            "-fx-text-fill: " + CYAN + "; -fx-opacity: 0.8;"
        );
        l.setEffect(new DropShadow(10, Color.web(CYAN, 0.6)));
        return l;
    }

    private ImageView loadImage(String filename, double fitWidth, double fitHeight) {
        ImageView iv = new ImageView();
        try {
            File f = new File("assets/images/" + filename);
            if (f.exists()) {
                Image img = new Image(f.toURI().toString());
                iv.setImage(img);
                if (fitWidth  > 0) iv.setFitWidth(fitWidth);
                if (fitHeight > 0) iv.setFitHeight(fitHeight);
                iv.setPreserveRatio(true);
                iv.setSmooth(true);
            }
        } catch (Exception ignored) {}
        return iv;
    }

    private void pulseTextGlow(Text t, String color) {
        DropShadow lo = new DropShadow(22, Color.web(color, 0.45));
        DropShadow hi = new DropShadow(60, Color.web(color, 1.0));
        hi.setSpread(0.22);
        Timeline tl = new Timeline(
            new KeyFrame(Duration.ZERO,         e -> t.setEffect(lo)),
            new KeyFrame(Duration.seconds(1.8), e -> t.setEffect(hi)),
            new KeyFrame(Duration.seconds(3.6), e -> t.setEffect(lo))
        );
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();
    }
}
