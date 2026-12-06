package model;

public class AttackCard extends Card {
    private static final int BASE = 5;
    private static final int PER_VALUE = 1;

    /**
     * Cria uma carta de ataque.
     *
     * @param element elemento da carta
     * @param value   valor da carta, de 1 a 6
     */
    public AttackCard(Element element, int value) {
        super(element, value);
    }

    @Override
    public int baseDamage() {
        return BASE + PER_VALUE * getValue();
    }
}
