# Combo Shift

Combo Shift is a turn-based elemental card battle game implemented in Java 21.
The player builds elemental combos and fights a boss that changes its element
after each round.

## Run

Compile and launch from the repository root:

```powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
javac -encoding UTF-8 -d target/classes (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName
java -cp target/classes org.example.Main
```

Or compile with Maven and launch the main class from `target/classes`.

## Rules

- Choose Easy, Medium, or Hard difficulty.
- Each round gives the player three actions and a hand of up to five cards.
- Play up to three cards into a combo. Cards must share an element or follow
  the elemental cycle in order.
- Attack with a valid combo, or end the round without attacking. Both options
  end the round and trigger the boss's retaliation if it is still alive.
- Discarding a card uses an action and draws a replacement.
- Elemental advantages and combo size increase attack damage. Dice add
  randomness to attacks.
- Defeating the boss or losing all player health ends the game. The score and
  high score are saved in `highscore.txt`.

The source is organized under `src/main/java`: `model` contains game data,
`service` contains game rules, and `org.example.Main` provides the console UI.
