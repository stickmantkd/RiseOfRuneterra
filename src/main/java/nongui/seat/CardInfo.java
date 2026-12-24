package nongui.seat;

import nongui.baseentity.ActionCard;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ChallengeCard.ChallengeCard;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ClassChangingItemCard;
import nongui.baseentity.cards.Itemcard.ItemCard;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;

/**
 * A card as a player reads it.
 *
 * @param unitClass  A Hero's class, or the class an Item changes to. Otherwise null.
 * @param rollTarget What a Hero's ability needs, or 0.
 * @param bonus      A Modifier card's positive value, or 0.
 * @param penalty    A Modifier card's negative value, such as -3, or 0.
 */
public record CardInfo(String name, Kind kind, String text, UnitClass unitClass, int rollTarget, int bonus, int penalty) {

    public enum Kind { HERO, ITEM, MAGIC, MODIFIER, CHALLENGE }

    static CardInfo of(BaseCard card) {
        return switch (card) {
            case HeroCard hero -> new CardInfo(card.getName(), Kind.HERO, card.getAbilityDescription(), hero.getUnitClass(), hero.getRollTarget(), 0, 0);
            case ItemCard item -> new CardInfo(card.getName(), Kind.ITEM, card.getAbilityDescription(),
                    item instanceof ClassChangingItemCard changing ? changing.getNewClass() : null, 0, 0, 0);
            case MagicCard magic -> new CardInfo(card.getName(), Kind.MAGIC, card.getAbilityDescription(), null, 0, 0, 0);
            case ModifierCard modifier -> new CardInfo(card.getName(), Kind.MODIFIER, card.getAbilityDescription(), null, 0,
                    modifier.getPositiveModifier(), modifier.getNegativeModifier());
            case ChallengeCard challenge -> new CardInfo(card.getName(), Kind.CHALLENGE, card.getAbilityDescription(), null, 0, 0, 0);
            default -> throw new IllegalArgumentException("Unknown card: " + card.getName());
        };
    }

    /** Whether the owner could play this card as an action right now. */
    static boolean isPlayable(BaseCard card, Player owner) {
        return card instanceof ActionCard action && action.whyUnplayable(owner) == null;
    }
}
