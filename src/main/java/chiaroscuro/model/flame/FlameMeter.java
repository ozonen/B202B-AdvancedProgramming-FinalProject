package chiaroscuro.model.flame;

import java.util.ArrayList;
import java.util.List;

public class FlameMeter {

    public static final int MAX_FLAME = 10;

    private int flame;
    private int cap = MAX_FLAME;
    private final List<FlameListener> listeners = new ArrayList<>();

    public FlameMeter(int startingFlame) {
        flame = Math.clamp(startingFlame, 0, MAX_FLAME);
    }

    public int getFlame() {
        return flame;
    }

    public LightLevel getLightLevel() {
        return LightLevel.fromFlame(flame);
    }

    public void addListener(FlameListener listener) {
        listeners.add(listener);
    }

    public void feed(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot feed a negative amount: " + amount);
        }
        setFlame(flame + amount);
    }

    public boolean spend(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot spend a negative amount: " + amount);
        }
        if (amount > flame) {
            return false;
        }
        setFlame(flame - amount);
        return true;
    }

    public void burnDown() {
        setFlame(flame - 1);
    }

    public void setCap(int newCap) {
        cap = Math.clamp(newCap, 0, MAX_FLAME);
        setFlame(flame);
    }

    private void setFlame(int newFlame) {
        LightLevel before = getLightLevel();
        flame = Math.clamp(newFlame, 0, cap);
        LightLevel after = getLightLevel();

        if (before != after) {
            for (FlameListener listener : listeners) {
                listener.lightChanged(before, after);
            }
        }
    }
}