package chiaroscuro.model.fight;

import chiaroscuro.model.flame.FlameMeter;

public class Intent {

    public static final String ATTACK = "attack";
    public static final String GUARD = "guard";
    public static final String SNUFF = "snuff";

    private final String kind;
    private final int amount;

    public Intent(String kind, int amount) {
        this.kind = kind;
        this.amount = amount;
    }

    public String getKind() {
        return kind;
    }

    public int getAmount() {
        return amount;
    }

    public String describe(int light) {
        if (light == FlameMeter.BRIGHT) {
            return kind + " " + amount;
        }
        if (light == FlameMeter.DIM) {
            return kind;
        }
        return "?";
    }
}
