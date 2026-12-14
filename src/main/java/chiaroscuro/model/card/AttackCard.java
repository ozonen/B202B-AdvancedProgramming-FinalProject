package chiaroscuro.model.card;

import chiaroscuro.model.fight.Fight;

public class AttackCard extends Card {

    public AttackCard(String name, int cost, int power, int flame) {
        super(name, cost, power, flame);
    }

    public int damageIn(int light) {
        return getPower();
    }

    @Override
    protected void use(Fight fight) {
        fight.hitEnemy(damageIn(fight.getLight()));
    }

    @Override
    public String describe(int light) {
        return damageIn(light) + " damage";
    }

    @Override
    public String getKind() {
        return "attack";
    }
}
