package gui.board;

import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameLogTest {

    @Test
    void recapCoversOnlyWhatThePlayerMissed() {
        GameEngine.reStartGame(3);
        Player ann = GameEngine.players[0], bo = GameEngine.players[1], anna = GameEngine.players[2];
        ann.setName("Ann");
        bo.setName("Bo");
        anna.setName("Anna");
        GameLog.clear();

        GameLog.startTurn(ann);
        GameLog.add("Ann played Braum.");
        GameLog.startTurn(bo);
        GameLog.addDetail("Bo drew a card.");
        GameLog.add("Bo took Braum from Ann.");
        GameLog.startTurn(anna);
        GameLog.add("Anna played Zoe.");
        GameLog.startTurn(ann);

        GameLog.Recap recap = GameLog.recapFor(ann);
        assertEquals(List.of("Bo took Braum from Ann."), recap.aboutYou());
        assertEquals(List.of("Anna played Zoe."), recap.others()); // Anna is not Ann
        GameEngine.reStartGame(4);
    }
}
