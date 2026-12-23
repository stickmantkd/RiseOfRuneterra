package gui;

import java.util.prefs.Preferences;

/** Player preferences, remembered between games. */
public final class Settings {

    /** Automated runs keep their settings in memory, so they never change the player's own. */
    private static final Preferences STORE =
            Boolean.getBoolean("ror.test") ? null : Preferences.userNodeForPackage(Settings.class);

    private static double effects = STORE == null ? 0 : STORE.getDouble("effects", 0.7);
    private static double music = STORE == null ? 0 : STORE.getDouble("music", 0.35);
    private static boolean muted = STORE != null && STORE.getBoolean("muted", false);
    private static boolean fastRolls = STORE == null || STORE.getBoolean("fastRolls", false);

    private static boolean largeText = STORE != null && STORE.getBoolean("largeText", false);

    private Settings() {}

    public static double effectsVolume() { return muted ? 0 : effects; }
    public static double musicVolume() { return muted ? 0 : music; }
    public static double effects() { return effects; }
    public static double music() { return music; }
    public static boolean muted() { return muted; }

    /** Skips dice and card animations. */
    public static boolean fastRolls() { return fastRolls; }

    /** Makes text larger than the normal 14 px minimum. */
    public static boolean largeText() { return largeText; }

    public static void setLargeText(boolean value) {
        largeText = value;
        if (STORE != null) STORE.putBoolean("largeText", value);
        GameUI.applyTextSize();
    }

    public static void setEffects(double value) {
        effects = value;
        if (STORE != null) STORE.putDouble("effects", value);
    }

    public static void setMusic(double value) {
        music = value;
        if (STORE != null) STORE.putDouble("music", value);
        SoundManager.updateMusicVolume();
    }

    public static void setMuted(boolean value) {
        muted = value;
        if (STORE != null) STORE.putBoolean("muted", value);
        SoundManager.updateMusicVolume();
    }

    public static void setFastRolls(boolean value) {
        fastRolls = value;
        if (STORE != null) STORE.putBoolean("fastRolls", value);
    }
}
