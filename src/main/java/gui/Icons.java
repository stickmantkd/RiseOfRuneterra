package gui;

import javafx.scene.shape.SVGPath;

/** Line icons drawn on a 20 x 20 grid with one stroke width. */
public final class Icons {

    public static final String DRAW = "M4 5 h8 v12 h-8 z M8 5 v-2 h8 v12 h-4";
    public static final String PLAY = "M5 3 h10 v14 h-10 z M10 13 v-6 M7.5 9.5 l2.5 -2.5 l2.5 2.5";
    public static final String ABILITY = "M11 2 L5 11 h5 L9 18 L15 9 h-5 z";
    public static final String OBJECTIVE = "M10 3 a7 7 0 1 0 0.01 0 M10 7 a3 3 0 1 0 0.01 0";
    public static final String NEW_HAND = "M16 8 a6.5 6.5 0 0 0 -12 1 M16 3.5 v4.5 h-4.5 M4 12 a6.5 6.5 0 0 0 12 -1 M4 16.5 v-4.5 h4.5";
    public static final String END_TURN = "M3 10 h11 M10 5.5 l4.5 4.5 l-4.5 4.5 M17 4 v12";
    public static final String DECK = "M3 6 l7 -3 l7 3 l-7 3 z M3 10 l7 3 l7 -3 M3 14 l7 3 l7 -3";
    public static final String DISCARD = "M4 6 h12 M8 6 v-2 h4 v2 M5.5 6 l1 11 h7 l1 -11";
    public static final String TROPHY = "M6 3 h8 v5 a4 4 0 0 1 -8 0 z M6 5 h-3 a3 3 0 0 0 3 3 M14 5 h3 a3 3 0 0 1 -3 3 M10 12 v3 M7 17 h6";
    public static final String HELP = "M7 7 a3 3 0 1 1 4 3 c-1 0.5 -1 1 -1 2 M10 15.5 v0.5";
    public static final String SOUND = "M3 8 h3 l4 -4 v12 l-4 -4 h-3 z M13 7.5 a4 4 0 0 1 0 5 M15 5 a7 7 0 0 1 0 10";
    public static final String MUTED = "M3 8 h3 l4 -4 v12 l-4 -4 h-3 z M13 8 l4 4 M17 8 l-4 4";
    public static final String SWORDS = "M4 4 l9 9 M16 4 l-9 9 M11 15 l4 -4 M9 15 l-4 -4 M13.5 13.5 l3 3 M6.5 13.5 l-3 3";

    private Icons() {}

    public static SVGPath of(String path) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add("icon");
        return icon;
    }
}
