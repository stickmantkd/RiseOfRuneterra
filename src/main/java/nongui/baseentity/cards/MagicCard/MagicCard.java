package nongui.baseentity.cards.MagicCard;

import nongui.baseentity.ActionCard;
import nongui.baseentity.Player;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;

/**
 * An abstract base class representing a Magic Card in the game.
 * Magic cards typically have one-time spell effects that alter the game state,
 * buff allies, or disrupt opponents when played.
 */
public abstract class MagicCard extends ActionCard {

    // ==========================================
    // Constructor
    // ==========================================

    /**
     * Constructs a new MagicCard with the specified details.
     * The card type is automatically set to "Magic Card".
     *
     * @param name               The name of the magic spell.
     * @param flavorText         The lore or incantation text of the card.
     * @param abilityDescription The description of the spell's mechanical effect.
     */
    public MagicCard(String name, String flavorText, String abilityDescription) {
        super(name, flavorText, abilityDescription, "Magic Card");
    }

    // ==========================================
    // Core Gameplay Logic
    // ==========================================

    /**
     * Casts the spell, then sends it to the discard pile and applies the Mage leader bonus.
     *
     * @param player The player casting the spell.
     * @return true if the spell was cast, false if it failed or was cancelled.
     */
    @Override
    public final boolean playCard(Player player) {
        String reason = whyUnplayable(player);
        if (reason != null) {
            GameEngine.ui().showMessage(getName(), reason);
            return false;
        }
        if (!cast(player)) return false;

        GameEngine.deck.discardCard(this);
        if (player.getOwnedLeader().getUnitClass() == UnitClass.Mage) {
            player.drawRandomCard();
            GameEngine.ui().showStatus("Mage Leader: Magic used! Drawing an extra card.");
        }
        return true;
    }

    /**
     * Applies the spell's own effect.
     *
     * @return true if it took effect, false if nothing was paid or changed.
     */
    protected abstract boolean cast(Player player);

    /** Counts the player's cards without this one, whether or not it has left the hand yet. */
    protected final int otherCards(Player player) {
        return player.getCardsInHand().size() - (player.getCardsInHand().contains(this) ? 1 : 0);
    }
}
