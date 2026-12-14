package chiaroscuro.model.fight;

public class Enemy extends Fighter {

    private final Intent[] moves;

    public Enemy(String name, int maxHp, Intent[] moves) {
        super(name, maxHp);
        this.moves = moves;
    }

    public Intent getIntent(int turn) {
        return moves[(turn - 1) % moves.length];
    }

    public void act(Fight fight, int turn) {
        Intent intent = getIntent(turn);
        switch (intent.getKind()) {
            case Intent.ATTACK:
                fight.hitHero(intent.getAmount());
                break;
            case Intent.GUARD:
                addBlock(intent.getAmount());
                break;
            case Intent.SNUFF:
                fight.getFlame().burn(intent.getAmount());
                break;
        }
    }
}
