package chiaroscuro.model.fight;

public abstract class Hero extends Fighter {

    private final int startingFlame;
    private final String abilityText;

    public Hero(String name, int maxHp, int startingFlame, String abilityText) {
        super(name, maxHp);
        this.startingFlame = startingFlame;
        this.abilityText = abilityText;
    }

    public abstract void useAbility(Fight fight, int oldFlame, int newFlame);

    public int getStartingFlame() {
        return startingFlame;
    }

    public String getAbilityText() {
        return abilityText;
    }
}
