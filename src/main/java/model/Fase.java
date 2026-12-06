package model;

public enum Fase {
    /** O jogador ainda tem de lançar o dado para obter os pontos de ação. */
    WAITING_FOR_ROLL,
    /** O dado foi lançado e o jogador pode jogar ou descartar cartas. */
    PLAYER_CHOICE,
    /** A partida terminou (vitória ou derrota). */
    GAME_OVER
}
