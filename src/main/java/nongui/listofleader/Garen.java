package nongui.listofleader;

import nongui.baseentity.LeaderCard;
import nongui.baseentity.properties.UnitClass;

/**
 * Represents "Garen" Leader Card.
 * <p>
 * Commander who stands for Demacian honor.
 * Class: Tank
 */
public class Garen extends LeaderCard {

    /**
     * Constructs a new Garen Leader Card with Tank class and modifier enhancement ability.
     */
    public Garen() {
        super(
                "Garen",
                "Commander who stands for Demacian honor.",
                UnitClass.Tank
        );
        setAbilityDescription("Your Modifier cards are 1 stronger: bonuses add 1 more, and penalties subtract 1 more.");
    }
}
