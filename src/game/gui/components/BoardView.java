package game.gui.components;

import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.Monster;
import game.gui.GameController;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoardView extends GridPane {

    private int cellSize = 64;
    private static final int GAP = 2;

    // ── Cell backgrounds ──────────────────────────────────────────────────────
    private static final String NORMAL_BG   = "#0E1620";
    private static final String SCARER_BG   = "#1A062E";
    private static final String LAUGHER_BG  = "#1A1600";
    private static final String CARD_BG     = "#080820";
    private static final String CONVEYOR_BG = "#061C20";
    private static final String SOCK_BG     = "#200406";
    private static final String MONSTER_BG  = "#181206";
    private static final String START_BG    = "#04160A";
    private static final String END_BG      = "#04101C";

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String CYAN     = "#00D4FF";
    private static final String SCARER   = "#8B35FF";
    private static final String LAUGHER  = "#FFD700";
    private final String PLAYER_C;
    private final String OPP_C;
    private static final String GOLD     = "#FFD700";
    private static final String RED      = "#FF4455";
    private static final String GREEN    = "#00FF80";

    private final GameController controller;
    private final StackPane[][]  cells = new StackPane[10][10];
    private Timeline             winPulse;

    // Reference to win-star icon for non-layout-shifting glow animation
    private Node winStarNode;

    private Image playerImage;
    private Image opponentImage;

    // ── Animation state ───────────────────────────────────────────────────────
    private final Pane         overlayPane     = new Pane();
    private final List<Timeline> cellAnimations = new ArrayList<>();
    private boolean tokenHopInProgress = false;
    private boolean hoppingIsPlayer    = true;

    public BoardView(GameController controller) {
        this.controller = controller;

        boolean playerIsScarer = controller.getPlayerRole() == Role.SCARER;
        this.PLAYER_C   = playerIsScarer ? SCARER : LAUGHER;
        this.OPP_C      = playerIsScarer ? LAUGHER : SCARER;
        playerImage     = loadImg(playerIsScarer ? "sulley.png" : "mike.png");
        opponentImage   = loadImg(playerIsScarer ? "mike.png"   : "sulley.png");

        setHgap(GAP);
        setVgap(GAP);
        setPadding(new Insets(6));
        setStyle(
            "-fx-background-color: #040810;" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 2px; -fx-border-radius: 4px; -fx-background-radius: 4px;"
        );
        setEffect(new DropShadow(28, Color.web(CYAN, 0.4)));

        overlayPane.setMouseTransparent(true);
        overlayPane.setPickOnBounds(false);

        for (int r = 0; r < 10; r++)
            for (int c = 0; c < 10; c++) {
                StackPane p = new StackPane();
                p.setPrefSize(cellSize, cellSize);
                cells[r][c] = p;
                add(p, c, r);
            }

        refresh();
        startWinCellPulse();
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public Pane getOverlayPane() { return overlayPane; }

    public void adaptToContainer(double containerW, double containerH) {
        double size = Math.min(containerW - 4, containerH - 4);
        if (size < 200) return;
        int newCell = (int) Math.floor((size - 9.0 * GAP - 12.0) / 10.0);
        newCell = Math.max(40, Math.min(84, newCell));
        if (newCell == cellSize) return;
        cellSize = newCell;
        for (int r = 0; r < 10; r++)
            for (int c = 0; c < 10; c++)
                cells[r][c].setPrefSize(cellSize, cellSize);
        refresh();
        startWinCellPulse();
    }

    public void refresh() {
        // Stop all cell-level looping animations before clearing
        for (Timeline tl : cellAnimations) tl.stop();
        cellAnimations.clear();

        Monster player   = controller.getPlayer();
        Monster opponent = controller.getOpponent();
        for (int idx = 0; idx < 100; idx++) {
            Cell cell = boardCell(idx);
            int[] dp  = toDisplay(idx);
            renderCell(cells[dp[0]][dp[1]], cell, idx,
                       player.getPosition()   == idx,
                       opponent.getPosition() == idx);
        }
        startWinCellPulse();
    }

    // ── Token hop animation ───────────────────────────────────────────────────

    /**
     * Animates a monster token moving cell-by-cell from fromPos to toPos.
     * Refreshes the board without the hopping token while in-flight, then
     * calls onDone once the token arrives (caller should then call refreshAll).
     */
    public void animateTokenHop(int fromPos, int toPos, boolean isPlayer, Runnable onDone) {
        hoppingIsPlayer    = isPlayer;
        tokenHopInProgress = true;
        refresh(); // redraw board without the hopping token

        if (fromPos == toPos) {
            tokenHopInProgress = false;
            if (onDone != null) onDone.run();
            return;
        }

        int ts = (int)(cellSize * 0.50);
        StackPane token = makeToken(
            isPlayer ? playerImage : opponentImage,
            isPlayer ? PLAYER_C : OPP_C, ts);
        token.setMouseTransparent(true);

        double half     = ts / 2.0 + 2; // account for halo radius
        double[] startXY = cellCenter(fromPos);
        token.setTranslateX(startXY[0] - half);
        token.setTranslateY(startXY[1] - half);
        overlayPane.getChildren().add(token);

        int     steps     = Math.abs(toPos - fromPos);
        boolean largeJump = steps > 15; // card effects — skip cell-by-cell

        if (largeJump) {
            // Fade out → teleport → fade in
            double[] endXY = cellCenter(toPos);
            FadeTransition fadeOut = new FadeTransition(Duration.millis(260), token);
            fadeOut.setToValue(0);

            Timeline teleport = new Timeline(new KeyFrame(Duration.millis(1), e -> {
                token.setTranslateX(endXY[0] - half);
                token.setTranslateY(endXY[1] - half);
            }));

            FadeTransition fadeIn = new FadeTransition(Duration.millis(350), token);
            fadeIn.setFromValue(0); fadeIn.setToValue(1.0);

            SequentialTransition seq = new SequentialTransition(
                fadeOut, teleport, fadeIn, new PauseTransition(Duration.millis(180)));
            seq.setOnFinished(e -> finishHop(token, toPos, isPlayer, onDone));
            seq.play();

        } else {
            int    dir        = toPos > fromPos ? 1 : -1;
            double msPerStep  = Math.max(70, Math.min(130, 900.0 / steps));

            SequentialTransition seq = new SequentialTransition();
            for (int i = 1; i <= steps; i++) {
                double[] xy = cellCenter(fromPos + dir * i);
                TranslateTransition tt = new TranslateTransition(Duration.millis(msPerStep), token);
                tt.setToX(xy[0] - half);
                tt.setToY(xy[1] - half);
                seq.getChildren().add(tt);
            }
            seq.setOnFinished(e -> finishHop(token, toPos, isPlayer, onDone));
            seq.play();
        }
    }

    private void finishHop(StackPane token, int toPos, boolean isPlayer, Runnable onDone) {
        overlayPane.getChildren().remove(token);
        tokenHopInProgress = false;
        animateLanding(toPos, isPlayer);
        if (onDone != null) onDone.run();
    }

    // ── Landing ripple + bounce ───────────────────────────────────────────────

    public void animateLanding(int position, boolean isPlayer) {
        int[] dp       = toDisplay(position);
        StackPane pane = cells[dp[0]][dp[1]];
        String color   = isPlayer ? PLAYER_C : OPP_C;

        // Cell scale bounce
        pane.setEffect(new DropShadow(28, Color.web(color, 1.0)));
        ScaleTransition st = new ScaleTransition(Duration.millis(180), pane);
        st.setFromX(1.0); st.setToX(1.14);
        st.setFromY(1.0); st.setToY(1.14);
        st.setAutoReverse(true); st.setCycleCount(2);
        st.setOnFinished(e -> {
            pane.setEffect(null);
            if (position == 99) startWinCellPulse();
        });
        st.play();

        // Expanding ring ripple on overlay
        double[] xy  = cellCenter(position);
        Circle   ring = new Circle(xy[0], xy[1], cellSize * 0.10);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web(color, 0.85));
        ring.setStrokeWidth(Math.max(1.5, cellSize * 0.030));
        overlayPane.getChildren().add(ring);

        Timeline ripple = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(ring.radiusProperty(),  cellSize * 0.10),
                new KeyValue(ring.opacityProperty(), 0.85)),
            new KeyFrame(Duration.millis(480),
                new KeyValue(ring.radiusProperty(),  cellSize * 0.62),
                new KeyValue(ring.opacityProperty(), 0.0))
        );
        ripple.setOnFinished(e -> overlayPane.getChildren().remove(ring));
        ripple.play();
    }

    // ── Floating energy label ─────────────────────────────────────────────────

    public void spawnFloatingLabel(int pos, String text, String color) {
        double[] xy  = cellCenter(pos);
        Label    lbl = new Label(text);
        lbl.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: " + Math.max(9, cellSize / 7) + "px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + color + ";"
        );
        lbl.setEffect(new DropShadow(6, Color.web(color, 0.8)));
        lbl.setTranslateX(xy[0]);
        lbl.setTranslateY(xy[1]);
        lbl.setMouseTransparent(true);
        overlayPane.getChildren().add(lbl);

        TranslateTransition tt = new TranslateTransition(Duration.millis(1100), lbl);
        tt.setByY(-cellSize * 1.2);
        FadeTransition ft = new FadeTransition(Duration.millis(1100), lbl);
        ft.setFromValue(1.0); ft.setToValue(0.0);
        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> overlayPane.getChildren().remove(lbl));
        pt.play();
    }

    // ── Powerup burst ─────────────────────────────────────────────────────────

    public void spawnPowerupBurst(int pos, String color) {
        double[] xy  = cellCenter(pos);
        Random   rand = new Random();
        for (int i = 0; i < 12; i++) {
            double size  = 3 + rand.nextDouble() * 4;
            Circle spark = new Circle(size);
            spark.setFill(Color.web(color, 0.85));
            spark.setEffect(new DropShadow(8, Color.web(color, 0.8)));
            double angle = Math.PI * 2 * i / 12.0 + rand.nextDouble() * 0.4;
            double dist  = 30 + rand.nextDouble() * 50;
            spark.setCenterX(xy[0]);
            spark.setCenterY(xy[1]);
            overlayPane.getChildren().add(spark);
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(spark.centerXProperty(), xy[0]),
                    new KeyValue(spark.centerYProperty(), xy[1]),
                    new KeyValue(spark.opacityProperty(), 1.0)),
                new KeyFrame(Duration.millis(550),
                    new KeyValue(spark.centerXProperty(), xy[0] + Math.cos(angle) * dist, Interpolator.EASE_OUT),
                    new KeyValue(spark.centerYProperty(), xy[1] + Math.sin(angle) * dist, Interpolator.EASE_OUT),
                    new KeyValue(spark.opacityProperty(), 0.0))
            );
            tl.setOnFinished(e -> overlayPane.getChildren().remove(spark));
            tl.play();
        }
    }

    // ── Monster encounter rings ───────────────────────────────────────────────

    public void spawnMonsterEncounter(int pos) {
        double[] xy = cellCenter(pos);
        for (int i = 0; i < 3; i++) {
            Circle ring = new Circle(xy[0], xy[1], cellSize * 0.3);
            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(Color.web("#FF8800", 0.90));
            ring.setStrokeWidth(2.0);
            overlayPane.getChildren().add(ring);
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(ring.radiusProperty(),  cellSize * 0.3),
                    new KeyValue(ring.opacityProperty(), 0.90)),
                new KeyFrame(Duration.millis(600),
                    new KeyValue(ring.radiusProperty(),  cellSize * 1.0),
                    new KeyValue(ring.opacityProperty(), 0.0))
            );
            tl.setDelay(Duration.millis(i * 160));
            tl.setOnFinished(e -> overlayPane.getChildren().remove(ring));
            tl.play();
        }
    }

    // ── Token idle bob ────────────────────────────────────────────────────────

    private void idleBob(javafx.scene.Node node) {
        double bobDist = cellSize * 0.09;
        Timeline bob = new Timeline(
            new KeyFrame(Duration.ZERO,           new KeyValue(node.translateYProperty(),  0,        Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(850),    new KeyValue(node.translateYProperty(), -bobDist,  Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(1700),   new KeyValue(node.translateYProperty(),  0,        Interpolator.EASE_BOTH))
        );
        bob.setCycleCount(Timeline.INDEFINITE);
        bob.play();
        cellAnimations.add(bob);
    }

    // ── Animated contamination sock (danger pulse) ────────────────────────────

    private Node buildSockAnimated(double cx, double cy) {
        Node g = buildSock(cx, cy);
        DropShadow lo = new DropShadow(6,  Color.web(RED, 0.55));
        DropShadow hi = new DropShadow(22, Color.web(RED, 1.00));
        Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO,           e -> g.setEffect(lo)),
            new KeyFrame(Duration.millis(500),    e -> g.setEffect(hi)),
            new KeyFrame(Duration.millis(1000),   e -> g.setEffect(lo))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
        cellAnimations.add(pulse);
        return g;
    }

    // ── Win-cell pulse ────────────────────────────────────────────────────────

    private void startWinCellPulse() {
        if (winPulse != null) winPulse.stop();
        if (winStarNode == null) return;

        winPulse = new Timeline(
            new KeyFrame(Duration.ZERO,         e -> winStarNode.setEffect(new Glow(0.25))),
            new KeyFrame(Duration.seconds(1.0), e -> winStarNode.setEffect(new Glow(1.0))),
            new KeyFrame(Duration.seconds(2.0), e -> winStarNode.setEffect(new Glow(0.25)))
        );
        winPulse.setCycleCount(Timeline.INDEFINITE);
        winPulse.play();
    }

    // ── Cell rendering ────────────────────────────────────────────────────────

    private void renderCell(StackPane pane, Cell cell, int idx,
                             boolean hasPlayer, boolean hasOpponent) {
        pane.getChildren().clear();

        String bg     = cellBg(cell, idx);
        String border = cellBorder(cell, hasPlayer, hasOpponent);
        double bw     = (hasPlayer || hasOpponent) ? 2.4 : 0.8;

        pane.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-border-color: " + border + ";" +
            "-fx-border-width: " + bw + "px;" +
            "-fx-border-radius: 2px; -fx-background-radius: 2px;"
        );
        pane.setEffect(null);

        // Position number – top-left corner
        Label num = new Label(String.valueOf(idx));
        num.setStyle("-fx-font-size: 7px; -fx-text-fill: #1A3050; -fx-font-family: 'Courier New';");
        StackPane.setAlignment(num, Pos.TOP_LEFT);
        StackPane.setMargin(num, new Insets(1, 0, 0, 2));
        pane.getChildren().add(num);

        // Cell icon
        Node icon = buildCellIcon(cell, idx);
        if (icon != null) pane.getChildren().add(icon);

        // Value label (energy / transport steps)
        Label vl = buildValueLabel(cell);
        if (vl != null) {
            StackPane.setAlignment(vl, Pos.BOTTOM_CENTER);
            StackPane.setMargin(vl, new Insets(0, 0, 2, 0));
            pane.getChildren().add(vl);
        }

        // Player / opponent tokens — suppressed for the token currently hopping
        boolean showPlayer   = hasPlayer   && !(tokenHopInProgress && hoppingIsPlayer);
        boolean showOpponent = hasOpponent && !(tokenHopInProgress && !hoppingIsPlayer);
        if (showPlayer || showOpponent) {
            HBox tokens = new HBox(2);
            tokens.setAlignment(Pos.CENTER);
            int ts = (showPlayer && showOpponent) ? (int)(cellSize * 0.40) : (int)(cellSize * 0.52);
            if (showPlayer)   tokens.getChildren().add(makeToken(playerImage,   PLAYER_C, ts));
            if (showOpponent) tokens.getChildren().add(makeToken(opponentImage, OPP_C,    ts));
            StackPane.setAlignment(tokens, Pos.CENTER);
            pane.getChildren().add(tokens);
            // Idle bob — tokens gently float up and down
            idleBob(tokens);
        }

        Tooltip.install(pane, new Tooltip(cellTooltip(cell, idx)));

        // ── Hover highlight ───────────────────────────────────────────────────
        if (!hasPlayer && !hasOpponent) {
            String hoverColor = cellHoverColor(cell, idx);
            pane.setOnMouseEntered(e -> pane.setEffect(new DropShadow(14, Color.web(hoverColor, 0.70))));
            pane.setOnMouseExited(e  -> pane.setEffect(null));
        }
    }

    // ── Cell icon builder ─────────────────────────────────────────────────────

    private String cellHoverColor(Cell cell, int idx) {
        if (idx == 0)  return GREEN;
        if (idx == 99) return GOLD;
        if (cell instanceof DoorCell)
            return ((DoorCell) cell).getRole() == Role.SCARER ? SCARER : LAUGHER;
        if (cell instanceof CardCell)           return "#7788FF";
        if (cell instanceof ContaminationSock)  return RED;
        if (cell instanceof ConveyorBelt)       return "#00C09A";
        if (cell instanceof MonsterCell)        return GOLD;
        return CYAN;
    }

    private Node buildCellIcon(Cell cell, int idx) {
        double cx = cellSize / 2.0, cy = cellSize / 2.0;
        if (idx == 0)  return buildFlag(cx, cy);
        if (idx == 99) return buildWinStar(cx, cy);

        if (cell instanceof DoorCell)          return buildDoorAnimated((DoorCell) cell, cx, cy);
        if (cell instanceof CardCell)          return buildCardAnimated(cx, cy);
        if (cell instanceof ConveyorBelt)      return buildConveyor(((ConveyorBelt) cell).getEffect() > 0, cx, cy);
        if (cell instanceof ContaminationSock) return buildSockAnimated(cx, cy);
        if (cell instanceof MonsterCell)       return buildClaw(cx, cy, ((MonsterCell) cell).getCellMonster().getName());
        return null;
    }

    // ── START — Checkered racing flag ─────────────────────────────────────────

    private Node buildFlag(double cx, double cy) {
        double poleH = cellSize * 0.55;
        double px    = cx - cellSize * 0.08;
        double top   = cy - poleH / 2.0;
        double sw    = Math.max(1.5, cellSize * 0.028);

        Line pole = new Line(px, top, px, top + poleH);
        pole.setStroke(Color.web(GREEN));
        pole.setStrokeWidth(sw);
        pole.setStrokeLineCap(StrokeLineCap.ROUND);

        double sq   = cellSize * 0.145;
        Rectangle s00 = sq(px,      top,      sq, true);
        Rectangle s10 = sq(px + sq, top,      sq, false);
        Rectangle s01 = sq(px,      top + sq, sq, false);
        Rectangle s11 = sq(px + sq, top + sq, sq, true);

        Rectangle border = new Rectangle(px, top, sq * 2, sq * 2);
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web(GREEN, 0.55));
        border.setStrokeWidth(Math.max(0.5, cellSize * 0.012));

        Group g = new Group(pole, s00, s10, s01, s11, border);
        g.setEffect(new DropShadow(8, Color.web(GREEN, 0.75)));
        return g;
    }

    private Rectangle sq(double x, double y, double size, boolean white) {
        Rectangle r = new Rectangle(x, y, size, size);
        r.setFill(white ? Color.web("#E8E8E8") : Color.web("#060C14"));
        return r;
    }

    // ── WIN CELL — 8-pointed star burst ──────────────────────────────────────

    private Node buildWinStar(double cx, double cy) {
        Polygon star = makeStar(cx, cy, cellSize * 0.30, cellSize * 0.11, 8);
        star.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFF066")),
            new Stop(0.5, Color.web(GOLD)),
            new Stop(1, Color.web("#CC8800"))));
        star.setStroke(Color.web(GOLD, 0.9));
        star.setStrokeWidth(Math.max(0.8, cellSize * 0.016));

        Circle orb = new Circle(cx, cy, cellSize * 0.075);
        orb.setFill(new RadialGradient(0, 0, 0.4, 0.3, 0.6, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.WHITE),
            new Stop(1, Color.web(GOLD))));

        Group rays = new Group();
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI * i / 4.0 + Math.PI / 8.0;
            double r1 = cellSize * 0.12, r2 = cellSize * 0.26;
            Line ray = new Line(cx + r1 * Math.cos(angle), cy + r1 * Math.sin(angle),
                                cx + r2 * Math.cos(angle), cy + r2 * Math.sin(angle));
            ray.setStroke(Color.web(GOLD, 0.45));
            ray.setStrokeWidth(Math.max(0.6, cellSize * 0.013));
            rays.getChildren().add(ray);
        }

        Group g = new Group(rays, star, orb);
        winStarNode = g;
        return g;
    }

    // ── DOOR CELL — Arch door with panels, hinges, knob ──────────────────────

    private Node buildDoor(DoorCell door, double cx, double cy) {
        String color = door.getRole() == Role.SCARER ? SCARER : LAUGHER;
        double alpha = door.isActivated() ? 0.28 : 1.0;

        double w    = cellSize * 0.44;
        double h    = cellSize * 0.62;
        double left = cx - w / 2.0;
        double top  = cy - h / 2.0;
        double bot  = top + h;
        double r    = w / 2.0;
        double sw   = Math.max(1.4, cellSize * 0.028);

        // Floor threshold
        Line threshold = new Line(left - cellSize * 0.04, bot,
                                  left + w + cellSize * 0.04, bot);
        threshold.setStroke(Color.web(color, 0.45 * alpha));
        threshold.setStrokeWidth(Math.max(1.0, cellSize * 0.022));
        threshold.setStrokeLineCap(StrokeLineCap.ROUND);

        // Main arch
        Path arch = new Path(
            new MoveTo(left, bot),
            new LineTo(left, top + r),
            new ArcTo(r, r, 0, left + w, top + r, false, false),
            new LineTo(left + w, bot),
            new ClosePath()
        );
        arch.setFill(Color.web(color, 0.16 * alpha));
        arch.setStroke(Color.web(color, alpha));
        arch.setStrokeWidth(sw);

        // Circular window in the arch dome
        Circle upperPanel = new Circle(cx, top + r, r * 0.52);
        upperPanel.setFill(Color.web(color, 0.14 * alpha));
        upperPanel.setStroke(Color.web(color, 0.45 * alpha));
        upperPanel.setStrokeWidth(Math.max(0.7, cellSize * 0.014));

        // Lower rectangular panel
        double lpTop = top + r * 1.22;
        double lpBot = bot - cellSize * 0.04;
        double lpW   = w * 0.70;
        Rectangle lowerPanel = new Rectangle(cx - lpW / 2.0, lpTop, lpW, lpBot - lpTop);
        lowerPanel.setArcWidth(cellSize * 0.06); lowerPanel.setArcHeight(cellSize * 0.06);
        lowerPanel.setFill(Color.web(color, 0.11 * alpha));
        lowerPanel.setStroke(Color.web(color, 0.38 * alpha));
        lowerPanel.setStrokeWidth(Math.max(0.5, cellSize * 0.012));

        // Knob
        double knobY = lpTop + (lpBot - lpTop) * 0.50;
        Circle knob = new Circle(cx + w * 0.22, knobY, cellSize * 0.048);
        knob.setFill(Color.web(color, alpha));
        knob.setEffect(new DropShadow(5, Color.web(color, 0.70 * alpha)));

        // Two hinges on left side
        Group hinges = new Group();
        for (int i = 0; i < 2; i++) {
            double hy = (top + r) + (h - r) * (0.18 + i * 0.54);
            Rectangle hinge = new Rectangle(
                left - cellSize * 0.008, hy - cellSize * 0.020,
                cellSize * 0.048, cellSize * 0.040);
            hinge.setFill(Color.web(color, 0.60 * alpha));
            hinge.setArcWidth(cellSize * 0.010); hinge.setArcHeight(cellSize * 0.010);
            hinges.getChildren().add(hinge);
        }

        Group g;
        if (door.isActivated()) {
            double csw = Math.max(1.5, cellSize * 0.032);
            Line ck1 = new Line(cx - cellSize*0.10, cy, cx - cellSize*0.02, cy + cellSize*0.10);
            Line ck2 = new Line(cx - cellSize*0.02, cy + cellSize*0.10, cx + cellSize*0.13, cy - cellSize*0.08);
            for (Line l : new Line[]{ck1, ck2}) {
                l.setStroke(Color.web(color, 0.65));
                l.setStrokeWidth(csw);
                l.setStrokeLineCap(StrokeLineCap.ROUND);
            }
            g = new Group(threshold, arch, upperPanel, lowerPanel, knob, hinges, ck1, ck2);
        } else {
            g = new Group(threshold, arch, upperPanel, lowerPanel, knob, hinges);
        }
        g.setEffect(new DropShadow(10, Color.web(color, 0.60 * alpha)));
        return g;
    }

    // ── Animated door wrapper (adds continuous glow pulse) ───────────────────

    private Node buildDoorAnimated(DoorCell door, double cx, double cy) {
        Node g = buildDoor(door, cx, cy);
        if (!door.isActivated()) {
            String color = door.getRole() == Role.SCARER ? SCARER : LAUGHER;
            DropShadow lo = new DropShadow(8,  Color.web(color, 0.55));
            DropShadow hi = new DropShadow(22, Color.web(color, 1.00));
            Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO,         e -> g.setEffect(lo)),
                new KeyFrame(Duration.seconds(1.1), e -> g.setEffect(hi)),
                new KeyFrame(Duration.seconds(2.2), e -> g.setEffect(lo))
            );
            pulse.setCycleCount(Timeline.INDEFINITE);
            pulse.play();
            cellAnimations.add(pulse);
        }
        return g;
    }

    // ── Animated card wrapper (adds continuous diamond shimmer) ──────────────

    private Node buildCardAnimated(double cx, double cy) {
        Node g = buildCard(cx, cy);
        DropShadow lo = new DropShadow(6,  Color.web("#4455FF", 0.60));
        DropShadow hi = new DropShadow(18, Color.web("#AABBFF", 1.00));
        Timeline shimmer = new Timeline(
            new KeyFrame(Duration.ZERO,           e -> g.setEffect(lo)),
            new KeyFrame(Duration.millis(700),    e -> g.setEffect(hi)),
            new KeyFrame(Duration.millis(1400),   e -> g.setEffect(lo))
        );
        shimmer.setCycleCount(Timeline.INDEFINITE);
        shimmer.play();
        cellAnimations.add(shimmer);
        return g;
    }

    // ── CARD CELL — Crystal diamond with sparkles ─────────────────────────────

    private Node buildCard(double cx, double cy) {
        double s = cellSize * 0.38;

        Rectangle outer = new Rectangle(cx - s/2.0, cy - s/2.0, s, s);
        outer.setRotate(45);
        outer.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#2A2AEE", 0.85)),
            new Stop(1, Color.web("#5566FF", 0.40))));
        outer.setStroke(Color.web("#7788FF"));
        outer.setStrokeWidth(Math.max(1.2, cellSize * 0.022));

        double si = s * 0.52;
        Rectangle inner = new Rectangle(cx - si/2.0, cy - si/2.0, si, si);
        inner.setRotate(45);
        inner.setFill(Color.web("#AABBFF", 0.38));

        Group sparkles = new Group();
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI * i / 2.0 - Math.PI / 4.0;
            double r1 = si * 0.72 / Math.sqrt(2), r2 = s * 0.72 / Math.sqrt(2);
            Line ray = new Line(cx + r1 * Math.cos(angle), cy + r1 * Math.sin(angle),
                                cx + r2 * Math.cos(angle), cy + r2 * Math.sin(angle));
            ray.setStroke(Color.web("#AABBFF", 0.55));
            ray.setStrokeWidth(Math.max(0.7, cellSize * 0.014));
            sparkles.getChildren().add(ray);
        }

        Group g = new Group(outer, inner, sparkles);
        g.setEffect(new DropShadow(8, Color.web("#4455FF", 0.80)));
        return g;
    }

    // ── CONVEYOR BELT — Animated chevron cascade ──────────────────────────────

    private Node buildConveyor(boolean up, double cx, double cy) {
        String color  = up ? "#00C09A" : RED;
        double w      = cellSize * 0.30;
        double h      = cellSize * 0.12;
        double sp     = cellSize * 0.145;

        Polygon[] chevrons = new Polygon[3];
        Group g = new Group();
        for (int i = 0; i < 3; i++) {
            double yOff = up ? (cellSize * 0.20 - i * sp) : (-cellSize * 0.20 + i * sp);
            Polygon chev = up
                ? new Polygon(cx, cy + yOff - h, cx - w/2, cy + yOff, cx + w/2, cy + yOff)
                : new Polygon(cx, cy + yOff + h, cx - w/2, cy + yOff, cx + w/2, cy + yOff);
            chev.setFill(Color.web(color, 0.20));
            chev.setStroke(Color.web(color, 0.30));
            chev.setStrokeWidth(Math.max(0.6, cellSize * 0.013));
            chevrons[i] = chev;
            g.getChildren().add(chev);
        }
        g.setEffect(new DropShadow(8, Color.web(color, 0.70)));

        // Wave pulse: light travels in movement direction
        // up=true → dim at bottom (index 2), bright at top (index 0)
        // frame 0: chevrons[2] bright, frame 1: chevrons[1] bright, frame 2: chevrons[0] bright
        int[] order = up ? new int[]{2, 1, 0} : new int[]{0, 1, 2};
        double period = 550.0;

        Timeline pulse = new Timeline(
            new KeyFrame(Duration.millis(period * 0 / 3), e -> {
                setChevronOpacity(chevrons, order[0], color, 1.00);
                setChevronOpacity(chevrons, order[1], color, 0.40);
                setChevronOpacity(chevrons, order[2], color, 0.12);
            }),
            new KeyFrame(Duration.millis(period * 1 / 3), e -> {
                setChevronOpacity(chevrons, order[0], color, 0.40);
                setChevronOpacity(chevrons, order[1], color, 1.00);
                setChevronOpacity(chevrons, order[2], color, 0.12);
            }),
            new KeyFrame(Duration.millis(period * 2 / 3), e -> {
                setChevronOpacity(chevrons, order[0], color, 0.12);
                setChevronOpacity(chevrons, order[1], color, 0.40);
                setChevronOpacity(chevrons, order[2], color, 1.00);
            }),
            new KeyFrame(Duration.millis(period))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
        cellAnimations.add(pulse);

        return g;
    }

    private void setChevronOpacity(Polygon[] chevrons, int idx, String color, double op) {
        chevrons[idx].setFill(Color.web(color, op));
        chevrons[idx].setStroke(Color.web(color, Math.min(1.0, op + 0.10)));
    }

    // ── CONTAMINATION SOCK — Prohibition circle + slash ───────────────────────

    private Node buildSock(double cx, double cy) {
        double r  = cellSize * 0.22;
        double sw = Math.max(1.8, cellSize * 0.055);

        Circle ring = new Circle(cx, cy, r);
        ring.setFill(Color.web(RED, 0.08));
        ring.setStroke(Color.web(RED));
        ring.setStrokeWidth(sw);

        Line slash = new Line(cx + r * 0.66, cy - r * 0.66,
                              cx - r * 0.66, cy + r * 0.66);
        slash.setStroke(Color.web(RED));
        slash.setStrokeWidth(sw);
        slash.setStrokeLineCap(StrokeLineCap.ROUND);

        double ix = r * 0.30;
        Line x1 = new Line(cx - ix, cy - ix, cx + ix, cy + ix);
        Line x2 = new Line(cx + ix, cy - ix, cx - ix, cy + ix);
        for (Line l : new Line[]{x1, x2}) {
            l.setStroke(Color.web(RED, 0.55));
            l.setStrokeWidth(Math.max(1, cellSize * 0.025));
            l.setStrokeLineCap(StrokeLineCap.ROUND);
        }

        Group g = new Group(ring, slash, x1, x2);
        g.setEffect(new DropShadow(8, Color.web(RED, 0.75)));
        return g;
    }

    // ── MONSTER CELL — Three claw scratch marks + stationed monster name ──────

    private Node buildClaw(double cx, double cy, String monsterName) {
        Group g = new Group();
        double len     = cellSize * 0.26;
        double spacing = cellSize * 0.11;
        double sw      = Math.max(1.5, cellSize * 0.038);

        for (int i = -1; i <= 1; i++) {
            double ox = i * spacing;
            Line scratch = new Line(
                cx + ox - len * 0.22, cy - len * 0.55,
                cx + ox + len * 0.22, cy + len * 0.28
            );
            scratch.setStroke(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(GOLD)),
                new Stop(1, Color.web(GOLD, 0.25))));
            scratch.setStrokeWidth(sw - Math.abs(i) * Math.max(0.3, cellSize * 0.008));
            scratch.setStrokeLineCap(StrokeLineCap.ROUND);
            g.getChildren().add(scratch);
        }

        // Stationed monster name — truncated to fit
        double fontSize = Math.max(6, cellSize * 0.105);
        Text nameText = new Text(monsterName);
        nameText.setFont(Font.font("Courier New", FontWeight.BOLD, fontSize));
        nameText.setFill(Color.web(GOLD, 0.92));
        // Approximate center: each char ~0.6× fontSize wide
        double approxW = monsterName.length() * fontSize * 0.60;
        nameText.setX(cx - approxW / 2.0);
        nameText.setY(cy + len * 0.55);
        g.getChildren().add(nameText);

        g.setEffect(new DropShadow(8, Color.web(GOLD, 0.80)));
        return g;
    }

    // ── n-pointed star ────────────────────────────────────────────────────────

    private Polygon makeStar(double cx, double cy, double outerR, double innerR, int pts) {
        double[] coords = new double[pts * 4];
        for (int i = 0; i < pts; i++) {
            double outerA  = Math.PI * 2 * i / pts - Math.PI / 2;
            coords[i*4]   = cx + outerR * Math.cos(outerA);
            coords[i*4+1] = cy + outerR * Math.sin(outerA);
            double innerA  = outerA + Math.PI / pts;
            coords[i*4+2] = cx + innerR * Math.cos(innerA);
            coords[i*4+3] = cy + innerR * Math.sin(innerA);
        }
        return new Polygon(coords);
    }

    // ── Value label (energy / transport steps) ────────────────────────────────

    private Label buildValueLabel(Cell cell) {
        if (cell instanceof DoorCell) {
            DoorCell door = (DoorCell) cell;
            String sign  = door.getEnergy() > 0 ? "+" : "";
            String color = door.getRole() == Role.SCARER ? SCARER : LAUGHER;
            double op    = door.isActivated() ? 0.3 : 1.0;
            Label l = new Label(sign + door.getEnergy());
            l.setStyle("-fx-font-size: 8px; -fx-font-family: 'Courier New'; -fx-font-weight: bold;" +
                       "-fx-text-fill: " + color + "; -fx-opacity: " + op + ";");
            l.setEffect(new DropShadow(4, Color.web(color, 0.7 * op)));
            return l;
        }
        if (cell instanceof ConveyorBelt || cell instanceof ContaminationSock) {
            TransportCell tc = (TransportCell) cell;
            int eff   = tc.getEffect();
            String sign  = eff > 0 ? "+" : "";
            String color = eff > 0 ? "#00C09A" : RED;
            Label l = new Label(sign + eff);
            l.setStyle("-fx-font-size: 8px; -fx-font-family: 'Courier New'; -fx-font-weight: bold;" +
                       "-fx-text-fill: " + color + ";");
            return l;
        }
        return null;
    }

    // ── Player token with image ───────────────────────────────────────────────

    private StackPane makeToken(Image img, String color, int size) {
        StackPane token = new StackPane();

        Circle halo = new Circle(size / 2.0 + 2);
        halo.setFill(Color.web(color, 0.18));
        halo.setStroke(Color.web(color, 0.90));
        halo.setStrokeWidth(Math.max(1.5, size * 0.06));
        halo.setEffect(new DropShadow(size * 0.35, Color.web(color, 0.95)));

        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(size); iv.setFitHeight(size);
            iv.setPreserveRatio(true); iv.setSmooth(true);
            token.getChildren().addAll(halo, iv);
        } else {
            Circle disc = new Circle(size / 2.0);
            disc.setFill(Color.web(color, 0.28));
            String name = color.equals(PLAYER_C)
                ? controller.getPlayer().getName()
                : controller.getOpponent().getName();
            String initial = name.length() > 0 ? String.valueOf(name.charAt(0)) : "?";
            Label lbl = new Label(initial);
            lbl.setStyle("-fx-font-size: " + (int)(size * 0.38) + "px;" +
                         "-fx-font-weight: bold; -fx-text-fill: " + color + ";");
            token.getChildren().addAll(halo, disc, lbl);
        }
        return token;
    }

    // ── Cell center in board coordinate space ─────────────────────────────────

    private double[] cellCenter(int idx) {
        int[] dp  = toDisplay(idx);
        double x  = 6.0 + dp[1] * (cellSize + GAP) + cellSize / 2.0;
        double y  = 6.0 + dp[0] * (cellSize + GAP) + cellSize / 2.0;
        return new double[]{x, y};
    }

    // ── Style helpers ─────────────────────────────────────────────────────────

    private String cellBg(Cell cell, int idx) {
        if (idx == 0)  return START_BG;
        if (idx == 99) return END_BG;
        if (cell instanceof DoorCell)
            return ((DoorCell) cell).getRole() == Role.SCARER ? SCARER_BG : LAUGHER_BG;
        if (cell instanceof CardCell)           return CARD_BG;
        if (cell instanceof ContaminationSock)  return SOCK_BG;
        if (cell instanceof ConveyorBelt)       return CONVEYOR_BG;
        if (cell instanceof MonsterCell)        return MONSTER_BG;
        return NORMAL_BG;
    }

    private String cellBorder(Cell cell, boolean hasPlayer, boolean hasOpponent) {
        if (hasPlayer && hasOpponent) return CYAN;
        if (hasPlayer)   return PLAYER_C;
        if (hasOpponent) return OPP_C;
        if (cell instanceof DoorCell)
            return ((DoorCell) cell).getRole() == Role.SCARER ? "#3A1260" : "#3A3000";
        if (cell instanceof CardCell)           return "#181845";
        if (cell instanceof ContaminationSock)  return "#4A1010";
        if (cell instanceof ConveyorBelt)       return "#104030";
        if (cell instanceof MonsterCell)        return "#402808";
        return "#121C28";
    }

    private String cellTooltip(Cell cell, int idx) {
        StringBuilder sb = new StringBuilder("[").append(idx).append("]  ").append(cell.getName());
        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            sb.append("\n").append(d.getRole()).append(" DOOR  energy=").append(d.getEnergy());
            if (d.isActivated()) sb.append("  [SPENT]");
        } else if (cell instanceof TransportCell) {
            sb.append("\nTransport: ").append(((TransportCell) cell).getEffect()).append(" cells");
        }
        return sb.toString();
    }

    // ── Index mapping ─────────────────────────────────────────────────────────

    private int[] toDisplay(int index) {
        int boardRow = index / 10;
        int boardCol = index % 10;
        if (boardRow % 2 == 1) boardCol = 9 - boardCol;
        return new int[]{9 - boardRow, boardCol};
    }

    private Cell boardCell(int index) {
        Cell[][] grid = controller.getGame().getBoard().getBoardCells();
        int boardRow = index / 10;
        int boardCol = index % 10;
        if (boardRow % 2 == 1) boardCol = 9 - boardCol;
        return grid[boardRow][boardCol];
    }

    private Image loadImg(String filename) {
        try {
            File f = new File("assets/images/" + filename);
            if (f.exists()) return new Image(f.toURI().toString());
        } catch (Exception ignored) {}
        return null;
    }
}
