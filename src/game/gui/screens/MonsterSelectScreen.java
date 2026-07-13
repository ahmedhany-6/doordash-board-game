package game.gui.screens;

import game.engine.Role;
import game.engine.dataloader.DataLoader;
import game.engine.monsters.*;
import game.gui.AudioManager;
import game.gui.GameApp;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.util.Duration;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MonsterSelectScreen extends BorderPane {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG      = "#04060E";
    private static final String PANEL   = "#0B1228";
    private static final String CYAN    = "#00D4FF";
    private static final String SCARER  = "#8B35FF";
    private static final String LAUGHER = "#FFD700";
    private static final String TEXT    = "#B8D8E8";
    private static final String DIM     = "#3A5070";
    private static final String GOLD    = "#FFD700";
    private static final String RED     = "#FF4455";

    private static final String DASHER_COLOR      = "#00D4FF";
    private static final String DYNAMO_COLOR      = "#FF8C00";
    private static final String MULTITASKER_COLOR = "#00CC66";
    private static final String SCHEMER_COLOR     = "#FF3355";

    // ── State ─────────────────────────────────────────────────────────────────
    private final Role    role;
    private final boolean isP2;
    private final Monster p1Monster;   // only set when isP2=true
    private final Role    p1Role;      // only set when isP2=true

    private List<Monster>   monsters;
    private Monster         selectedMonster = null;

    // ── UI refs ───────────────────────────────────────────────────────────────
    private Label  selectedLabel;
    private Label  confirmBtn;
    private Label  vsAiBtn;
    private Label  vsHumanBtn;

    // ── Factory methods ───────────────────────────────────────────────────────

    public static MonsterSelectScreen forPlayer1(Role role) {
        return new MonsterSelectScreen(role, false, null, null);
    }

    public static MonsterSelectScreen forPlayer2(Role p2Role, Monster p1Monster, Role p1Role) {
        return new MonsterSelectScreen(p2Role, true, p1Monster, p1Role);
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    private MonsterSelectScreen(Role role, boolean isP2, Monster p1Monster, Role p1Role) {
        this.role      = role;
        this.isP2      = isP2;
        this.p1Monster = p1Monster;
        this.p1Role    = p1Role;

        setStyle("-fx-background-color: " + BG + ";");

        try {
            this.monsters = DataLoader.readMonsters();
            // Filter to show only monsters for this role
            monsters.removeIf(m -> m.getRole() != role);
        } catch (Exception e) {
            this.monsters = new ArrayList<>();
        }

        setTop(buildHeader());
        setCenter(buildCardGrid());
        setBottom(buildFooter());
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private VBox buildHeader() {
        String accentColor = role == Role.SCARER ? SCARER : LAUGHER;

        // Role-colored top accent bar
        HBox topBar = new HBox();
        topBar.setPrefHeight(3);
        topBar.setStyle("-fx-background-color: " + accentColor + ";");
        topBar.setEffect(new DropShadow(8, Color.web(accentColor, 0.9)));

        HBox bar = new HBox(16);
        bar.setPadding(new Insets(18, 28, 18, 28));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: " + PANEL + ";");

        Label title = new Label("SELECT YOUR MONSTER");
        title.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 46px; -fx-text-fill: " + accentColor + ";"
        );
        title.setEffect(new DropShadow(20, Color.web(accentColor, 0.7)));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        String roleName = role == Role.SCARER ? "SCARER" : "LAUGHER";
        Label roleBadge = new Label("  " + roleName + "  ");
        roleBadge.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + accentColor + ";" +
            "-fx-background-color: " + accentColor + "22;" +
            "-fx-border-color: " + accentColor + "88; -fx-border-width: 1.5px;" +
            "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 5 16 5 16;"
        );
        roleBadge.setEffect(new DropShadow(6, Color.web(accentColor, 0.5)));

        String playerLabel = isP2 ? "PLAYER 2" : "PLAYER 1";
        Label playerL = new Label(playerLabel);
        playerL.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT + ";"
        );

        bar.getChildren().addAll(title, sp, roleBadge, playerL);
        return new VBox(topBar, bar);
    }

    // ── Card grid ─────────────────────────────────────────────────────────────

    private javafx.scene.control.ScrollPane buildCardGrid() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(30, 20, 30, 20));

        for (int i = 0; i < monsters.size(); i++) {
            VBox card = buildMonsterCard(monsters.get(i));
            row.getChildren().add(card);
            // Staggered slide-up entrance
            card.setOpacity(0);
            card.setTranslateY(50);
            FadeTransition ft = new FadeTransition(Duration.millis(380), card);
            ft.setFromValue(0); ft.setToValue(1.0);
            TranslateTransition tt = new TranslateTransition(Duration.millis(380), card);
            tt.setFromY(50); tt.setToY(0);
            tt.setInterpolator(Interpolator.EASE_OUT);
            ParallelTransition pt = new ParallelTransition(ft, tt);
            pt.setDelay(Duration.millis(i * 90));
            pt.play();
        }

        // Wrap in a scroll pane in case of many monsters
        javafx.scene.control.ScrollPane sp = new javafx.scene.control.ScrollPane(row);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setStyle(
            "-fx-background-color: " + BG + ";" +
            "-fx-background: " + BG + ";" +
            "-fx-border-color: transparent;"
        );
        sp.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private VBox buildMonsterCard(Monster m) {
        String accentColor  = role == Role.SCARER ? SCARER : LAUGHER;
        String typeColor    = getTypeColor(m);
        String typeName     = getTypeName(m);
        String abilityText  = getAbilityText(m);
        VBox card = new VBox(10);
        card.setPrefWidth(280);
        card.setPrefHeight(360);
        card.setMinWidth(280);
        card.setMaxWidth(280);
        card.setMinHeight(360);
        card.setMaxHeight(360);
        card.setPadding(new Insets(14, 14, 14, 14));
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(buildCardStyle(false, accentColor));
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setEffect(new DropShadow(8, Color.web(accentColor, 0.2)));

        // Type badge
        Label typeBadge = new Label("  " + typeName + "  ");
        typeBadge.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + typeColor + ";" +
            "-fx-background-color: " + typeColor + "22;" +
            "-fx-border-color: " + typeColor + "88; -fx-border-width: 1px;" +
            "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 3 10 3 10;"
        );

        // Monster emoji icon
        Label emojiL = new Label(getMonsterEmoji(m));
        emojiL.setStyle("-fx-font-size: 64px;");
        emojiL.setEffect(new DropShadow(20, Color.web(accentColor, 0.5)));
        StackPane imgBox = new StackPane(emojiL);
        imgBox.setPrefHeight(120);
        imgBox.setAlignment(Pos.CENTER);

        // Monster name
        Label nameL = new Label(m.getName().toUpperCase());
        nameL.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 20px; -fx-text-fill: " + accentColor + ";" +
            "-fx-wrap-text: true; -fx-text-alignment: center;"
        );
        nameL.setWrapText(true);
        nameL.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        nameL.setEffect(new DropShadow(8, Color.web(accentColor, 0.5)));

        // Description
        Label descL = new Label(m.getDescription());
        descL.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";" +
            "-fx-wrap-text: true; -fx-text-alignment: center;"
        );
        descL.setWrapText(true);
        descL.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        descL.setMaxWidth(250);

        // Starting energy
        Label energyL = new Label("⚡  " + m.getEnergy());
        energyL.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 22px; -fx-text-fill: " + accentColor + ";"
        );
        energyL.setEffect(new DropShadow(6, Color.web(accentColor, 0.4)));

        // Divider
        Rectangle div = new Rectangle(240, 1);
        div.setFill(Color.web(accentColor, 0.2));

        // Ability text
        Label abilityL = new Label(abilityText);
        abilityL.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 8px; -fx-text-fill: " + TEXT + ";" +
            "-fx-wrap-text: true; -fx-text-alignment: center;"
        );
        abilityL.setWrapText(true);
        abilityL.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        abilityL.setMaxWidth(250);

        card.getChildren().addAll(typeBadge, imgBox, nameL, descL, energyL, div, abilityL);

        // Click handler
        card.setOnMouseClicked(e -> selectMonster(m, card, accentColor));
        card.setOnMouseEntered(e -> {
            if (selectedMonster != m) {
                card.setEffect(new DropShadow(18, Color.web(accentColor, 0.5)));
            }
        });
        card.setOnMouseExited(e -> {
            if (selectedMonster != m) {
                card.setEffect(new DropShadow(8, Color.web(accentColor, 0.2)));
                card.setStyle(buildCardStyle(false, accentColor));
            }
        });

        return card;
    }

    private void selectMonster(Monster m, VBox card, String accentColor) {
        AudioManager.get().playSFX("select.wav");
        selectedMonster = m;

        // Reset all cards
        card.getParent().getChildrenUnmodifiable().forEach(child -> {
            if (child instanceof VBox) {
                ((VBox) child).setStyle(buildCardStyle(false, accentColor));
                child.setEffect(new DropShadow(8, Color.web(accentColor, 0.2)));
            }
        });

        // Highlight selected
        card.setStyle(buildCardStyle(true, accentColor));
        card.setEffect(new DropShadow(30, Color.web(accentColor, 0.9)));

        // Update footer
        if (selectedLabel != null) {
            selectedLabel.setText(m.getName().toUpperCase());
            selectedLabel.setStyle(
                "-fx-font-family: 'Creepster'; -fx-font-size: 20px; -fx-text-fill: " + accentColor + ";"
            );
        }
        if (confirmBtn != null) {
            confirmBtn.setDisable(false);
            confirmBtn.setOpacity(1.0);
        }
        if (vsAiBtn != null) {
            vsAiBtn.setDisable(false);
            vsAiBtn.setOpacity(1.0);
        }
        if (vsHumanBtn != null) {
            vsHumanBtn.setDisable(false);
            vsHumanBtn.setOpacity(1.0);
        }
    }

    private String buildCardStyle(boolean selected, String accentColor) {
        if (selected) {
            return "-fx-background-color: " + accentColor + "18;" +
                   "-fx-border-color: " + accentColor + "; -fx-border-width: 2.5px;" +
                   "-fx-border-radius: 10px; -fx-background-radius: 10px;";
        } else {
            return "-fx-background-color: " + PANEL + ";" +
                   "-fx-border-color: " + DIM + "55; -fx-border-width: 1.5px;" +
                   "-fx-border-radius: 10px; -fx-background-radius: 10px;";
        }
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    private VBox buildFooter() {
        String accentColor = role == Role.SCARER ? SCARER : LAUGHER;

        Rectangle divider = new Rectangle();
        divider.setHeight(1);
        divider.widthProperty().bind(widthProperty());
        divider.setFill(Color.web(accentColor, 0.2));

        HBox footerBar = new HBox(16);
        footerBar.setPadding(new Insets(14, 28, 14, 28));
        footerBar.setAlignment(Pos.CENTER_LEFT);
        footerBar.setStyle("-fx-background-color: " + PANEL + ";");

        if (!isP2) {
            // P1 footer
            selectedLabel = new Label("Select a monster...");
            selectedLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-text-fill: " + DIM + ";"
            );
            HBox.setHgrow(selectedLabel, Priority.ALWAYS);

            vsAiBtn = actionLabel("▶  VS AI", CYAN);
            vsAiBtn.setDisable(true);
            vsAiBtn.setOpacity(0.4);
            vsAiBtn.setOnMouseClicked(e -> {
                if (selectedMonster == null) return;
                Monster opp = pickRandomOpponent();
                if (opp != null) {
                    GameApp.startGame(role, selectedMonster, opp, false);
                }
            });

            vsHumanBtn = actionLabel("1 vs 1", accentColor);
            vsHumanBtn.setDisable(true);
            vsHumanBtn.setOpacity(0.4);
            vsHumanBtn.setOnMouseClicked(e -> {
                if (selectedMonster == null) return;
                Role p2Role = role == Role.SCARER ? Role.LAUGHER : Role.SCARER;
                GameApp.navigateTo(MonsterSelectScreen.forPlayer2(p2Role, selectedMonster, role));
            });

            footerBar.getChildren().addAll(selectedLabel, vsAiBtn, vsHumanBtn);
        } else {
            // P2 footer
            Label backBtn = actionLabel("← Return", DIM);
            backBtn.setOnMouseClicked(e -> GameApp.showMainMenu());

            selectedLabel = new Label("Select a monster...");
            selectedLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 14px; -fx-text-fill: " + DIM + ";"
            );
            HBox.setHgrow(selectedLabel, Priority.ALWAYS);

            confirmBtn = actionLabel("⚡  LET'S GO!", accentColor);
            confirmBtn.setDisable(true);
            confirmBtn.setOpacity(0.4);
            confirmBtn.setOnMouseClicked(e -> {
                if (selectedMonster == null) return;
                GameApp.startGame(p1Role, p1Monster, selectedMonster, true);
            });

            footerBar.getChildren().addAll(backBtn, selectedLabel, confirmBtn);
        }

        HBox botBar = new HBox();
        botBar.setPrefHeight(3);
        botBar.setStyle("-fx-background-color: " + accentColor + ";");
        botBar.setEffect(new DropShadow(8, Color.web(accentColor, 0.85)));

        return new VBox(divider, footerBar, botBar);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Monster pickRandomOpponent() {
        try {
            List<Monster> all = DataLoader.readMonsters();
            Role oppRole = role == Role.SCARER ? Role.LAUGHER : Role.SCARER;
            List<Monster> candidates = new ArrayList<>();
            for (Monster m : all) {
                if (m.getRole() == oppRole) candidates.add(m);
            }
            if (candidates.isEmpty()) return null;
            Collections.shuffle(candidates);
            return candidates.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    private String getMonsterEmoji(Monster m) {
        if (m instanceof Dynamo)      return "⚡";
        if (m instanceof Dasher)      return "💨";
        if (m instanceof Schemer)     return "🎭";
        if (m instanceof MultiTasker) return "⚙";
        return "👾";
    }

    private String getTypeColor(Monster m) {
        if (m instanceof Dasher)      return DASHER_COLOR;
        if (m instanceof Dynamo)      return DYNAMO_COLOR;
        if (m instanceof MultiTasker) return MULTITASKER_COLOR;
        if (m instanceof Schemer)     return SCHEMER_COLOR;
        return CYAN;
    }

    private String getTypeName(Monster m) {
        if (m instanceof Dasher)      return "DASHER";
        if (m instanceof Dynamo)      return "DYNAMO";
        if (m instanceof MultiTasker) return "MULTITASKER";
        if (m instanceof Schemer)     return "SCHEMER";
        return "MONSTER";
    }

    private String getAbilityText(Monster m) {
        if (m instanceof Dasher)      return "Moves 2× · POWERUP: 3× speed for 3 turns";
        if (m instanceof Dynamo)      return "Energy gains doubled · POWERUP: Freeze opponent 1 turn";
        if (m instanceof MultiTasker) return "Moves ½ + bonus energy · POWERUP: Normal speed 2 turns";
        if (m instanceof Schemer)     return "Steals energy passively · POWERUP: Chain-steal from all";
        return "";
    }

    private Label actionLabel(String text, String color) {
        Label b = new Label(text);
        b.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-color: " + color + "18;" +
            "-fx-border-color: " + color + "; -fx-border-width: 1.8px;" +
            "-fx-border-radius: 4px; -fx-background-radius: 4px;" +
            "-fx-padding: 10 20 10 20; -fx-cursor: hand;" +
            "-fx-alignment: center;"
        );
        b.setEffect(new DropShadow(8, Color.web(color, 0.3)));
        b.setOnMouseEntered(e -> {
            if (!b.isDisabled())
                b.setEffect(new DropShadow(22, Color.web(color, 0.8)));
        });
        b.setOnMouseExited(e -> b.setEffect(new DropShadow(8, Color.web(color, 0.3))));
        return b;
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

}
