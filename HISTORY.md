# Change history

What was built, in order, with the commits behind each version. The player-facing version is under **Patch notes** in the [README](README.md#patch-notes).

Versions follow [Semantic Versioning](https://semver.org). They were assigned afterwards from the Git history. **1.0.0** is commit `7d73b1a`, the version submitted for the course. Before that, versions are 0.x.x.

When releasing a new version, update `version` in `build.gradle`, the patch notes and this file together.

## 0.x.x: course development

### 0.1.0 · `3153b52`
- JavaFX board with four player areas, card views, objectives and a menu. No rules yet.

### 0.2.0 · `519970e` to `24dc649`
- Console version of the rules in `GameEngine`: four players, action points, draw, play a card, try an objective.

### 0.3.0 · `27ddf98` to `2ca7d22`
- `HeroCard`, `ItemCard`, `MagicCard`, `ModifierCard` and `ChallengeCard` base classes; `playCard()` redesigned.
- First real cards: BF Sword and Final Spark. First objectives: Baron Nashor and Elder Dragon. Win by defeating 3 objectives.

### 0.4.0 · `e4fc3d4` to `0a8b936`
- Rules and interface in one project. 18 Heroes, 11 Items, 8 objectives and 6 leaders added as classes.
- Card images linked to the cards.

### 0.5.0 · `b504b08` to `f8969f6`
- Menu buttons connected to the engine. `DiceView`, `ChallengeView` and `ModifierView` added.

### 0.6.0 · `ce7d7bd` to `6efa354`
- Turn passing and `isWinning()`, then winning with all classes. `ObjectiveDeck` and objective requirements.
- Images for Heroes, leaders and objectives, and Shaco's ability.

### 0.7.0 · `bcd1ba4` to `ecdbae5`
- Leader abilities, objective prizes and punishments, and their texts. Item images.

### 0.8.0 · `9c1f6e7` to `c0e7f54`
- `Launcher` for the packaged game. Deck setup in `GameSetup`, five Modifier cards, Magic card images.
- `ImageCache` loads each image once at full quality.

### 0.9.0 · `1274830` to `18d647d`
- Styled victory window, gold borders, objective visuals, four-player setup without test data.
- Challenge and modifier text fixes. PlantUML diagrams and Javadoc comments.

## 1.x.x: course submission

### 1.0.0 · `29c5588` to `7d73b1a`
- Sound for clicks, card hover and dice. Generated Javadoc in `docs`. **Submitted.**

### 1.0.1 · `57dc25a`
- Objectives accept a maximum roll of 20 instead of 12. `Objective.setMaxTargetRoll` still capped the value at 12, so the fix only took full effect in 2.0.0.

## 2.x.x: after the course

Built by [@stickmantkd](https://github.com/stickmantkd) using Claude Code.

### 2.0.0 · `bf73974`
- **Major version** because the interface was replaced and the rules got a new way to talk to it: the `GameInteraction` interface, implemented by `JavaFxInteraction` and `HeadlessInteraction`. The rules no longer open windows.
- Interface rebuilt: `BoardView`, `Sidebar`, `Overlay`, `Dialogs`, `DiceOverlay`, start and victory screens, and one stylesheet, `theme.css`.
- Sound effects and music synthesized by `tools/make_sounds.py`. `Settings` remembers volume and mute.
- Rule fixes: restart clears every deck; full party keeps the card; objective rolls have no upper limit; the roll bonus counts once in challenges; bonuses end with the turn; Magic and Challenge cards are discarded; the discard pile refills the deck; destroyed Heroes drop their Item; Olaf, Shaco, Talon, Zoe and Rift Herald.
- Memory: board redraws leaked every old player area. After 2,300 redraws, memory went from 725 MB to 54 MB. Artwork reduced from 23 MB to 14 MB.
- Three image names had the wrong letter case and were missing in the packaged game.
- Tests: rules, card effects, 200 random full games, and random play in the real window (`guiTest`).
- IDE files and bundled jars are no longer tracked. README added.

### 2.1.0 · `c2aa08e`
- `ClassIcon`: one shape and one color per class. `Objective.getRequiredClass()`, tested against what each objective accepts.

### 2.2.0 · `7891e5b`
- Three objective slots under every leader.

### 2.3.0 · `2933e4c`
- `GameEngine.reStartGame(int)` for 2 to 6 players, with a compact opponent panel from five players. Caitlyn, Olaf, Veigar and Volibear can target yourself.

### 2.4.0 · `8711357`
- `chooseModifier` asks the whole table instead of each player, and returns a `ModifierPlay`. `ModifierDialog` lists every player, so it doesn't reveal who holds a card.

### 2.5.0 · `ed183fb`
- `Targeting` picks Heroes on the board. `ActionCard.whyUnplayable()` gives the reason a card can't be played.

### 2.6.0 · `7ea70cd`
- Pause menu. Leaving a game is confirmed first.

### 2.7.0 · `34741be`
- `GameLog` keeps messages per turn and builds the recap. `RichText` emphasizes player names.

### 2.8.0 · `f8c7bf6`
- `Rulebook`, a shorter quick guide, and all card texts rewritten. *Destroy* means any Hero, unlike the *Here to Slay* rulebook, where it means another player's.

### 2.9.0 · `2d46e84`
- `CardMotion` moves cards between redraws.

### 2.10.0 · `754aee0`
- 14 px minimum text size, the Large text setting, and focus rings for keyboard use only.

### 2.10.1 · `1168d2c`
- `RichText` no longer highlights "discard pile", and now highlights "sacrificed". README, screenshots and Javadoc updated.

### 2.11.0 · `6b00b09`
- `GameEngine.endTurn()`, with a confirmation.

### 2.12.0 · `d758d46`
- `GameEngine.drawNewHand()`: 3 action points for 5 new cards.

### 2.12.1 · `4b4ca7e`
- Rulebook wording: a new hand costs 3 action points, not always a whole turn.

### 2.13.0 · `351a651`
- New package `nongui.seat`. `GameView` is a copy of what one player may know, `Action` and `Choice` describe decisions, `SeatController` answers them, and `SeatInteraction` sends each one to the right seat.
- Every question from the rules has a `Purpose`, so a bot can tell stealing a Hero from destroying one.
- `BotRunner` plays bot turns on screen, and whole games without a screen.
- `BoardView.viewer()` keeps the board on a person's side during bot turns.
- Free plays are only offered when `whyUnplayable()` allows them.
