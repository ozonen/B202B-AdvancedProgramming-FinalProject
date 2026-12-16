package chiaroscuro.model.card;

import chiaroscuro.model.fight.Fight;

public class BlockCard extends Card {

    public BlockCard(String name, int cost, int power, int extra) {
        super(name, cost, power, extra);
    }

    @Override
    public void play(Fight fight) {
        fight.getHero().addBlock(getPower());
    }

    @Override
    public String describe() {
        return "gain " + getPower() + " block";
    }

    @Override
    public String getKind() {
        return "block";
    }
}
