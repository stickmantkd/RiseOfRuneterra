package nongui.gamelogic;

/** Why the rules are asking a player to choose. Bots use it to tell similar questions apart. */
public enum Purpose {
    /** Pick your own main action from the menu. Only people are asked this way. */
    ACT,

    // --- Choosing a Hero on the table ---
    STEAL_HERO, DESTROY_HERO, SACRIFICE_HERO,
    /** Take a Hero and give Neeko in return. */
    SWAP_HERO,
    /** Put an Item on a Hero. The Item's name is the source of the choice. */
    EQUIP_ITEM,
    /** Send a Hero's Item back to its owner's hand. */
    RETURN_ITEM,

    // --- Choosing a player ---
    TAKE_CARDS_FROM, MAKE_DISCARD, MAKE_SACRIFICE, TRADE_HANDS,

    // --- Choosing a card or an amount ---
    DISCARD, HOW_MANY_TO_DISCARD, TAKE_FROM_DISCARD_PILE,
    /** Play a card that was just drawn, for no action points. */
    PLAY_FREE,

    // --- Reacting to other players ---
    CHALLENGE, CHANGE_ROLL
}
