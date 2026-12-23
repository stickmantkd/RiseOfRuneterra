package nongui.listofcards.magiccard;

import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameEngine;

/**
 * Represents the "Battle Fury" Magic Card.
 * <p>
 * I've been told I have a... temper.
 * Effect: +2 to all of your rolls until the end of your turn.
 */
public class BattleFury extends MagicCard {

    /**
     * Constructs a new Battle Fury with its identity and effect text.
     */
    public BattleFury() {
        super(
                "Battle Fury",
                "I've been told I have a... temper.",
                "Add 2 to all of your rolls until the end of your turn."
        );
    }

    @Override
    protected boolean cast(Player player) {
        player.setRollBonus(player.getRollBonus() + 2);
        GameEngine.ui().refresh();
        return true;
    }
}
