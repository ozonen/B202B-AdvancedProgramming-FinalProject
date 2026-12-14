package chiaroscuro.model.fight;

public class Character1 extends Hero {

    private static final int BONUS_BLOCK = 2;

    public Character1() {
        super("character1", 62, 10, "Flame goes up:\ngain " + BONUS_BLOCK + " Block.");
    }

    @Override
    public void useAbility(Fight fight, int oldFlame, int newFlame) {
        if (newFlame > oldFlame) {
            addBlock(BONUS_BLOCK);
        }
    }
}
