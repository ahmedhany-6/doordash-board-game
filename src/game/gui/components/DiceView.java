package game.gui.components;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.Random;

public class DiceView extends StackPane {

    private static final String CYAN  = "#00D4FF";
    private static final String BG    = "#080E20";
    private static final String PANEL = "#0A1428";

    private final Label valueLabel;
    private final Label captionLabel;
    private int currentValue = 0;

    public DiceView() {
        setPrefSize(110, 110);
        setMaxSize(110, 110);

        // Outer glow border
        setStyle(
            "-fx-background-color: " + PANEL + ";" +
            "-fx-border-color: " + CYAN + ";" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;"
        );
        setEffect(new DropShadow(14, Color.web(CYAN, 0.45)));

        // Die face rectangle
        Rectangle face = new Rectangle(72, 72);
        face.setFill(Color.web(BG));
        face.setStroke(Color.web(CYAN, 0.5));
        face.setStrokeWidth(1.5);
        face.setArcWidth(10);
        face.setArcHeight(10);

        InnerShadow inner = new InnerShadow(8, Color.web(CYAN, 0.2));
        face.setEffect(inner);

        // Value number
        valueLabel = new Label("?");
        valueLabel.setStyle(
            "-fx-font-family: 'Creepster'; -fx-font-size: 40px;" +
            "-fx-text-fill: " + CYAN + ";"
        );
        valueLabel.setEffect(new DropShadow(10, Color.web(CYAN, 0.7)));

        // Caption below
        captionLabel = new Label("DICE");
        captionLabel.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 9px;" +
            "-fx-text-fill: #2A5070; -fx-letter-spacing: 1px;"
        );
        StackPane.setAlignment(captionLabel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(captionLabel, new javafx.geometry.Insets(0, 0, 6, 0));

        getChildren().addAll(face, valueLabel, captionLabel);
    }

    /** Show rolling animation then call onComplete on the JavaFX thread. */
    public void rollAnimate(Runnable onComplete) {
        Random rand = new Random();
        int frames = 12;
        Timeline tl = new Timeline();

        for (int i = 0; i < frames; i++) {
            final int cumulativeDelay = cumulativeMs(frames, i);
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(cumulativeDelay), e -> {
                valueLabel.setText(String.valueOf(rand.nextInt(6) + 1));
            }));
        }

        int totalMs = cumulativeMs(frames, frames);
        tl.getKeyFrames().add(new KeyFrame(Duration.millis(totalMs), e -> {
            if (currentValue > 0) valueLabel.setText(String.valueOf(currentValue));
            pulseGlow();
            bounceReveal();
            if (onComplete != null) onComplete.run();
        }));

        // Shake jitter during roll
        shakeWhileRolling(totalMs);
        tl.play();
    }

    private void shakeWhileRolling(int totalMs) {
        int steps = totalMs / 30;
        Random r  = new Random();
        Timeline shake = new Timeline();
        for (int i = 0; i <= steps; i++) {
            double tx = (i < steps) ? (r.nextDouble() * 10 - 5) : 0;
            double ty = (i < steps) ? (r.nextDouble() * 8  - 4) : 0;
            double rot = (i < steps) ? (r.nextDouble() * 14 - 7) : 0;
            shake.getKeyFrames().add(new KeyFrame(Duration.millis(i * 30),
                new KeyValue(translateXProperty(), tx),
                new KeyValue(translateYProperty(), ty),
                new KeyValue(rotateProperty(),     rot)
            ));
        }
        shake.play();
    }

    private void bounceReveal() {
        setScaleX(0.6); setScaleY(0.6);
        Timeline t = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(scaleXProperty(), 0.6),
                new KeyValue(scaleYProperty(), 0.6)),
            new KeyFrame(Duration.millis(160),
                new KeyValue(scaleXProperty(), 1.18, Interpolator.EASE_OUT),
                new KeyValue(scaleYProperty(), 1.18, Interpolator.EASE_OUT)),
            new KeyFrame(Duration.millis(240),
                new KeyValue(scaleXProperty(), 0.92),
                new KeyValue(scaleYProperty(), 0.92)),
            new KeyFrame(Duration.millis(320),
                new KeyValue(scaleXProperty(), 1.00),
                new KeyValue(scaleYProperty(), 1.00))
        );
        t.play();
    }

    /** Set the actual value that will be revealed at end of animation. */
    public void setFinalValue(int v) {
        this.currentValue = v;
        valueLabel.setText(String.valueOf(v));
    }

    /** Instantly display a value without animation. */
    public void showValue(int v) {
        currentValue = v;
        valueLabel.setText(String.valueOf(v));
    }

    public void reset() {
        currentValue = 0;
        valueLabel.setText("?");
        valueLabel.setEffect(new DropShadow(10, Color.web(CYAN, 0.7)));
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private int cumulativeMs(int total, int index) {
        int sum = 0;
        for (int i = 0; i <= index; i++) sum += 50 + (int)(i * i * 1.5);
        return sum;
    }

    private void pulseGlow() {
        DropShadow bright = new DropShadow(26, Color.web(CYAN, 1.0));
        bright.setSpread(0.3);
        valueLabel.setEffect(bright);
        Timeline fade = new Timeline(
            new KeyFrame(Duration.millis(400), e ->
                valueLabel.setEffect(new DropShadow(10, Color.web(CYAN, 0.7))))
        );
        fade.play();
    }
}
