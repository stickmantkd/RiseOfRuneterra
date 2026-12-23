# Rise of Runeterra

A card game for two to six players on one computer, built with Java and JavaFX. The rules follow the board game *Here to Slay*, with a League of Legends theme.

![Game board](screenshots/board.png)

## How to play

Players take turns. Each turn gives you 3 action points (AP). Press End turn to stop early.

| Action | Cost |
|---|---|
| Draw a card | 1 AP |
| Play a Hero, Item or Magic card | 1 AP |
| Use a Hero's ability (once per turn each) | 1 AP |
| Try to defeat an objective | 2 AP |
| Discard your hand and draw 5 new cards | 3 AP |

**You win** by defeating 3 objectives, or by having 5 Heroes of different classes that also differ from your leader's class.

- **Rolls** use two dice. The badge on a Hero, such as `8+`, is the roll its ability needs.
- **Modifier cards** raise or lower any roll, including other players' rolls. The whole table is asked once per roll, and players hold a button to look at their own cards.
- **Challenge cards** can stop another player from playing a Hero. Both players roll, and the challenger wins ties.
- **Hands are hidden.** The active player sits at the bottom of the table, and the game asks you to pass the screen between turns.

Each class has its own symbol: dagger (Assassin), axe (Fighter), hat (Mage), crosshair (Marksman), heart (Support) and shield (Tank). A symbol on an objective shows the class you need. The objectives each player has defeated appear under their leader.

Click any card to read it and use it. Faded cards cannot be played right now, and opening one explains why. Objectives you can attempt have a green border. When a card needs a target, click the Hero on the board.

At the start of each turn, the game shows what that player missed. Press H for a quick guide, which also opens the full rulebook. Press Esc for the menu.

The game has 18 Heroes, 6 leaders, 8 objectives and a 107-card deck.

![Choosing a Hero on the board](screenshots/target.png)

## Run it

You need JDK 24. Gradle downloads everything else.

```bash
./gradlew run     # start the game
./gradlew test    # test the rules
./gradlew guiTest # play the real window at random for 25 seconds
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## How the code is organized

| Package | Contents |
|---|---|
| `nongui` | Game rules: turn engine, cards, dice, challenges and objectives |
| `gui` | JavaFX screens, board, dialogs, settings and sound |

The rules never open a window. When they need a decision or have something to show, they call the [`GameInteraction`](src/main/java/nongui/gamelogic/GameInteraction.java) interface:

- `JavaFxInteraction` asks the players on the game board.
- `HeadlessInteraction` answers automatically, so tests can play without a screen.

The rules still use JavaFX's observable lists, so the board can follow changes to hands and decks.

## Tests

The rule tests cover turns, challenges, objectives and card effects. One of them plays 200 full games with random choices and checks after every action that no card has been lost or copied. A separate test presses random buttons and cards in the real window.

## Sound

The dice, click and hover sounds come from the course version. All other effects and the music are synthesized by [`tools/make_sounds.py`](tools/make_sounds.py). Volume, mute, large text and a setting to skip animations are under Settings.

## Team

[@stickmantkd](https://github.com/stickmantkd), [@ZuBoDoggo](https://github.com/ZuBoDoggo), [@Sira-exe](https://github.com/Sira-exe) and [@TsukiTaggy](https://github.com/TsukiTaggy) made the original course version together.

## Credits

This started as a team project of four for the Programming Methodology course at Chulalongkorn University (CEDT), finished in March 2026. [@stickmantkd](https://github.com/stickmantkd) worked mainly on the turn engine, dice and modifier rules, and parts of the interface.

After the course, @stickmantkd fixed gameplay bugs, separated the rules from the interface, redesigned the interface, added sound and wrote the tests, using Claude Code.

- Some of the course version was written with help from Google Gemini.
- The rules are based on *Here to Slay* by Unstable Games.
- League of Legends characters and artwork belong to Riot Games. This is an unofficial student project, not endorsed by Riot Games or Unstable Games, and it is not for commercial use.
