package theforgotten.model.fight;

public class Intent {

    public static final String ATTACK = "attack";
    public static final String GUARD = "guard";
    public static final String RAGE = "rage";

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

    public String describe(int strength) {
        switch (kind) {
            case ATTACK:
                return "attack " + (amount + strength);
            case RAGE:
                return "rage +" + amount;
            default:
                return kind + " " + amount;
        }
    }
}
