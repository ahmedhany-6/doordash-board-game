package game.gui;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();
    public  static AudioManager get() { return INSTANCE; }

    private MediaPlayer        bgPlayer;
    private final List<MediaPlayer> activeSfx = new ArrayList<>();
    private boolean            muted  = false;
    private double             bgVol  = 0.40;
    private double             sfxVol = 0.85;

    private AudioManager() {}

    // ── Background music ──────────────────────────────────────────────────────

    public void playBGM(String filename) {
        stopBGM();
        if (muted) return;
        MediaPlayer player = createPlayer("assets/audio/" + filename);
        if (player == null) return;
        player.setVolume(bgVol);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.play();
        bgPlayer = player;
    }

    public void stopBGM() {
        if (bgPlayer != null) {
            try { bgPlayer.stop(); bgPlayer.dispose(); } catch (Exception ignored) {}
            bgPlayer = null;
        }
    }

    // ── Sound effects ─────────────────────────────────────────────────────────

    public void playSFX(String filename) {
        if (muted) return;
        MediaPlayer player = createPlayer("assets/audio/" + filename);
        if (player == null) return;
        player.setVolume(sfxVol);
        activeSfx.add(player);
        player.setOnEndOfMedia(() -> {
            player.stop();
            player.dispose();
            activeSfx.remove(player);
        });
        player.play();
    }

    // ── Volume / mute ─────────────────────────────────────────────────────────

    public void toggleMute() {
        muted = !muted;
        if (bgPlayer != null) {
            if (muted) bgPlayer.pause();
            else       bgPlayer.play();
        }
    }

    public boolean isMuted() { return muted; }

    // ── Helper ────────────────────────────────────────────────────────────────

    private MediaPlayer createPlayer(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) {
                System.err.println("[Audio] File not found: " + path);
                return null;
            }
            return new MediaPlayer(new Media(f.toURI().toString()));
        } catch (Exception e) {
            System.err.println("[Audio] Failed to load " + path + " — " + e.getMessage());
            return null;
        }
    }
}
