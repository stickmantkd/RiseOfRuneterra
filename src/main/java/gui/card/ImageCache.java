package gui.card;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads card artwork once per size step. Small cards use small images, which saves
 * memory and looks sharper than shrinking a full-size picture on every frame.
 */
public final class ImageCache {

    /** Image widths to load. Each is used for cards up to half as wide, for high-density screens. */
    private static final int[] STEPS = {128, 256, 560};

    private static final Map<String, Optional<Image>> CACHE = new ConcurrentHashMap<>();

    private ImageCache() {}

    /**
     * @param path      The artwork's resource path.
     * @param cardWidth The width the card is shown at.
     * @return The image, or null if there is no artwork at that path.
     */
    public static Image get(String path, double cardWidth) {
        int step = STEPS[STEPS.length - 1];
        for (int i = STEPS.length - 1; i >= 0; i--) {
            if (STEPS[i] >= cardWidth * 2) step = STEPS[i];
        }
        int width = step;
        return CACHE.computeIfAbsent(step + path, key -> {
            URL url = ImageCache.class.getResource(path);
            return url == null ? Optional.empty() : Optional.of(new Image(url.toExternalForm(), width, 0, true, true));
        }).orElse(null);
    }

    /** Loads the board-size artwork in the background, so the first game opens without a pause. */
    public static void preload(List<String> paths) {
        Thread loader = new Thread(() -> {
            for (String path : paths) {
                get(path, STEPS[0] / 2.0);
                get(path, STEPS[1] / 2.0);
            }
        }, "artwork-loader");
        loader.setDaemon(true);
        loader.setPriority(Thread.MIN_PRIORITY);
        loader.start();
    }

    public static String cardPath(String type, String name) {
        return "/card/base/" + type.toLowerCase() + "/" + fileName(name);
    }

    public static String leaderPath(String name) { return "/card/leader/" + fileName(name); }

    public static String objectivePath(String name) { return "/card/objective/" + fileName(name); }

    public static String itemPath(String name) { return "/card/base/item card/" + fileName(name); }

    private static String fileName(String name) {
        return name.replaceAll("\\s+", "") + ".png";
    }
}
