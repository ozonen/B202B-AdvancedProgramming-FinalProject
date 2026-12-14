package chiaroscuro.model.card;

import chiaroscuro.model.fight.Fight;

public class GuardCard extends Card {

    public GuardCard(String name, int cost, int power, int flame) {
        super(name, cost, power, flame);
    }

    @Override
    protected void use(Fight fight) {
        fight.getHero().addBlock(getPower());
    }

    @Override
    public String describe(int light) {
        return getPower() + " block";
    }

    @Override
    public String getKind() {
        return "guard";
    }
}
