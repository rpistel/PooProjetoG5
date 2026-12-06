# Diagrama de classes: model

@startuml combo-shift-model
skinparam classAttributeIconSize 0
hide empty members

abstract class Combatant {
  -life: int
  -lifeMax: int
  +takeDamage(damage: int)
  +isAlive(): boolean
  {abstract} +getName(): String
  {abstract} +describeStatus(): String
  {abstract} +describeHit(damage: int): String
}
class Player {
  -hand: List<Card>
  +addCard(card: Card)
  +removeCard(card: Card): boolean
}
class Boss {
  -element: Element
  -damage: int
  +changeElement()
}
abstract class Card {
  -element: Element
  -value: int
  {abstract} +baseDamage(): int
}
class AttackCard {
  +baseDamage(): int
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
  NORMAL
  HARD
  +getBossLife(): int
  +getMultiplier(): double
  +getBossDamage(): int
  +getScoreFactor(): double
}
enum Fase {
  WAITING_FOR_ROLL
  PLAYER_CHOICE
  GAME_OVER
}
class ComboRule {
  -name: String
  -multiplier: double
  +matches(cards: List<Card>): boolean
}
class Score {
  -totalDamage: int
  +addDamage(damage: int)
}
class GameState {
  -deck: List<Card>
  -discard: List<Card>
  -turn: int
  -fase: Fase
  -roll: int
  -actionPoints: int
}

Combatant <|-- Player
Combatant <|-- Boss
Card <|-- AttackCard
GameState *-- Player
GameState *-- Boss
GameState *-- Score
GameState *-- Card
GameState --> Difficulty
GameState --> Fase
Player o-- Card
Card --> Element
Boss --> Element
ComboRule --> Card
@enduml

