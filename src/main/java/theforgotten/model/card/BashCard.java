package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public class BashCard extends Card {

    public BashCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.hitEnemy(fight.getHero().getBlock() + getPower());
    }

    @Override
    public String describe() {
        if (getPower() > 0) {
            return "damage = your\nblock + " + getPower();
        }
        return "deal damage equal\nto your block";
    }

    @Override
    public String getKind() {
        return "bash";
    }
}
