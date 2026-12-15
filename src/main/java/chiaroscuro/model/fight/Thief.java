package chiaroscuro.model.fight;

import chiaroscuro.model.flame.FlameMeter;

public class Thief extends Hero {

    public Thief() {
        super("Thief", 70, 4, "Light level goes down:\ndraw 1 card.");
    }

    @Override
    public void useAbility(Fight fight, int oldFlame, int newFlame) {
        if (FlameMeter.lightOf(newFlame) < FlameMeter.lightOf(oldFlame)) {
            fight.drawCards(1);
        }
    }
}
