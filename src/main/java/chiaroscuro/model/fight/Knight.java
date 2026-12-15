package chiaroscuro.model.fight;

public class Knight extends Hero {

    private static final int BONUS_BLOCK = 2;

    public Knight() {
        super("Knight", 62, 10, "Flame goes up:\ngain " + BONUS_BLOCK + " Block.");
    }

    @Override
    public void useAbility(Fight fight, int oldFlame, int newFlame) {
        if (newFlame > oldFlame) {
            addBlock(BONUS_BLOCK);
        }
    }
}
