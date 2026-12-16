package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public class AttackCard extends Card {

    public AttackCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.hitEnemy(getPower());
    }

    @Override
    public String describe() {
        return "deal " + getPower() + " damage";
    }

    @Override
    public String getKind() {
        return "attack";
    }
}
