package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public class DrainCard extends Card {

    public DrainCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.hitEnemy(getPower());
        fight.getHero().heal(getExtra());
    }

    @Override
    public String describe() {
        if (getPower() == 0) {
            return "heal " + getExtra() + " hp";
        }
        return "deal " + getPower() + " damage\nheal " + getExtra() + " hp";
    }

    @Override
    public String getKind() {
        return "drain";
    }
}
