package nongui.baseentity.cards.Itemcard;

import nongui.baseentity.ActionCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;
import nongui.gameutils.GameplayUtils;

/**
 * An abstract base class representing an Item Card in the game.
 * Item cards can be equipped to Hero Cards to grant them special abilities,
 * stat boosts, or other continuous effects.
 */
public abstract class ItemCard extends ActionCard {

    // ==========================================
    // Constructor
    // ==========================================

    /**
     * Constructs a new ItemCard with the specified details.
     * The card type is automatically set to "Item Card".
     *
     * @param name               The name of the item.
     * @param flavorText         The lore or background text of the item.
     * @param abilityDescription The description of the item's mechanical effect.
     */
    public ItemCard(String name, String flavorText, String abilityDescription) {
        super(name, flavorText, abilityDescription, "Item Card");
    }

    // ==========================================
    // Core Gameplay Logic
    // ==========================================

    /**
     * Attempts to play the item card by selecting a target player and their hero,
     * then equipping the item to that hero. Includes checks for class synergies (Assassin).
     *
     * @param player The player who is playing the item card.
     * @return true if the item was successfully equipped, false if canceled or failed.
     */
    @Override
    public boolean playCard(Player player) {
        Player target = GameChoice.selectPlayer(player, GameplayUtils.playersWithHeroes(), "Choose whose Hero gets " + getName());
        if (target == null) return false;

        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to equip");
        if (heroIndex == -1) return false;

        HeroCard hero = target.getHeroCard(heroIndex);
        if (!hero.equipItem(this)) {
            GameEngine.ui().showMessage(getName(), hero.getName() + " already has an Item.");
            return false;
        }

        GameEngine.ui().onEvent(GameEvent.ITEM_EQUIPPED);

        // Assassin leader bonus: only after the Item is really equipped.
        if (player.getOwnedLeader().getUnitClass() == UnitClass.Assassin) {
            player.drawRandomCard();
        }
        return true;
    }

    /** Called when this Item is equipped to a Hero. */
    public abstract void onEquip(HeroCard hero);

    /** Called when this Item leaves a Hero. */
    public abstract void onUnEquip(HeroCard hero);
}
