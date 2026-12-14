package chiaroscuro.model.card;

import chiaroscuro.model.fight.Fight;

public abstract class Card {

    private final String name;
    private final int cost;
    private final int power;
    private final int flame;

    public Card(String name, int cost, int power, int flame) {
        this.name = name;
        this.cost = cost;
        this.power = power;
        this.flame = flame;
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public int getPower() {
        return power;
    }

    public int costIn(int light) {
        return cost;
    }

    public void play(Fight fight) {
        use(fight);
        if (flame > 0) {
            fight.getFlame().feed(flame);
        }
        if (flame < 0) {
            fight.getFlame().burn(-flame);
        }
    }

    public String flameText() {
        if (flame > 0) {
            return "+" + flame + " flame";
        }
        if (flame < 0) {
            return flame + " flame";
        }
        return "";
    }

    protected abstract void use(Fight fight);

    public abstract String describe(int light);

    public abstract String getKind();

    @Override
    public String toString() {
        return name + " (" + getKind() + ", cost " + cost + ")";
    }
}
