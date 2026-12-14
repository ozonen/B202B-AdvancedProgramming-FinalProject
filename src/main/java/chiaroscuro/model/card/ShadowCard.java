package chiaroscuro.model.card;

import chiaroscuro.model.flame.FlameMeter;

public class ShadowCard extends AttackCard {

    public ShadowCard(String name, int cost, int power, int flame) {
        super(name, cost, power, flame);
    }

    @Override
    public int costIn(int light) {
        if (light == FlameMeter.PITCH_BLACK) {
            return 0;
        }
        if (light == FlameMeter.DIM) {
            return Math.max(0, getCost() - 1);
        }
        return getCost();
    }

    @Override
    public int damageIn(int light) {
        if (light == FlameMeter.PITCH_BLACK) {
            return getPower() * 3 / 2;
        }
        return getPower();
    }

    @Override
    public String getKind() {
        return "shadow";
    }
}
