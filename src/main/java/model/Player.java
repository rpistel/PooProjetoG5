package model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Player extends Combatant {
    private final List<Card> hand;

    /** Cria um jogador com a mão vazia */
    public Player(int lifeMax) {
        super(lifeMax);
        this.hand = new ArrayList<>();
    }

    //Cartas na mão do jogador.
    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /** Acrescenta uma carta à mão.*/
    public void addCard(Card card) {
        hand.add(Objects.requireNonNull(card, "A carta não pode ser nula"));
    }

    /** Retira uma carta da mão */
    public boolean removeCard(Card card) {
        return hand.remove(card);
    }

    @Override
    public String getName() {
        return "Jogador";
    }

    @Override
    public String describeStatus() {
        return "Jogador: " + getLife() + " / " + getLifeMax() + " de vida · "
                + hand.size() + " cartas na mão";
    }

    @Override
    public String describeHit(int damage) {
        return "Perdeste " + damage + " de vida.";
    }
}
