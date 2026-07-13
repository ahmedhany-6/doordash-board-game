package game.gui;

import game.engine.Game;
import game.engine.Role;
import game.engine.cells.Cell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Monster;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameController {

    private final Game       game;
    private final Role       playerRole;
    private final boolean    vsHuman;
    private final StringBuilder logBuffer;
    private final List<String>  eventHistory;
    private boolean powerupUsedThisTurn = false;

    public GameController(Role role) throws IOException {
        this.playerRole   = role;
        this.vsHuman      = false;
        this.logBuffer    = new StringBuilder();
        this.eventHistory = new ArrayList<>();

        // Redirect stdout so engine print-statements become event log entries
        PrintStream capturer = new PrintStream(new OutputStream() {
            @Override public void write(int b) { logBuffer.append((char) b); }
        }, true);
        System.setOut(capturer);

        this.game = new Game(role);
    }

    public GameController(Role playerRole, Monster playerMonster, Monster opponentMonster, boolean vsHuman) throws IOException {
        this.playerRole   = playerRole;
        this.vsHuman      = vsHuman;
        this.logBuffer    = new StringBuilder();
        this.eventHistory = new ArrayList<>();
        PrintStream capturer = new PrintStream(new OutputStream() {
            @Override public void write(int b) { logBuffer.append((char) b); }
        }, true);
        System.setOut(capturer);
        this.game = new Game(playerMonster, opponentMonster);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public Game    getGame()       { return game; }
    public Role    getPlayerRole() { return playerRole; }
    public Monster getPlayer()     { return game.getPlayer(); }
    public Monster getOpponent()   { return game.getOpponent(); }
    public boolean isPlayerTurn()  { return game.getCurrent() == game.getPlayer(); }
    public Monster getWinner()     { return game.getWinner(); }
    public boolean isVsHuman()     { return vsHuman; }

    public Cell getCellAt(int idx) {
        Cell[][] grid = game.getBoard().getBoardCells();
        int row = idx / 10;
        int col = idx % 10;
        if (row % 2 == 1) col = 9 - col;
        return grid[row][col];
    }
    public int     getLastRoll()   { return game.getLastRoll(); }
    public boolean isPowerupUsedThisTurn() { return powerupUsedThisTurn; }

    // ── Turn execution ────────────────────────────────────────────────────────

    /**
     * Execute the current monster's turn; returns the engine log text.
     * Retries up to maxRetries on InvalidMoveException (position auto-resets in engine).
     */
    public String executeTurnSafe(int maxRetries) {
        logBuffer.setLength(0);
        for (int i = 0; i < maxRetries; i++) {
            try {
                game.playTurn();
                break;
            } catch (InvalidMoveException e) {
                if (i == maxRetries - 1)
                    logBuffer.append("Blocked! Turn skipped after ").append(maxRetries).append(" tries.\n");
            }
        }
        powerupUsedThisTurn = false;
        String log = logBuffer.toString().trim();
        if (!log.isEmpty()) eventHistory.add(log);
        return log;
    }

    // ── Power-up ──────────────────────────────────────────────────────────────

    public String usePowerup() throws OutOfEnergyException {
        logBuffer.setLength(0);
        game.usePowerup();
        powerupUsedThisTurn = true;
        String log = logBuffer.toString().trim();
        if (!log.isEmpty()) eventHistory.add("[POWERUP] " + log);
        return log;
    }

    // ── Event log ─────────────────────────────────────────────────────────────

    public List<String> getEventHistory() {
        return Collections.unmodifiableList(eventHistory);
    }

    public String consumeLog() {
        String s = logBuffer.toString().trim();
        logBuffer.setLength(0);
        return s;
    }

    // ── Cheat / test shortcuts ────────────────────────────────────────────────

    public void cheatTeleportPlayer() {
        game.getPlayer().setPosition(99);
    }

    public void cheatBoostEnergy(int amount) {
        game.getPlayer().setEnergy(game.getPlayer().getEnergy() + amount);
    }

    public void cheatTeleportOpponent() {
        game.getOpponent().setPosition(99);
    }

    public void cheatBoostOpponentEnergy(int amount) {
        game.getOpponent().setEnergy(game.getOpponent().getEnergy() + amount);
    }
}
