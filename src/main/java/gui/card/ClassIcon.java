package gui.card;

import nongui.baseentity.properties.UnitClass;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * The symbol of each class: one simple shape on one color, so it can be
 * recognized by either.
 */
public final class ClassIcon {

    private static final double GRID = 24;

    private ClassIcon() {}

    /** @param size The diameter of the symbol. */
    public static StackPane of(UnitClass unitClass, double size) {
        SVGPath shape = new SVGPath();
        shape.setContent(switch (unitClass) {
            case Assassin -> // dagger
                    "M12 0 L15 5 V14 H19 V17 H13.7 V24 H10.3 V17 H5 V14 H9 V5 Z";
            case Fighter -> // double axe
                    "M11 2 H13 V24 H11 Z M10 5 C7 5 4 3.5 2.5 1.5 C0.5 6.5 0.5 11.5 2.5 16 C4 13.5 7 12.5 10 12.5 Z"
                            + " M14 5 C17 5 20 3.5 21.5 1.5 C23.5 6.5 23.5 11.5 21.5 16 C20 13.5 17 12.5 14 12.5 Z";
            case Mage -> // wizard hat
                    "M0 19 C5 16.5 19 16.5 24 19 C19 23 5 23 0 19 Z"
                            + " M5.5 15.6 L10.5 4 C11.5 1.5 15 0.5 17.5 2.5 C15.8 3 15.2 4.6 15.7 6.4 L18.5 15.6 C14 14.6 10 14.6 5.5 15.6 Z";
            case Maskman -> // crosshair
                    "M12 2.5 A9.5 9.5 0 1 1 11.99 2.5 Z M12 5.6 A6.4 6.4 0 1 0 12.01 5.6 Z"
                            + " M10.5 0 H13.5 V8 H10.5 Z M10.5 16 H13.5 V24 H10.5 Z M0 10.5 H8 V13.5 H0 Z M16 10.5 H24 V13.5 H16 Z";
            case Support -> // heart
                    "M12 22.5 C4 16.5 0.5 12.5 0.5 7.8 C0.5 4 3.4 1.8 6.4 1.8 C9 1.8 11 3.3 12 5.4 C13 3.3 15 1.8 17.6 1.8 C20.6 1.8 23.5 4 23.5 7.8 C23.5 12.5 20 16.5 12 22.5 Z";
            case Tank -> // shield
                    "M12 0.5 L21.5 3.8 V11 C21.5 17.3 17.5 21.5 12 23.5 C6.5 21.5 2.5 17.3 2.5 11 V3.8 Z";
        });
        shape.getStyleClass().add("class-shape");
        // A diagonal blade reads as a dagger. Upright, it would look like a cross.
        if (unitClass == UnitClass.Assassin) shape.setRotate(45);

        double scale = size * 0.6 / GRID;
        shape.setScaleX(scale);
        shape.setScaleY(scale);

        StackPane icon = new StackPane(new Group(shape));
        icon.getStyleClass().addAll("class-icon", "class-" + unitClass.toString().toLowerCase());
        icon.setMinSize(size, size);
        icon.setMaxSize(size, size);
        icon.setMouseTransparent(true);
        icon.setAccessibleText(unitClass.toString());
        return icon;
    }
}
