package chiaroscuro.model.fight;

import chiaroscuro.model.flame.FlameMeter;

public class Character3 extends Hero {

    public Character3() {
        super("character3", 56, 7, "Light level changes:\ngain 1 energy.");
    }

    @Override
    public void useAbility(Fight fight, int oldFlame, int newFlame) {
        if (FlameMeter.lightOf(newFlame) != FlameMeter.lightOf(oldFlame)) {
            fight.gainEnergy(1);
        }
    }
}
