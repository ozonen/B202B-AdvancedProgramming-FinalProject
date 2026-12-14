package chiaroscuro.model.flame;

public class FlameMeter {

    public static final int MAX_FLAME = 10;

    public static final int PITCH_BLACK = 0;
    public static final int DIM = 1;
    public static final int BRIGHT = 2;

    private int flame;
    private FlameListener listener;

    public FlameMeter(int startingFlame) {
        flame = keepInRange(startingFlame);
    }

    public int getFlame() {
        return flame;
    }

    public int getLight() {
        return lightOf(flame);
    }

    public void setListener(FlameListener listener) {
        this.listener = listener;
    }

    public void feed(int amount) {
        changeTo(flame + amount);
    }

    public void burn(int amount) {
        changeTo(flame - amount);
    }

    private void changeTo(int newFlame) {
        int oldFlame = flame;
        flame = keepInRange(newFlame);
        if (flame != oldFlame && listener != null) {
            listener.flameChanged(oldFlame, flame);
        }
    }

    private int keepInRange(int value) {
        return Math.max(0, Math.min(MAX_FLAME, value));
    }

    public static int lightOf(int flame) {
        if (flame >= 7) {
            return BRIGHT;
        }
        if (flame >= 4) {
            return DIM;
        }
        return PITCH_BLACK;
    }

    public static String nameOf(int light) {
        switch (light) {
            case BRIGHT:
                return "bright";
            case DIM:
                return "dim";
            default:
                return "pitch black";
        }
    }
}
