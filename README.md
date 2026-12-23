# Rise of Runeterra

A four-player card game for one computer, built with Java and JavaFX as a course project by a team of four. Players take turns drawing cards, playing heroes, items and magic, and rolling dice to defeat objectives.

![Game board and dice roll](screenshot.jpg)

## How to win

Be the first player to do one of these:

- Defeat **three objectives**, such as Baron Nashor or Elder Dragon.
- Build a party of **five heroes with five different classes**, none matching your leader's class.

Each player starts with three action points per turn.

## Run it

You need JDK 24.

```
./gradlew run
```

On Windows, use `gradlew.bat run`.

## Project structure

| Path | What it holds |
| --- | --- |
| `src/main/java/gui` | JavaFX board, card, deck and dice views |
| `src/main/java` (game packages) | Game engine, players, cards, leaders and objectives |
| `src/main/resources/UML` | Class diagrams |
| `docs` | Generated Javadoc |

## Team

[@stickmantkd](https://github.com/stickmantkd), [@ZuBoDoggo](https://github.com/ZuBoDoggo), [@Sira-exe](https://github.com/Sira-exe) and [@TsukiTaggy](https://github.com/TsukiTaggy)

## Credits

The rules are based on the card game *Here to Slay*. Characters and artwork belong to Riot Games. This is a non-commercial student project and is not endorsed by Riot Games.
