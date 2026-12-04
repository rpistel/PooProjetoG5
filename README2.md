@startuml combo-shift-model
skinparam classAttributeIconSize 0
hide empty members

abstract class Combatant {
-life: int
-lifeMax: int
+takeDamage(valor: int)
+itAlive(): boolean
}
class Player { -mao: List<Card> }
class Boss {
-elemento: Element
-damage: int
+changeElemento()
}
class Card {
-id: int
-elemento: Element
-valor: int
}
enum Element {
AGUA
FOGO
ERVA
PEDRA
AR
TROVAO
+vence(outro: Element): boolean
+seguinte(): Element
}
enum Difficulty {
FACIL
NORMAL
DIFICIL
+getVidaBoss(): int
+getMultiplicador(): double
}
enum Fase
class ComboRule {
-nome: String
-multiplicador: double
}
class Score {
-pontos: int
+somar(pontos: int)
}
class GameState {
-mesa: List<Card>
-baralho: List<Card>
-descarte: List<Card>
-ronda: int
-fase: Fase
}

Combatant <|-- Player
Combatant <|-- Boss
GameState *-- Player
GameState *-- Boss
GameState *-- Score
GameState *-- Card
GameState --> Difficulty
GameState --> Fase
Player o-- Card
Card --> Element
Boss --> Element
ComboRule --> Element
@enduml