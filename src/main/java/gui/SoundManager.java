package gui;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.util.EnumMap;
import java.util.Map;

/**
 * Plays sound effects and music. The game keeps working without sound if the
 * computer has no audio device.
 */
public final class SoundManager {

    public enum Sound {
        CLICK("buttonclick", 0.5), HOVER("cardhover", 0.35), DICE("diceroll", 0.8),
        DRAW("draw", 1), PLAY("play", 1), DISCARD("discard", 1), EQUIP("equip", 1), MODIFIER("modifier", 1),
        TURN("turn", 1), CHALLENGE("challenge", 1), SUCCESS("success", 1), FAIL("fail", 1),
        DESTROY("destroy", 1), STEAL("steal", 1), VICTORY("victory", 1);

        private final String file;
        private final double level;

        Sound(String file, double level) {
            this.file = file;
            this.level = level;
        }
    }

    private static final long HOVER_GAP_NANOS = 90_000_000;

    private static final Map<Sound, AudioClip> CLIPS = new EnumMap<>(Sound.class);
    private static MediaPlayer music;
    private static boolean available = true;
    private static long lastHover;

    private SoundManager() {}

    /** Loads the effects early, so the first one plays without a delay. */
    public static void load() {
        for (Sound sound : Sound.values()) clip(sound);
    }

    public static void play(Sound sound) {
        double volume = Settings.effectsVolume() * sound.level;
        if (volume <= 0) return;

        // Sweeping the mouse over a hand should not machine-gun the hover sound.
        if (sound == Sound.HOVER) {
            long now = System.nanoTime();
            if (now - lastHover < HOVER_GAP_NANOS) return;
            lastHover = now;
        }
        AudioClip clip = clip(sound);
        if (clip != null) clip.play(volume);
    }

    public static void startMusic() {
        if (!available || music != null) return;
        try {
            music = new MediaPlayer(new Media(SoundManager.class.getResource("/sfx/music.wav").toExternalForm()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            updateMusicVolume();
            music.play();
        } catch (RuntimeException e) {
            music = null;
        }
    }

    public static void updateMusicVolume() {
        if (music != null) music.setVolume(Settings.musicVolume());
    }

    private static AudioClip clip(Sound sound) {
        if (!available) return null;
        try {
            return CLIPS.computeIfAbsent(sound,
                    s -> new AudioClip(SoundManager.class.getResource("/sfx/" + s.file + ".wav").toExternalForm()));
        } catch (RuntimeException e) {
            available = false;
            return null;
        }
    }
}
