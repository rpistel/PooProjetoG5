@startuml combo-shift-model
skinparam classAttributeIconSize 0
hide empty members

abstract class Combatant {
-life: int
-lifeMax: int
+takeDamage(damage: int)
+isAlive(): boolean
}
class Player {
-hand: List<Card>
}
class Boss {
-element: Element
-damage: int
+changeElement()
}
class Card {
-element: Element
-value: int
}
enum Element {
WATER
FIRE
GRASS
ROCK
AIR
THUNDER
+beats(other: Element): boolean
+damageMultiplierAgainst(other: Element): double
+next(): Element
}
enum Difficulty {
EASY
MEDIUM
HARD
+getBossLife(): int
+getMultiplier(): double
}
enum Phase {
PLAYER_CHOICE
WAITING_FOR_ROLL
GAME_OVER
}
class ComboRule {
-name: String
-multiplier: double
}
class Score {
-points: int
+add(points: int)
}
class GameState {
-deck: List<Card>
-discard: List<Card>
-turn: int
-phase: Phase
}

Combatant <|-- Player
Combatant <|-- Boss
GameState *-- Player
GameState *-- Boss
GameState *-- Score
GameState *-- Card
GameState --> Difficulty
GameState --> Phase
Player o-- Card
Card --> Element
Boss --> Element
ComboRule --> Element
@enduml
