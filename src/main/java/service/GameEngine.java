package service;

import model.GameState;

public class GameEngine {

    private final GameState state;
    private final DeckService deckService;
    private final DiceService diceService;
    private final CombatService combatService;
    private final ScoreService scoreService;

    private int actionPoints;

    /**
     * @param state         estado da partida
     * @param deckService   serviço do baralho
     * @param diceService   serviço do dado
     * @param combatService serviço de combate
     * @param scoreService  serviço de pontuação
     */
    public GameEngine(GameState state, DeckService deckService, DiceService diceService,
                      CombatService combatService, ScoreService scoreService) {
        this.state = state;
        this.deckService = deckService;
        this.diceService = diceService;
        this.combatService = combatService;
        this.scoreService = scoreService;
    }
}
