package theforgotten.model.fight;

public class Thief extends Hero {

    public Thief() {
        super("Thief", 60);
    }

    @Override
    public int getCardsPerTurn() {
        return Fight.HAND_SIZE + 1;
    }

    @Override
    public String getAbilityText() {
        return "Quick Hands: draw 1 extra card every turn.";
    }
}
