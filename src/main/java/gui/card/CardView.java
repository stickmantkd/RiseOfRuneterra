package gui.card;

import gui.Icons;
import gui.SoundManager;
import nongui.baseentity.BaseCard;
import nongui.baseentity.LeaderCard;
import nongui.baseentity.Objective;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ClassChangingItemCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

/**
 * Draws any card at any size: artwork, name, roll target and equipped Item.
 */
public final class CardView extends StackPane {

    /** Card height divided by card width. */
    public static final double RATIO = 1.4;
    /** Below this width the name would be unreadable, so it moves to the tooltip. */
    private static final double MIN_NAME_WIDTH = 80;

    private final double cardWidth;

    private CardView(double width) {
        this.cardWidth = width;
        getStyleClass().add("card");
        setMinSize(width, width * RATIO);
        setMaxSize(width, width * RATIO);
    }

    public static CardView of(BaseCard card, double width) {
        CardView view = new CardView(width);
        view.addArt(ImageCache.cardPath(card.getType(), card.getName()), card.getName());
        // Modifier artwork prints its values at the bottom, so its name goes on top.
        view.addName(card.getName(), card instanceof ModifierCard);
        if (card instanceof HeroCard hero) {
            view.addBadge(hero.getRollTarget() + "+");
            view.addClass(hero.getUnitClass(), true);
            view.addItem(hero);
            view.setTip(card.getName() + " (" + hero.getUnitClass() + ")\n" + card.getAbilityDescription());
        } else {
            if (card instanceof ClassChangingItemCard item) view.addClass(item.getNewClass(), false);
            view.setTip(card.getName() + "\n" + card.getAbilityDescription());
        }
        return view;
    }

    public static CardView of(LeaderCard leader, double width) {
        CardView view = new CardView(width);
        view.getStyleClass().add("leader");
        view.addArt(ImageCache.leaderPath(leader.getName()), leader.getName());
        view.addName(leader.getName(), false);
        view.addClass(leader.getUnitClass(), false);
        view.setTip(leader.getName() + " (leader, " + leader.getUnitClass() + ")\n" + leader.getAbilityDescription());
        return view;
    }

    public static CardView of(Objective objective, double width) {
        CardView view = new CardView(width);
        view.addArt(ImageCache.objectivePath(objective.getName()), objective.getName());
        view.addName(objective.getName(), false);
        view.addBadge(objective.getMinTargetRoll() + "+");
        if (objective.getRequiredClass() != null) view.addClass(objective.getRequiredClass(), true);
        view.setTip(objective.getName() + "\nNeeds: " + objective.getRequirementDescription());
        return view;
    }

    /** A defeated objective as a small trophy: artwork only, because text would not be readable. */
    public static CardView trophy(Objective objective, double width) {
        CardView view = new CardView(width);
        view.addArt(ImageCache.objectivePath(objective.getName()), objective.getName());
        view.setTip(objective.getName() + " (defeated)\n" + objective.getPrizeDescription());
        return view;
    }

    /** The back of a card, for cards the viewer should not see. */
    public static CardView faceDown(double width) {
        CardView view = new CardView(width);
        view.getStyleClass().add("face-down");
        SVGPath mark = Icons.of(Icons.SWORDS);
        mark.setScaleX(width / 45);
        mark.setScaleY(width / 45);
        view.getChildren().add(new Group(mark));
        return view;
    }

    /** An empty place on the table. */
    public static Region slot(double width) {
        Region slot = new Region();
        slot.getStyleClass().add("slot");
        slot.setMinSize(width, width * RATIO);
        slot.setMaxSize(width, width * RATIO);
        return slot;
    }

