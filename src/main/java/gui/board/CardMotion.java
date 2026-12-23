package gui.board;

import gui.Settings;
import gui.card.CardView;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameEngine;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Moves cards between redraws, so players can follow where a card went. The board
 * is rebuilt on every change, so each card starts from where it was last seen.
 */
final class CardMotion {

    private static final Duration TIME = Duration.millis(420);
    private static final Interpolator EASE = Interpolator.SPLINE(0.16, 1, 0.3, 1);

    /** The middle of a card on the board, and its width. */
    private record Place(double x, double y, double width) { }

    private final Pane board;
    private final Pane ghosts = new Pane();
    private final Map<BaseCard, CardView> views = new IdentityHashMap<>();
    /** Cards that left the table while the game was still deciding what happens to them. */
    private final Map<BaseCard, Place> between = new IdentityHashMap<>();
    private Map<BaseCard, Place> before = new IdentityHashMap<>();

    CardMotion(Pane board) {
        this.board = board;
        ghosts.setManaged(false);
        ghosts.setMouseTransparent(true);
    }

    Pane ghostLayer() { return ghosts; }

    /** Call before a redraw. Remembers where every card is right now, even in mid-movement. */
    void remember(boolean sameTurn) {
        before = new IdentityHashMap<>();
        if (sameTurn) views.forEach((card, view) -> before.put(card, placeOf(view)));
        else between.clear();
        views.clear();
    }

    /** Call for every card that is drawn face up. */
    void add(BaseCard card, CardView view) {
        views.put(card, view);
    }

    /** Call after a redraw. Moves cards from their old places to their new ones. */
    void play(boolean sameTurn, Node deck, Node discardPile) {
        if (!sameTurn || board.getScene() == null || Settings.fastRolls()) {
            between.clear();
            return;
        }
        board.applyCss();
        board.layout();
        between.forEach(before::putIfAbsent);

        views.forEach((card, view) -> {
            between.remove(card);
            Place to = placeOf(view);
            Place from = before.get(card);
            if (from == null) {
                if (card instanceof HeroCard hero && hero.getOwner() != null) return; // came from a hidden hand
                Place pile = placeOf(deck);
                from = new Place(pile.x(), pile.y(), 40);
            }
            if (Math.hypot(from.x() - to.x(), from.y() - to.y()) > 3) slide(view, from, to);
        });

        before.forEach((card, from) -> {
            if (views.containsKey(card)) return;
            CardView hero = heroHolding(card);
            if (GameEngine.deck.getDiscardPile().contains(card)) {
                between.remove(card);
                ghost(card, from, placeOf(discardPile));
            } else if (hero != null) {
                between.remove(card);
                ghost(card, from, placeOf(hero));
            } else {
                between.put(card, from);
            }
        });
    }

    private CardView heroHolding(BaseCard item) {
        for (Player player : GameEngine.players) {
            for (HeroCard hero : player.getOwnedHero()) {
                if (hero != null && hero.getItem() == item) return views.get(hero);
            }
        }
        return null;
    }

    private void slide(CardView view, Place from, Place to) {
        TranslateTransition move = new TranslateTransition(TIME, view);
        move.setFromX(from.x() - to.x());
        move.setFromY(from.y() - to.y());
        move.setToX(0);
        move.setToY(0);
        ScaleTransition scale = new ScaleTransition(TIME, view);
        scale.setFromX(from.width() / to.width());
        scale.setFromY(from.width() / to.width());
        scale.setToX(1);
        scale.setToY(1);
        view.setViewOrder(-2);
        run(new ParallelTransition(move, scale), move, scale, () -> view.setViewOrder(0));
    }

    /** Shows a copy that flies to a pile or a Hero and fades out. */
    private void ghost(BaseCard card, Place from, Place to) {
        CardView copy = CardView.of(card, from.width());
        copy.setLayoutX(from.x() - from.width() / 2);
        copy.setLayoutY(from.y() - from.width() * CardView.RATIO / 2);
        ghosts.getChildren().add(copy);
        TranslateTransition move = new TranslateTransition(TIME, copy);
        move.setToX(to.x() - from.x());
        move.setToY(to.y() - from.y());
        ScaleTransition scale = new ScaleTransition(TIME, copy);
        scale.setToX(0.3);
        scale.setToY(0.3);
        FadeTransition fade = new FadeTransition(Duration.millis(140), copy);
        fade.setDelay(Duration.millis(280));
        fade.setToValue(0);
        run(new ParallelTransition(move, scale, fade), move, scale, () -> ghosts.getChildren().remove(copy));
    }

    private static void run(ParallelTransition all, TranslateTransition move, ScaleTransition scale, Runnable onEnd) {
        move.setInterpolator(EASE);
        scale.setInterpolator(EASE);
        all.setOnFinished(e -> onEnd.run());
        all.play();
    }

    private Place placeOf(Node node) {
        Bounds size = node.getLayoutBounds();
        Point2D middle = board.sceneToLocal(node.localToScene(size.getCenterX(), size.getCenterY()));
        return middle == null ? new Place(0, 0, size.getWidth()) : new Place(middle.getX(), middle.getY(), size.getWidth());
    }
}
