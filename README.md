# Rise of Runeterra

A card game for two to six players on one computer, built with Java and JavaFX. The rules follow the board game *Here to Slay*, with a League of Legends theme.

## Contents

- [How to play](#how-to-play)
- [Run it](#run-it)
- [Patch notes](#patch-notes): [latest version](#2121) · [rebuilt game (2.0.0)](#200) · [course submission (1.0.0)](#100) · [course development (0.x.x)](#090)
- [How the code is organized](#how-the-code-is-organized)
- [Tests](#tests)
- [Sound](#sound)
- [Team](#team)
- [Credits](#credits)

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

## Patch notes

Newest first. **1.0.0** is the version submitted for the course. The full developer change log is in [HISTORY.md](HISTORY.md).

Versions follow [Semantic Versioning](https://semver.org): the first number changes when the game is rebuilt, the second when something is added, and the third for fixes.

### 2.12.1
- Corrected the rulebook's advice on when to draw a new hand.

### 2.12.0
- **New hand**: spend 3 action points to discard your whole hand and draw 5 new cards.

### 2.11.0
- **End turn**: stop early if you don't want to use your remaining action points. The shortcut is E.

### 2.10.1
- The rulebook now highlights rule words correctly.

### 2.10.0
- **Easier to read**: the smallest text is bigger everywhere, and Settings has a **Large text** option.
- Buttons are only highlighted when you use the keyboard, so "Draw a card" no longer looks already chosen.

### 2.9.0
- **Card animations**: cards move to their new place when they are drawn, played, stolen or discarded. You can turn this off in Settings.

### 2.8.0
- **Rulebook**: eight chapters with detailed rules, advice and answers to unclear cases.
- **How to play** is now one short page.
- All cards and objectives are written in plain sentences.

### 2.7.0
- **Turn recap**: when your turn starts, you see what happened since your last one, with anything about you first.
- The game log is grouped by turn.

### 2.6.0
- **Pause menu**: press Esc to restart, change players, open the rules or quit.

### 2.5.0
- **Choose targets on the board**: Heroes you can pick light up, and you click one.
- Cards you can't play right now are faded and say why, like "No other player has a Hero to steal" on Charm.

### 2.4.0
- **One question per roll**: the whole table is asked together who wants to change a roll, until nobody does.
- **Hold to peek**: Modifier cards stay hidden until their owner holds a button.

### 2.3.0
- **2 to 6 players**, chosen on the start screen.
- Cards that say "any Hero" or "any player" now include you and your own Heroes: Caitlyn, Olaf, Veigar and Volibear.

### 2.2.0
- **Defeated objectives** appear under each player's leader, so everyone can see who is close to winning.

### 2.1.0
- **Class symbols** on Heroes, leaders, Items and objectives. A symbol on an objective shows the class you need.

### 2.0.0
- **New interface**: the active player sits at the bottom with large cards, everything happens in one window, and there are start, handover and victory screens.
- **Hidden hands**: you only see the hand of the player whose turn it is.
- **Music and 12 new sound effects**, with volume and mute in Settings.
- Names, roll targets and class progress are shown on the board, and the window can be resized or full screen.
- Balance: a turn bonus now counts once in a challenge instead of twice, and turn bonuses end when your turn does.
- Fixed **Play again**, which kept the old cards and dealt from an overfilled deck.
- Fixed Heroes disappearing when you played one with a full party.
- Fixed rolls above 12 losing against objectives.
- Fixed Olaf destroying the wrong Hero, and a crash when you cancelled Shaco's ability.
- Fixed Rift Herald's prize, which did nothing, and Zoe, who created cards that weren't in the deck.
- Magic cards now go to the discard pile, and the discard pile becomes the new deck when the deck runs out.
- Fixed the game using more and more memory the longer you played.

### 1.0.1
- First attempt at fixing rolls above 12 against objectives. The fix was completed in 2.0.0.

### 1.0.0
- **Course submission.** A four-player game with 18 Heroes, 11 Items, 5 Magic cards, 5 kinds of Modifier cards, 6 leaders and 8 objectives.
- **Sound effects** for clicks, cards and dice.

### 0.9.0
- **Victory window** with Play again.
- Gold card borders, clearer objectives, and a normal four-player setup.
- Fixed challenges removing the wrong number of cards, and modifier text showing incorrectly.

### 0.8.0
- **Full deck**, with five kinds of Modifier cards.
- Artwork for the Magic cards.
- Sharper card images.

### 0.7.0
- Leaders and objectives have their own abilities, with their texts.
- Artwork for the Items.

### 0.6.0
- **Second way to win**: collect all six classes.
- **Objective deck**: a new objective appears when one is defeated, and each has a requirement.
- Turns now pass to the next player.
- **Artwork** for Heroes, leaders and objectives.

### 0.5.0
- **Playable with the mouse**: draw, play, use abilities and try objectives from the board.
- Dice rolls and challenges have their own screens.

### 0.4.0
- The rules and the interface became one game.
- **All 18 Heroes**, 11 Items, 8 objectives and 6 leaders.

### 0.3.0
- Hero, Item and Magic cards can be played, starting with BF Sword and Final Spark.
- **First way to win**: defeat 3 objectives.

### 0.2.0
- **First playable version**, in the text console: draw a card, play a card or try an objective.

### 0.1.0
- First look at the board, with player areas, cards and objectives.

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
