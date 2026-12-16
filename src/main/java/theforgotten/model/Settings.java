package theforgotten.model;

public class Settings {

    public static final int SOUND = 0;
    public static final int MUSIC = 1;
    public static final int EFFECTS = 2;

    private final double[] volumes = { 0.5, 0.21, 0.755 };

    public double getVolume(int which) {
        return volumes[which];
    }

    public void setVolume(int which, double volume) {
        volumes[which] = Math.max(0, Math.min(1, volume));
    }

    public int getCount() {
        return volumes.length;
    }
}
