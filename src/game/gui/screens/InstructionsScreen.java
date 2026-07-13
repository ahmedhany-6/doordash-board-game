package game.gui.screens;

import game.gui.GameApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class InstructionsScreen extends BorderPane {

    private static final String BG     = "#070C1A";
    private static final String PANEL  = "#0D1530";
    private static final String CYAN   = "#00D4FF";
    private static final String SCARER = "#8B35FF";
    private static final String LAUGHER= "#35DD00";
    private static final String TEXT   = "#B8D8E8";
    private static final String DIM    = "#5A7090";
    private static final String GOLD   = "#FFD700";
    private static final String RED    = "#FF4455";

    public static InstructionsScreen create() { return new InstructionsScreen(); }

    private InstructionsScreen() {
        setStyle("-fx-background-color: " + BG + ";");
        buildTopBar();
        buildContent();
        buildBottomBar();
    }

    private void buildTopBar() {
        HBox bar = new HBox(20);
        bar.setPrefHeight(52);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 24, 0, 24));
        bar.setStyle("-fx-background-color: " + PANEL + "; -fx-border-color: " + CYAN +
                     "; -fx-border-width: 0 0 2 0;");
        bar.setEffect(new DropShadow(8, Color.web(CYAN, 0.3)));

        Label title = new Label("INSTRUCTIONS  ·  GAME MANUAL");
        title.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px; " +
                       "-fx-text-fill: " + CYAN + "; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button back = navButton("← BACK TO MENU");
        back.setOnAction(e -> GameApp.showMainMenu());

        bar.getChildren().addAll(title, spacer, back);
        setTop(bar);
    }

    private void buildContent() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 60, 30, 60));

        content.getChildren().addAll(
            section("🎯  OBJECTIVE",
                "Race across the 100-cell board (positions 0 → 99).\n" +
                "Win by reaching position 99 AND having at least 1000 energy.\n" +
                "Both conditions must be met simultaneously!"),

            section("🎲  GAMEPLAY",
                "• Each turn: click Roll Dice — the engine rolls 1–6 and moves you.\n" +
                "• The AI opponent auto-plays after your turn with a 1.2 s delay.\n" +
                "• You may use your Powerup (costs 500 energy) before rolling.\n" +
                "• If you land where the opponent stands, you are moved back."),

            cellLegend(),

            section("👾  MONSTER TYPES",
                roleRow("Dynamo",     "Gains 2× energy from all sources. Powerup: freezes opponent for 1 turn.", SCARER),
                roleRow("Dasher",     "Always moves 2× distance. Powerup: 3× speed for 3 turns.", SCARER),
                roleRow("MultiTasker","Moves ½ distance but gains +200 energy on every setEnergy call. Powerup: full speed for 2 turns.", LAUGHER),
                roleRow("Schemer",    "Gains +10 energy on every setEnergy call. Powerup: steals 10 energy from everyone.", LAUGHER)),

            section("🃏  CARD EFFECTS",
                "Position Swap    — Swap board positions with opponent if you are behind.\n" +
                "Super Shield     — Block the next negative effect (shield breaks after one hit).\n" +
                "Small Snatcher   — Steal 50 energy from opponent.\n" +
                "Sneaky Thief     — Steal 100 energy from opponent.\n" +
                "Contamination Code — You return to position 0.\n" +
                "2319 Alert       — Opponent returns to position 0.\n" +
                "Mind Scramble    — Both monsters confused 2 turns (roles swap).\n" +
                "Total Confusion  — Both monsters confused 3 turns (roles swap)."),

            section("⌨  CONTROLS",
                "Roll Dice  — Take your turn (main action).\n" +
                "Use Powerup— Activate your monster's special ability (500 energy cost).\n\n" +
                "[W key]  — [DEV] Teleport your monster to position 99.\n" +
                "[E key]  — [DEV] Add 1000 energy to your monster."),

            section("🏁  DOOR CELLS  (odd-numbered positions)",
                "Purple doors: +energy to Scarers, −energy to Laughers.\n" +
                "Green doors:  +energy to Laughers, −energy to Scarers.\n" +
                "Each door activates only ONCE per game (✓ = spent).\n" +
                "Landing also benefits/harms all teammates in the stationed area.")
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + "; -fx-border-width: 0;");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        setCenter(scroll);
    }

    private void buildBottomBar() {
        HBox bar = new HBox();
        bar.setPrefHeight(4);
        bar.setStyle("-fx-background-color: " + CYAN + ";");
        bar.setEffect(new DropShadow(8, Color.web(CYAN)));
        setBottom(bar);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private VBox section(String heading, String... lines) {
        VBox box = new VBox(8);
        Label h = new Label(heading);
        h.setStyle("-fx-font-family: 'Arial Black'; -fx-font-size: 15px; " +
                   "-fx-text-fill: " + CYAN + "; -fx-font-weight: bold;");
        h.setEffect(new DropShadow(6, Color.web(CYAN, 0.4)));
        box.getChildren().add(h);

        for (String line : lines) {
            Label l = new Label(line);
            l.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; " +
                       "-fx-text-fill: " + TEXT + "; -fx-wrap-text: true;");
            l.setWrapText(true);
            box.getChildren().add(l);
        }

        box.setStyle("-fx-background-color: " + PANEL + "; " +
                     "-fx-border-color: #1A2A48; -fx-border-width: 1px; " +
                     "-fx-border-radius: 4px; -fx-background-radius: 4px; " +
                     "-fx-padding: 14 18 14 18;");
        return box;
    }

    private String roleRow(String name, String desc, String color) {
        return name + " — " + desc;
    }

    private VBox cellLegend() {
        VBox box = new VBox(8);
        Label h = new Label("🗺  CELL TYPES");
        h.setStyle("-fx-font-family: 'Arial Black'; -fx-font-size: 15px; " +
                   "-fx-text-fill: " + CYAN + "; -fx-font-weight: bold;");
        h.setEffect(new DropShadow(6, Color.web(CYAN, 0.4)));
        box.getChildren().add(h);

        String[][] entries = {
            {"#101825", "#00F5FF",  "You",      "Your current position on the board."},
            {"#101825", "#FF3080",  "AI",       "Opponent's current position on the board."},
            {"#200840", SCARER,     "🚪 Purple", "Scarer Door — gives energy to Scarers, drains Laughers."},
            {"#082218", LAUGHER,    "🚪 Green",  "Laugher Door — gives energy to Laughers, drains Scarers."},
            {"#0A0A28", "#5555FF",  "🃏 Card",   "Card Cell — draw a random effect card."},
            {"#082028", "#00C0A0",  "▲ Teal",   "Conveyor Belt — transport forward."},
            {"#280808", RED,        "⊗ Red",    "Contamination Sock — transport back + lose 100 energy."},
            {"#201808", GOLD,       "★ Gold",   "Monster Cell — trigger an ally's powerup or swap energy with enemy."},
            {"#051A08", "#00FF80",  "🏁 START", "Starting position (index 0)."},
            {"#051A2A", CYAN,       "★ WIN",    "Winning cell (index 99) — reach here with ≥1000 energy to win!"},
        };

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(6);
        int row = 0;
        for (String[] e : entries) {
            Rectangle swatch = new Rectangle(22, 22);
            swatch.setFill(Color.web(e[0]));
            swatch.setStroke(Color.web(e[1]));
            swatch.setStrokeWidth(2);
            swatch.setArcWidth(4); swatch.setArcHeight(4);

            Label nameL = new Label(e[2]);
            nameL.setStyle("-fx-font-size: 12px; -fx-text-fill: " + e[1] + "; " +
                           "-fx-font-family: 'Courier New'; -fx-font-weight: bold;");
            nameL.setMinWidth(100);

            Label descL = new Label(e[3]);
            descL.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT + "; -fx-font-family: 'Segoe UI';");

            grid.add(swatch, 0, row);
            grid.add(nameL,  1, row);
            grid.add(descL,  2, row);
            row++;
        }
        box.getChildren().add(grid);
        box.setStyle("-fx-background-color: " + PANEL + "; " +
                     "-fx-border-color: #1A2A48; -fx-border-width: 1px; " +
                     "-fx-border-radius: 4px; -fx-background-radius: 4px; " +
                     "-fx-padding: 14 18 14 18;");
        return box;
    }

    private Button navButton(String text) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + CYAN + "; -fx-background-color: #04151E;" +
            "-fx-border-color: " + CYAN + "; -fx-border-width: 1.5px;" +
            "-fx-border-radius: 3px; -fx-background-radius: 3px; -fx-cursor: hand;" +
            "-fx-padding: 7 18 7 18;");
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle() + "-fx-background-color: #082838;"));
        b.setOnMouseExited(e -> b.setStyle(b.getStyle().replace("-fx-background-color: #082838;", "")));
        return b;
    }
}
