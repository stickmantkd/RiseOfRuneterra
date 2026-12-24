package nongui.listofcards.herocard.Support;

import nongui.gamelogic.Purpose;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.ObservableList;

/**
 * Represents the "Tahm Kench" Hero Card.
 * <p>
 * <b>Ability: An Acquired Taste</b><br>
 * Requirement: Roll 9+<br>
 * Effect: Choose another player. You and that player swap your entire hands.
 * <p>
 * <i>Tahm Kench offers a bargain that can leave opponents empty-handed and desperate.</i>
 */
public class TahmKench extends HeroCard {
    public TahmKench() {
        super(
                "Tahm Kench",
                "Call me king, call me demon.",
                "An Acquired Taste: Trade hands with another player.",
                UnitClass.Support,
                9
        );
    }

    /**
     * Executes the An Acquired Taste ability.
     * <p>
     * Logic Flow:
     * 1. Target identification: Identify all players except the owner.
     * 2. Interaction: Owner selects a target player via GameChoice.
     * 3. Swap: Exchanges the ObservableList references for hands between the two players.
     * * @param player The player who activated Tahm Kench's ability.
     */
    @Override
    public void useAbility(Player player) {
        List<Player> others = new ArrayList<>(List.of(GameEngine.players));
        others.remove(player);

        Player target = GameChoice.selectPlayer(player, Purpose.TRADE_HANDS, others, "Choose a player to trade hands with");
        if (target == null) return;

        ObservableList<BaseCard> myHand = player.getCardsInHand();
        player.setCardsInHand(target.getCardsInHand());
        target.setCardsInHand(myHand);
        GameEngine.ui().showStatus(player.getName() + " traded hands with " + target.getName() + ".");
        GameEngine.ui().refresh();
    }
}
