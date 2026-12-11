package chiaroscuro.model.flame;

public enum LightLevel {
    PITCH_BLACK(0, 3, "pitch black"),
    DIM(4, 6, "dim"),
    BRIGHT(7, FlameMeter.MAX_FLAME, "bright");

    private final int lowestFlame;
    private final int highestFlame;
    private final String name;

    LightLevel(int lowestFlame, int highestFlame, String name) {
        this.lowestFlame = lowestFlame;
        this.highestFlame = highestFlame;
        this.name = name;
    }

    public static LightLevel fromFlame(int flame) {
        for (LightLevel level : values()) {
            if (flame >= level.lowestFlame && flame <= level.highestFlame) {
                return level;
            }
        }
        throw new IllegalArgumentException("Flame must be between 0 and " + FlameMeter.MAX_FLAME + ", but was " + flame);
    }

    public boolean isDarkerThan(LightLevel other) {
        return ordinal() < other.ordinal();
    }

    public String getName() {
        return name;
    }
}