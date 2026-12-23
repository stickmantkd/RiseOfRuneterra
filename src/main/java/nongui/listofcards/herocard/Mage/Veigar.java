package nongui.listofcards.herocard.Mage;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Veigar" Hero Card.
 * <p>
 * <b>Ability: Primordial Burst</b><br>
 * Requirement: Roll 7+<br>
 * Effect: Choose an opponent. That player must SACRIFICE one of their own Hero cards.
 * <p>
 * <i>Veigar's power forces others to make impossible choices,
 * destroying their own allies to appease his dark sorcery.</i>
 */
public class Veigar extends HeroCard {

    /**
     * Constructs Veigar with his base stats and ominous flavor text.
     */
    public Veigar(){
        super(
                "Veigar",
                "Know that if the tables were turned, I would show you no mercy!",
                "Primordial Burst: Roll 7+. Choose a player. That player must SACRIFICE a Hero card.",
                UnitClass.Mage,
                7
        );
    }

    /**
     * Executes the Primordial Burst ability.
     * <p>
     * Logic Flow:
     * 1. Target identification: Opponents with at least one hero.
     * 2. Source selection: The owner chooses which opponent to target.
     * 3. Target's Choice: The selected opponent must perform the sacrifice through GameplayUtils.
     * * @param player The player who activated Veigar's ability.
     */
    @Override
    public void useAbility(Player player) {
        Player target = GameChoice.selectPlayer(player, GameplayUtils.opponentsWithHeroes(player), "Choose a player who must SACRIFICE a Hero");
        if (target == null) return;

        GameplayUtils.sacrificeHero(target, 1, "Primordial Burst");
    }
}
