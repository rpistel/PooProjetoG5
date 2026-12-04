# Combo Shift

Combo Shift is a turn-based elemental card battle game built with Java 21 and
JavaFX. Choose a difficulty, use the result of a six-sided die to decide how
many cards to discard or combine, and defeat the boss before your health runs
out.

## Features

- JavaFX title screen, difficulty selection, and compact battle screen.
- Color-coded cards: Water (blue), Fire (red), Grass (green), Rock (brown),
  Air (light blue), and Thunder (yellow).
- A corner guide showing the elemental advantage cycle and damage multipliers.
- Selectable cards, dice-based discard/combo limits, health bars, score, high
  score, battle log, and a restart button that returns to the title screen.
- Cards display their element and value; they do not have IDs.

## Run on Windows

Install a Java 21 JDK. From PowerShell in the project folder, run:

```powershell
.\run.bat
```

You can also double-click `run.bat`. On the first run, the Maven bootstrap
downloads Maven and the project downloads its JavaFX dependencies. An internet
connection is required for this setup; you do not need to install Maven
separately.

To build or launch directly from PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd javafx:run
```

Run these commands from the project root.

## How to play

1. Select **Start Game**, then choose Easy, Medium, or Hard.
2. The player starts with 100 health and six cards. At the start of each turn,
   roll one six-sided die.
3. Select cards and choose one action:
   - **Discard** 1 to the number rolled. Each discarded card is replaced.
   - **Play Combo** with 1 to the number rolled. The played cards are replaced
     after the attack.
4. If the boss is still alive, it retaliates and changes to the next element
   in the cycle.
5. Defeat the boss to win. The game ends if the player or boss runs out of
   health.

The hand has six cards, so a roll of 6 permits selecting the entire hand.
Combos may contain different elements.

### Element advantages

The cycle is:

**Water > Fire > Grass > Rock > Air > Thunder > Water**

An element deals **1.5x** damage against the element it beats and **0.5x**
against the element that beats it. Otherwise, its damage multiplier is **1.0x**.
In a mixed combo, these multipliers are applied to each card individually.

### Combo damage

Card values are multiplied by their elemental effectiveness and added together.
The combo-size multiplier is then applied:

- Same-element combo: `1 + 0.25 × (number of cards - 1)`.
- Mixed-element combo: `1 + 0.15 × (number of cards - 1)`.
- A one-card combo has no additional combo-size bonus.

Finally, the selected difficulty's damage multiplier is applied. Easy boosts
player damage by 1.25x, Medium uses 1.0x, and Hard uses 0.8x.

### Difficulty

| Difficulty | Boss health | Player damage multiplier | Boss retaliation |
|---|---:|---:|---:|
| Easy | 70 | 1.25x | 16 |
| Medium | 100 | 1.0x | 16 |
| Hard | 140 | 0.8x | 22 |

The boss starts as Water. The **Restart game** button returns to the title
screen, where a new difficulty can be selected. The **Quit** button is on the
title screen; the game window can also be closed normally.

## Score and high score

Attacks add ten points per damage dealt. The final score adds the player's
remaining health, a 500-point boss-defeat bonus, and a turn bonus of
`max(0, 100 - 5 × turn number)`. A new best score is saved in `highscore.txt`
in the project folder.

## Object model and architecture

The game is organized into model, service, UI, and exception packages:

- **`model`** contains the game state and domain objects:
  - `Combatant` is the base class for `Player` and `Boss`.
  - `Card` stores an element and value.
  - `Element` defines the advantage cycle and damage effectiveness.
  - `GameState` holds the player, boss, deck, discard pile, difficulty, score,
    turn, and phase.
  - `Difficulty`, `Phase`, `Score`, and `ComboRule` represent game settings and
    combat state.
- **`service`** contains game logic:
  - `GameEngine` coordinates turns, card actions, retaliation, and game end.
  - `DeckService` creates, draws, and recycles cards.
  - `DiceService` rolls the die.
  - `CombatService` validates combos and calculates damage.
  - `ScoreService` calculates scores and reads/writes the high score.
- **`org.example.Main`** builds the JavaFX screens and connects player input to
  the game engine.
- **`exception.InvalidMoveException`** reports invalid player actions.

The PlantUML class diagrams are in [README2.md](./README2.md) (model) and
[README3.md](./README3.md) (services).

## Project structure

```text
src/main/java/
  exception/       Invalid move exception
  model/           Game state, cards, elements, player, boss, and scoring data
  org/example/     JavaFX application and screens
  service/         Game, deck, dice, combat, and score services
.mvn/wrapper/      Maven bootstrap configuration
run.bat            Windows launcher
mvnw.cmd           Maven bootstrap/launcher
highscore.txt      Saved best score
```
