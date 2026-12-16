package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public class ManaCard extends Card {

    public ManaCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.gainMana(getPower());
    }

    @Override
    public String describe() {
        return "gain " + getPower() + " mana";
    }

    @Override
    public String getKind() {
        return "mana";
    }
}
