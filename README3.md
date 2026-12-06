# Diagrama de classes: service, controller e exception


@startuml combo-shift-services
skinparam classAttributeIconSize 0
hide empty members

class GameEngine {
+startGame()
+rollDice(): int
+discardCards(cards: List<Card>)
+playCombo(cards: List<Card>): int
+endRound()
+checkEnd(): boolean
+isGameOver(): boolean
}
class DeckService {
+createDeck(): List<Card>
+draw(n: int, state: GameState): List<Card>
+recycleDiscard(state: GameState)
}
class DiceService {
+roll(): int
}
class CombatService {
+validateAttack(cards: List<Card>)
+findCombo(cards: List<Card>): Optional<ComboRule>
+calculateDamage(cards, boss, difficulty): int
}
class ScoreService {
+calculate(state: GameState): int
+readHighScore(): int
+saveHighScore(points: int): boolean
+updateHighScore(points: int): boolean
}
class InvalidMoveException

class ScreenManager {
+showMenu()
+showBattle(difficulty: Difficulty)
+showResult(state: GameState)
}
class MenuController
class BattleController
class ResultController

GameEngine --> GameState
GameEngine --> DeckService
GameEngine --> DiceService
GameEngine --> CombatService
GameEngine --> ScoreService
GameEngine ..> InvalidMoveException : lança
CombatService ..> InvalidMoveException : lança
BattleController --> GameEngine
BattleController ..> InvalidMoveException : apanha
MenuController --> ScreenManager
BattleController --> ScreenManager
ResultController --> ScreenManager
ScreenManager ..> MenuController
ScreenManager ..> BattleController
ScreenManager ..> ResultController
@enduml

