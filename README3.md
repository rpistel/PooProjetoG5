                            @startuml combo-shift-service
skinparam classAttributeIconSize 0
hide empty members

class GameEngine {
+startRound()
+playCard(card: Card)
+discardCard(card: Card)
+attack()
+bossAttack()
+checkEnd()
}
class DeckService {
+createDeck(): List<Card>
+draw(n: int): List<Card>
+refillTable(state: GameState)
+recycleDiscard(state: GameState)
}
class DiceService {
+roll(): int
}
class CombatService {
+validateAttack(cards: List<Card>)
+calculateDamage(cards: List<Card>, boss: Boss, diff: Difficulty): int
}
class ScoreService {
+calculate(state: GameState): int
+readHighScore(): int
+saveHighScore(points: int)
}
class GameState <<model>>
class Card <<model>>
class Boss <<model>>
class ComboRule <<model>>
class Difficulty <<model>>
class Score <<model>>
class InvalidMoveException <<exception>>

GameEngine --> DeckService
GameEngine --> DiceService
GameEngine --> CombatService
GameEngine --> ScoreService
GameEngine --> GameState
DeckService ..> GameState
DeckService ..> Card
CombatService ..> Card
CombatService ..> Boss
CombatService ..> ComboRule
CombatService ..> Difficulty
ScoreService ..> Score
ScoreService ..> GameState
GameEngine ..> InvalidMoveException : lança
CombatService ..> InvalidMoveException : lança
@enduml