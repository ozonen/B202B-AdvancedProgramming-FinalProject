package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public class FortifyCard extends Card {

    public FortifyCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.getHero().addBlock(fight.getHero().getBlock() + getPower());
    }

    @Override
    public String describe() {
        if (getPower() > 0) {
            return "double block\n+ " + getPower();
        }
        return "double your block";
    }

    @Override
    public String getKind() {
        return "fortify";
    }
}
