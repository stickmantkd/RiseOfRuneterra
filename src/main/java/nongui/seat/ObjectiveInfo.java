package nongui.seat;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.properties.UnitClass;

/**
 * An objective on the table.
 *
 * @param rollTarget    The roll that defeats it.
 * @param requiredClass The class it asks for, or null.
 * @param requirementMet Whether the viewing player's party meets its requirement.
 */
public record ObjectiveInfo(int slot, String name, int rollTarget, UnitClass requiredClass, boolean requirementMet,
                            String prize, String punishment) {

    static ObjectiveInfo of(int slot, Objective objective, Player viewer) {
        return new ObjectiveInfo(slot, objective.getName(), objective.getMinTargetRoll(), objective.getRequiredClass(),
                objective.canTry(viewer), objective.getPrizeDescription(), objective.getPunishmentDescription());
    }
}