    /** Makes the card react to the mouse and keyboard. */
    public CardView onSelect(Runnable action) {
        getStyleClass().add("clickable");
        setFocusTraversable(true);
        setOnMouseEntered(e -> SoundManager.play(SoundManager.Sound.HOVER));
        setOnMouseClicked(e -> {
            SoundManager.play(SoundManager.Sound.CLICK);
            action.run();
        });
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                e.consume();
                action.run();
            }
        });
        return this;
    }

    /** Fades the card, because it cannot be used right now. It can still be opened if it is clickable. */
    public CardView dimmed() {
        getStyleClass().add("dimmed");
        return this;
    }

    /** Dims the card and prints a short state on it, such as "Used". */
    public CardView withState(String text) {
        getStyleClass().add("spent");
        Label label = new Label(text);
        label.getStyleClass().add("card-state");
        label.setMouseTransparent(true);
        getChildren().add(label);
        return this;
    }

    /** Marks the card as standing for several copies. */
    public CardView withCount(int copies) {
        Label label = new Label("×" + copies);
        label.getStyleClass().add("card-count");
        pinToEdge(label, Pos.TOP_RIGHT);
        return this;
    }

    private void addArt(String path, String name) {
        Image image = ImageCache.get(path, cardWidth);
        if (image == null) {
            Label missing = new Label(name);
            missing.setWrapText(true);
            missing.getStyleClass().add("card-missing");
            getChildren().add(missing);
            return;
        }
        ImageView art = new ImageView(image);
        art.setFitWidth(cardWidth - 4);
        art.setFitHeight(cardWidth * RATIO - 4);
        getChildren().add(art);
    }

    private void addName(String name, boolean top) {
        if (cardWidth < MIN_NAME_WIDTH) return;
        Label label = new Label(name);
        label.getStyleClass().add("card-name");
        // Long names shrink to stay on one line.
        double size = Math.min(cardWidth * 0.125, (cardWidth - 8) / (name.length() * 0.66));
        if (size < 9.5) { // too small to read, so use two lines
            size = 10;
            label.setWrapText(true);
            label.setMaxWidth(cardWidth - 4);
        }
        label.setStyle("-fx-font-size: " + Math.min(size, 15) + "px;");
        pinToEdge(label, top ? Pos.TOP_CENTER : Pos.BOTTOM_CENTER);
        label.setMinWidth(cardWidth - 4);
    }

    private void addBadge(String text) {
        Label badge = new Label(text);
        badge.getStyleClass().add("card-badge");
        badge.setStyle("-fx-font-size: " + Math.max(11, Math.min(cardWidth * 0.15, 20)) + "px;");
        pinToEdge(badge, Pos.TOP_LEFT);
    }

    /**
     * Shows a class symbol on the left edge, which stays visible when cards overlap.
     *
     * @param belowBadge true to leave room for the roll target in the corner.
     */
    private void addClass(UnitClass unitClass, boolean belowBadge) {
        double size = Math.max(19, Math.min(cardWidth * 0.23, 40));
        StackPane icon = ClassIcon.of(unitClass, size);
        pinToEdge(icon, Pos.TOP_LEFT);
        double badgeHeight = Math.max(11, Math.min(cardWidth * 0.15, 20)) * 1.2 + 3;
        StackPane.setMargin(icon, new Insets(belowBadge ? badgeHeight + 5 : 5, 0, 0, 4));
    }

    private void addItem(HeroCard hero) {
        if (hero.getItem() == null) return;
        double width = cardWidth * 0.36;
        Image image = ImageCache.get(ImageCache.itemPath(hero.getItem().getName()), width);
        if (image == null) return;
        ImageView art = new ImageView(image);
        art.setFitWidth(width);
        art.setFitHeight(width * RATIO);
        StackPane frame = new StackPane(art);
        frame.getStyleClass().add("card-item");
        frame.setMaxSize(width + 2, width * RATIO + 2);
        pinToEdge(frame, Pos.CENTER_RIGHT);
    }

    private void pinToEdge(Node node, Pos position) {
        node.setMouseTransparent(true);
        StackPane.setAlignment(node, position);
        StackPane.setMargin(node, new Insets(2)); // inside the border
        getChildren().add(node);
    }

    private void setTip(String text) {
        Tooltip tip = new Tooltip(text);
        tip.setWrapText(true);
        tip.setMaxWidth(280);
        tip.setShowDelay(Duration.millis(450));
        Tooltip.install(this, tip);
    }
}
