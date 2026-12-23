package gui.dialog;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RulebookTest {

    /** RULEBOOK.md and the rulebook in the game must say the same. */
    @Test
    void thePageMatchesTheGame() throws Exception {
        String page = Files.readString(Path.of("RULEBOOK.md")).replace("\r\n", "\n");
        int rules = 0;
        for (var chapter : Rulebook.CHAPTERS.entrySet()) {
            assertTrue(page.contains("\n## " + chapter.getKey() + "\n"), "Missing chapter: " + chapter.getKey());
            for (Rulebook.Rule rule : chapter.getValue()) {
                assertTrue(page.contains("**" + rule.name() + "**<br>\n" + rule.text() + "\n"), "Different rule: " + rule.name());
                rules++;
            }
        }
        assertEquals(rules, page.split("\\*\\*<br>", -1).length - 1, "RULEBOOK.md has a rule that is not in the game");
    }
}
