package theforgotten.model.fight;

public class Enemy extends Fighter {

    private final Intent[] moves;
    private int strength;

    public Enemy(String name, int maxHp, Intent[] moves) {
        super(name, maxHp);
        this.moves = moves;
    }

    public Intent getIntent(int turn) {
        return moves[(turn - 1) % moves.length];
    }

    public String describeIntent(int turn) {
        return getIntent(turn).describe(strength);
    }

    public void act(Fight fight, int turn) {
        Intent intent = getIntent(turn);
        switch (intent.getKind()) {
            case Intent.ATTACK:
                fight.hitHero(intent.getAmount() + strength);
                break;
            case Intent.GUARD:
                addBlock(intent.getAmount());
                break;
            case Intent.RAGE:
                strength += intent.getAmount();
                break;
        }
    }

    public int getStrength() {
        return strength;
    }
}
