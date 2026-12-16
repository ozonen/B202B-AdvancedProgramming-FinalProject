package theforgotten.model.fight;

public class Knight extends Hero {

    private static final int PLATE_ARMOUR = 3;

    public Knight() {
        super("Knight", 66);
    }

    @Override
    public int getBlockPerTurn() {
        return PLATE_ARMOUR;
    }

    @Override
    public String getAbilityText() {
        return "Plate Armour: start every turn with " + PLATE_ARMOUR + " block.";
    }
}
