package game.gui;

import game.engine.Role;
import game.engine.dataloader.DataLoader;
import game.engine.monsters.Monster;
import game.gui.screens.GameOverScreen;
import game.gui.screens.MainMenuScreen;
import game.gui.screens.GameScreen;
import game.gui.screens.MonsterSelectScreen;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.ArrayList;

public class GameApp extends Application {

    public static final double WIDTH  = 1400;
    public static final double HEIGHT = 860;

    private static Stage   primaryStage;
    private static String  lastP1MonsterName;
    private static String  lastP2MonsterName;
    private static Role    lastP1Role;
    private static boolean lastVsHuman;

    @Override
    public void start(Stage stage) {
        try {
            java.io.File binDir   = new java.io.File(GameApp.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            java.io.File fontFile = new java.io.File(binDir.getParentFile(), "assets/fonts/Creepster-Regular.ttf");
            if (fontFile.exists()) {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(fontFile)) {
                    Font.loadFont(fis, 14);
                }
            }
        } catch (Exception ignored) {}
        primaryStage = stage;
        stage.setTitle("DOORDASH  ·  SCARE vs LAUGH TOUCHDOWN");
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        stage.setResizable(true);
        stage.setMinWidth(WIDTH);
        stage.setMinHeight(HEIGHT);
        stage.setScene(buildScene(MainMenuScreen.create()));
        stage.show();
    }

    // ── Navigation helpers ────────────────────────────────────────────────────

    public static void navigateTo(Parent root) {
        primaryStage.setScene(buildScene(root));
    }

    public static void showMainMenu() {
        navigateTo(MainMenuScreen.create());
    }

    public static void startGame(Role role) {
        try {
            GameController ctrl = new GameController(role);
            navigateTo(new GameScreen(ctrl));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void startGame(Role p1Role, Monster p1Monster, Monster p2Monster, boolean vsHuman) {
        lastP1Role        = p1Role;
        lastP1MonsterName = p1Monster.getName();
        lastP2MonsterName = p2Monster.getName();
        lastVsHuman       = vsHuman;
        try {
            GameController ctrl = new GameController(p1Role, p1Monster, p2Monster, vsHuman);
            navigateTo(new GameScreen(ctrl));
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static void replayGame() {
        if (lastP1Role == null) { showMainMenu(); return; }
        try {
            ArrayList<Monster> all = DataLoader.readMonsters();
            Monster p1 = all.stream().filter(m -> m.getName().equals(lastP1MonsterName)).findFirst().orElse(null);
            Monster p2 = all.stream().filter(m -> m.getName().equals(lastP2MonsterName)).findFirst().orElse(null);
            if (p1 == null || p2 == null) { showMainMenu(); return; }
            startGame(lastP1Role, p1, p2, lastVsHuman);
        } catch (Exception ex) { showMainMenu(); }
    }

    public static void showGameOver(String winnerName, boolean playerWon, Role playerRole,
                                    int playerEnergy, int opponentEnergy, boolean vsHuman) {
        navigateTo(new GameOverScreen(winnerName, playerWon, playerRole, playerEnergy, opponentEnergy, vsHuman));
    }

    public static void showGameOver(String winnerName, boolean playerWon, Role playerRole,
                                    int playerEnergy, int opponentEnergy) {
        navigateTo(new GameOverScreen(winnerName, playerWon, playerRole, playerEnergy, opponentEnergy, false));
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    // ── Internal ──────────────────────────────────────────────────────────────

    private static Scene buildScene(Parent root) {
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        return scene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
