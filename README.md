# Rise of Runeterra

A card game for two to six players, people or bots, on one computer, built with Java and JavaFX. The rules follow the board game *Here to Slay*, with a League of Legends theme.

## Contents

- [How to play](#how-to-play)
- [Run it](#run-it)
- [How the code is organized](#how-the-code-is-organized)
- [Write a bot](BOTS.md)
- [Tests](#tests)
- [Sound](#sound)
- [Team](#team)
- [Credits](#credits)
- [Patch notes](#patch-notes)

![Game board](screenshots/board.png)

## How to play

This is the quick version. The [Rulebook](RULEBOOK.md) has the detailed rules, advice and unclear cases.

**Win** by defeating 3 objectives, or by finishing a party with all six classes: your leader and 5 Heroes.

**On your turn**, spend 3 action points (AP):

| Action | Cost |
|---|---|
| Draw a card | 1 AP |
| Play a Hero, Item or Magic card | 1 AP |
| Use a Hero's ability | 1 AP |
| Attack an objective | 2 AP |
| Discard your hand and draw 5 new cards | 3 AP |

- **Click a card** to see what it does and use it. Faded cards can't be played right now.
- **Roll two dice** and reach the number in the card's corner, such as `8+`. Anyone may change a roll with a Modifier card.
- **Watch out:** other players can challenge the Heroes you play.
- **Pass the screen** when your turn ends. Hands stay hidden from the other players.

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
| `nongui.seat` | What each player may see, and who answers their decisions |
| `nongui.bot` | The bots |
| `gui` | JavaFX screens, board, dialogs, settings and sound |

The rules never open a window. When they need a decision or have something to show, they call the [`GameInteraction`](src/main/java/nongui/gamelogic/GameInteraction.java) interface:

- `JavaFxInteraction` asks the players on the game board.
- `HeadlessInteraction` answers automatically, so tests can play without a screen.
- `SeatInteraction` sends each decision to the right player: people are asked on the screen, and bots through their `SeatController`.

The rules still use JavaFX's observable lists, so the board can follow changes to hands and decks.

## Tests

The rule tests cover turns, challenges, objectives, card effects, and what a bot is allowed to see. One of them plays 200 full games with random choices and checks after every action that no card has been lost or copied. A separate test presses random buttons and cards in the real window.

## Sound

The dice, click and hover sounds come from the course version. All other effects and the music are synthesized by [`tools/make_sounds.py`](tools/make_sounds.py). Volume, mute, large text and a setting to skip animations are under Settings.

## Team

[@stickmantkd](https://github.com/stickmantkd), [@ZuBoDoggo](https://github.com/ZuBoDoggo), [@Sira-exe](https://github.com/Sira-exe) and [@TsukiTaggy](https://github.com/TsukiTaggy) made the original course version together.

## Credits

- **League of Legends** characters, names and artwork belong to Riot Games.
- **Here to Slay**, the board game the rules are based on, belongs to Unstable Games.

This is an unofficial student project. It is not endorsed by Riot Games or Unstable Games, and it is not for commercial use.

The game was originally developed as a group project for a university course and completed in March 2026. Parts of the code were written with help from Google Gemini and Claude Code.

## Patch notes

Newest first. **1.0.0** is the version submitted for the course. The full developer change log is in [HISTORY.md](HISTORY.md).

Versions follow [Semantic Versioning](https://semver.org): the first number changes when the game is rebuilt, the second when something is added, and the third for fixes.

### 2.13.0
- **Bots can play**: choose a person or a bot for every player on the start screen. For now there is one simple example bot.
- Playing alone against bots, you keep your side of the table and don't have to pass the screen.
- You can write your own bot. See [BOTS.md](BOTS.md).
- Fixed free plays from Murk Wolf, Zoe and Ezreal being offered for cards that couldn't be played.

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
