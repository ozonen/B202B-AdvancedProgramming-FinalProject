package theforgotten.model.fight;

public abstract class Hero extends Fighter {

    public Hero(String name, int maxHp) {
        super(name, maxHp);
    }

    public int getManaPerTurn() {
        return Fight.MANA_PER_TURN;
    }

    public int getCardsPerTurn() {
        return Fight.HAND_SIZE;
    }

    public int getBlockPerTurn() {
        return 0;
    }

    public abstract String getAbilityText();
}
