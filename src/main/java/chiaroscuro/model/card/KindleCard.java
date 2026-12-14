package chiaroscuro.model.card;

import chiaroscuro.model.fight.Fight;

public class KindleCard extends Card {

    public KindleCard(String name, int cost, int power, int flame) {
        super(name, cost, power, flame);
    }

    @Override
    protected void use(Fight fight) {
        fight.getFlame().feed(getPower());
    }

    @Override
    public String describe(int light) {
        return "+" + getPower() + " flame";
    }

    @Override
    public String getKind() {
        return "kindle";
    }
}
