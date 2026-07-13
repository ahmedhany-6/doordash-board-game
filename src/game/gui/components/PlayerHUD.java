package game.gui.components;

import game.engine.Constants;
import game.engine.Role;
import game.engine.monsters.*;
import java.util.List;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class PlayerHUD extends VBox {

    private static final String CYAN    = "#00D4FF";
    private static final String SCARER  = "#8B35FF";
    private static final String LAUGHER = "#FFD700";
    private static final String TEXT    = "#B8D8E8";
    private static final String DIM     = "#3A5070";
    private static final String GOLD    = "#FFD700";
    private static final String RED     = "#FF4455";

    private final boolean     isHuman;
    private       String      roleColor;
    private       Label       roleBadge;
    private final Label       nameLabel;
    private final Label       typeLabel;
    private final Label       energyNumLabel;
    private final Label       posNumLabel;
    private final ProgressBar energyBar;
    private final ProgressBar posBar;
    private final HBox        statusRow;
    private final Label       turnBadge;
    private int               lastEnergy;
    private Timeline          winProximityPulse;

    public PlayerHUD(Monster monster, boolean isHuman) {
        this.isHuman    = isHuman;
        this.lastEnergy = monster.getEnergy();
        this.roleColor  = monster.getOriginalRole() == Role.SCARER ? SCARER : LAUGHER;

        setSpacing(5);
        setPadding(new Insets(0));

        // ── Header row ─────────────────────────────────────────────────────────
        HBox header = new HBox(7);
        header.setAlignment(Pos.CENTER_LEFT);

        roleBadge = buildRoleChip(monster);
        roleBadge.setEffect(new DropShadow(5, Color.web(roleChipColor(monster), 0.55)));

        turnBadge = chip(isHuman ? "YOU" : "AI", roleColor);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        typeLabel = new Label(monsterType(monster));
        typeLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";"
        );

        header.getChildren().addAll(roleBadge, turnBadge, sp, typeLabel);

        // ── Monster name ───────────────────────────────────────────────────────
        nameLabel = new Label(monster.getName());
        nameLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 17px;" +
            "-fx-text-fill: " + roleColor + ";"
        );
        nameLabel.setEffect(new DropShadow(8, Color.web(roleColor, 0.45)));

        // ── Energy ─────────────────────────────────────────────────────────────
        HBox eRow = new HBox(6);
        eRow.setAlignment(Pos.BASELINE_LEFT);

        Label eIcon = new Label("⚡");
        eIcon.setStyle("-fx-font-size: 13px;");

        String ec = energyColor(monster.getEnergy());
        energyNumLabel = new Label(String.valueOf(monster.getEnergy()));
        energyNumLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 30px; -fx-text-fill: " + ec + ";"
        );
        energyNumLabel.setEffect(new DropShadow(12, Color.web(ec, 0.65)));

        Label eSlash = new Label(" / " + Constants.WINNING_ENERGY + "  ENERGY");
        eSlash.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";"
        );

        eRow.getChildren().addAll(eIcon, energyNumLabel, eSlash);

        energyBar = new ProgressBar(energyRatio(monster));
        energyBar.setMaxWidth(Double.MAX_VALUE);
        energyBar.setPrefHeight(10);
        energyBar.setStyle(buildBarStyle(monster.getEnergy()));

        // ── Position ───────────────────────────────────────────────────────────
        HBox pRow = new HBox(6);
        pRow.setAlignment(Pos.BASELINE_LEFT);

        Label pIcon = new Label("📍");
        pIcon.setStyle("-fx-font-size: 10px;");

        Label pLbl = new Label("POS");
        pLbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";"
        );

        posNumLabel = new Label(String.valueOf(monster.getPosition()));
        posNumLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 20px; -fx-text-fill: " + TEXT + ";"
        );

        Label pMax = new Label(" / 99");
        pMax.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-text-fill: " + DIM + ";"
        );

        pRow.getChildren().addAll(pIcon, pLbl, posNumLabel, pMax);

        posBar = new ProgressBar(Math.min(1.0, monster.getPosition() / 99.0));
        posBar.setMaxWidth(Double.MAX_VALUE);
        posBar.setPrefHeight(5);
        posBar.setStyle("-fx-accent: " + DIM + "88; -fx-control-inner-background: #050A18;");

        // ── Status chips ───────────────────────────────────────────────────────
        statusRow = new HBox(5);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        buildStatusChips(statusRow, monster);

        getChildren().addAll(header, nameLabel, eRow, energyBar, pRow, posBar, statusRow);
    }

    public void refresh(Monster monster) {
        boolean energyDropped = monster.getEnergy() < lastEnergy;
        lastEnergy = monster.getEnergy();
        roleColor  = monster.getOriginalRole() == Role.SCARER ? SCARER : LAUGHER;

        nameLabel.setStyle("-fx-font-family: 'Creepster'; -fx-font-size: 17px; -fx-text-fill: " + roleColor + ";");
        nameLabel.setEffect(new DropShadow(8, Color.web(roleColor, 0.45)));
        turnBadge.setStyle(chipStyle(roleColor));

        String rc = roleChipColor(monster);
        roleBadge.setText(roleChipText(monster));
        roleBadge.setStyle(chipStyle(rc));
        roleBadge.setEffect(new DropShadow(5, Color.web(rc, 0.55)));

        nameLabel.setText(monster.getName());

        String ec = energyColor(monster.getEnergy());
        energyNumLabel.setText(String.valueOf(monster.getEnergy()));
        energyNumLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 30px; -fx-text-fill: " + ec + ";"
        );
        energyNumLabel.setEffect(new DropShadow(12, Color.web(ec, 0.65)));

        // Smooth energy bar transition
        animateBar(energyBar, energyRatio(monster));
        energyBar.setStyle(buildBarStyle(monster.getEnergy()));

        posNumLabel.setText(String.valueOf(monster.getPosition()));
        // Smooth position bar transition
        animateBar(posBar, Math.min(1.0, monster.getPosition() / 99.0));

        typeLabel.setText(monsterType(monster));
        buildStatusChipsAnimated(statusRow, monster);

        // Red damage flash when energy drops
        if (energyDropped) flashDamage(energyNumLabel);
        else if (isHuman) flash(energyNumLabel);

        updateWinProximityPulse(monster);
    }

    private void updateWinProximityPulse(Monster m) {
        boolean near = m.getPosition() >= 90 && m.getEnergy() >= 800;
        if (near && winProximityPulse == null) {
            String col = m.getOriginalRole() == Role.SCARER ? SCARER : LAUGHER;
            winProximityPulse = new Timeline(
                new KeyFrame(Duration.ZERO,          new KeyValue(nameLabel.effectProperty(), new DropShadow(8,  Color.web(col, 0.45)))),
                new KeyFrame(Duration.millis(600),   new KeyValue(nameLabel.effectProperty(), new DropShadow(30, Color.web(col, 1.00)))),
                new KeyFrame(Duration.millis(1200),  new KeyValue(nameLabel.effectProperty(), new DropShadow(8,  Color.web(col, 0.45))))
            );
            winProximityPulse.setCycleCount(Animation.INDEFINITE);
            winProximityPulse.play();
        } else if (!near && winProximityPulse != null) {
            winProximityPulse.stop();
            winProximityPulse = null;
            String col = m.getOriginalRole() == Role.SCARER ? SCARER : LAUGHER;
            nameLabel.setEffect(new DropShadow(8, Color.web(col, 0.45)));
        }
    }

    private void animateBar(ProgressBar bar, double target) {
        double from = bar.getProgress();
        if (Math.abs(target - from) < 0.001) { bar.setProgress(target); return; }
        Timeline tl = new Timeline(
            new KeyFrame(Duration.ZERO,         new KeyValue(bar.progressProperty(), from)),
            new KeyFrame(Duration.millis(420),  new KeyValue(bar.progressProperty(), target,
                                                             Interpolator.EASE_BOTH))
        );
        tl.play();
    }

    private void flashDamage(Label l) {
        DropShadow red = new DropShadow(30, Color.web(RED));
        l.setEffect(red);
        new Timeline(new KeyFrame(Duration.millis(400), e -> {
            String ec = energyColor(lastEnergy);
            l.setEffect(new DropShadow(12, Color.web(ec, 0.65)));
        })).play();
    }

    private void buildStatusChipsAnimated(HBox row, Monster m) {
        row.getChildren().clear();
        List<Label> chips = new java.util.ArrayList<>();
        if (m.isFrozen())   chips.add(chip("❄ FROZEN",  "#44AAFF"));
        if (m.isShielded()) chips.add(chip("🛡 SHIELD",  GOLD));
        if (m.isConfused()) chips.add(chip("⚡ CONFUSED " + m.getConfusionTurns() + "T", "#FF8800"));
        if (m instanceof Dasher) {
            int mt = ((Dasher) m).getMomentumTurns();
            if (mt > 0) chips.add(chip("🚀 MOMENTUM " + mt + "T", CYAN));
        }
        if (m instanceof MultiTasker) {
            int ft = ((MultiTasker) m).getNormalSpeedTurns();
            if (ft > 0) chips.add(chip("🎯 FOCUS " + ft + "T", LAUGHER));
        }
        for (int i = 0; i < chips.size(); i++) {
            Label c = chips.get(i);
            c.setOpacity(0);
            row.getChildren().add(c);
            FadeTransition ft = new FadeTransition(Duration.millis(220), c);
            ft.setDelay(Duration.millis(i * 60));
            ft.setFromValue(0); ft.setToValue(1.0);
            ft.play();
        }
    }

    public void setActiveTurn(boolean active) {
        turnBadge.setEffect(active
            ? new DropShadow(12, Color.web(roleColor, 0.9))
            : null
        );
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private void buildStatusChips(HBox row, Monster m) {
        buildStatusChipsAnimated(row, m);
    }

    private Label chip(String text, String color) {
        Label l = new Label(text);
        l.setStyle(chipStyle(color));
        return l;
    }

    private String chipStyle(String color) {
        return "-fx-font-family: 'Courier New'; -fx-font-size: 9px; -fx-font-weight: bold;" +
               "-fx-text-fill: " + color + ";" +
               "-fx-background-color: " + color + "22;" +
               "-fx-border-color: " + color + "66; -fx-border-width: 1px;" +
               "-fx-border-radius: 3px; -fx-background-radius: 3px;" +
               "-fx-padding: 2 6 2 6;";
    }

    private Label buildRoleChip(Monster m) {
        Label l = new Label(roleChipText(m));
        l.setStyle(chipStyle(roleChipColor(m)));
        return l;
    }

    private String roleChipText(Monster m) {
        String cur  = m.getRole() == Role.SCARER ? "SCARER" : "LAUGHER";
        String orig = m.getOriginalRole() == Role.SCARER ? "SCARER" : "LAUGHER";
        return m.isConfused() ? cur + " (was " + orig + ")" : cur;
    }

    private String roleChipColor(Monster m) {
        if (m.isConfused()) return "#FF8800";
        return m.getRole() == Role.SCARER ? SCARER : LAUGHER;
    }

    private double energyRatio(Monster m) {
        return Math.min(1.0, (double) m.getEnergy() / Constants.WINNING_ENERGY);
    }

    private String energyColor(int energy) {
        if (energy >= 700) return LAUGHER;
        if (energy >= 300) return GOLD;
        return RED;
    }

    private String buildBarStyle(int energy) {
        return "-fx-accent: " + energyColor(energy) + ";" +
               "-fx-control-inner-background: #050A18;" +
               "-fx-background-radius: 4px; -fx-background-insets: 0;";
    }

    private String monsterType(Monster m) {
        if (m instanceof Dasher)      return "DASHER";
        if (m instanceof Dynamo)      return "DYNAMO";
        if (m instanceof MultiTasker) return "MULTITASKER";
        if (m instanceof Schemer)     return "SCHEMER";
        return m.getClass().getSimpleName().toUpperCase();
    }

    private void flash(Label l) {
        DropShadow bright = new DropShadow(30, Color.WHITE);
        l.setEffect(bright);
        new Timeline(new KeyFrame(Duration.millis(320), e -> {
            String ec = energyColor(lastEnergy);
            l.setEffect(new DropShadow(12, Color.web(ec, 0.65)));
        })).play();
    }
}
