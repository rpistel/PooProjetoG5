package model;

import java.util.ArrayList;
import java.util.List;

public class Player extends Combatant {
    private List<Card> mao;

    public Player(int vidaMax) {
        super(vidaMax);
        this.mao = new ArrayList<>();
    }

    public List<Card> getMao() { return mao; }

}

