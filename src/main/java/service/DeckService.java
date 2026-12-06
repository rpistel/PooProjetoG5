package service;

import model.AttackCard;
import model.Card;
import model.Element;
import model.GameState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Cria o baralho de 36 cartas (6 elementos x valores de 1 a 6), baralha, compra
 * cartas e reutiliza o descarte quando o baralho se esgota.
 */
public class DeckService {
    /** Número de cartas do baralho completo. */
    public static final int DECK_SIZE = Element.values().length * Card.MAX_VALUE;

    private final Random random;

    /** Cria o serviço com gerador aleatório próprio. */
    public DeckService() {
        this(new Random());
    }

    /** Cria o serviço com um gerador dado */
    public DeckService(Random random) {
        this.random = Objects.requireNonNull(random, "O gerador aleatório não pode ser nulo");
    }

    /** Cria um baralho completo e baralhado*/
    public List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();
        for (Element element : Element.values()) {
            for (int value = Card.MIN_VALUE; value <= Card.MAX_VALUE; value++) {
                deck.add(new AttackCard(element, value));
            }
        }
        Collections.shuffle(deck, random);
        return deck;
    }

    /**
     * Tira cartas do topo do baralho. Se não chegarem, o descarte é baralhado e
     * passa a ser o novo baralho.
     *
     * @param n     número de cartas a tirar (não negativo)
     * @param state estado do jogo com o baralho e o descarte
     * @return as cartas tiradas (menos de {@code n} só se não existirem cartas suficientes)
     * @throws IllegalArgumentException se {@code n} for negativo
     */
    public List<Card> draw(int n, GameState state) {
        Objects.requireNonNull(state, "O estado do jogo não pode ser nulo");
        if (n < 0) {
            throw new IllegalArgumentException("O número de cartas a tirar não pode ser negativo");
        }
        if (state.getDeck().size() < n) {
            recycleDiscard(state);
        }
        List<Card> drawn = new ArrayList<>();
        while (drawn.size() < n && !state.getDeck().isEmpty()) {
            drawn.add(state.getDeck().remove(state.getDeck().size() - 1));
        }
        return drawn;
    }

    /** Junta o descarte ao baralho e baralha tudo */
    public void recycleDiscard(GameState state) {
        Objects.requireNonNull(state, "O estado do jogo não pode ser nulo");
        if (state.getDiscard().isEmpty()) {
            return;
        }
        state.getDeck().addAll(state.getDiscard());
        state.getDiscard().clear();
        Collections.shuffle(state.getDeck(), random);
    }
}
