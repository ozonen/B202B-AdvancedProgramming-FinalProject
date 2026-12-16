package theforgotten.model.fight;

public class Sorcerer extends Hero {

    public Sorcerer() {
        super("Sorcerer", 62);
    }

    @Override
    public int getManaPerTurn() {
        return Fight.MANA_PER_TURN + 1;
    }

    @Override
    public String getAbilityText() {
        return "Arcane Font: 1 extra mana every turn.";
    }
}
