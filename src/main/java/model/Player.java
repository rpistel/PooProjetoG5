package model;

import java.util.ArrayList;
import java.util.List;

public class Player extends Combatant {
    private List<Card> hand;

    public Player(int lifeMax) {
        super(lifeMax);
        this.hand = new ArrayList<>();
    }

    public List<Card> getHand() { return hand; }

}

