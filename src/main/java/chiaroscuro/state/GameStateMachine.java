package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.Settings;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GameStateMachine {

    private static final double FADE_TIME = 0.25;

    private GameState current;
    private GameState next;
    private GameState home;
    private Settings settings;
    private double darkness;

    public void change(GameState state) {
        if (current == null) {
            current = state;
            current.enter();
        } else {
            next = state;
        }
    }

    public void showNow(GameState state) {
        current = state;
    }

    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (next != null) {
            darkness = Math.min(1, darkness + seconds / FADE_TIME);
            if (darkness == 1) {
                current = next;
                next = null;
                current.enter();
            }
            return;
        }
        darkness = Math.max(0, darkness - seconds / FADE_TIME);
        current.update(keyboard, mouse, seconds);
    }

    public void draw(GraphicsContext gc) {
        current.draw(gc);
        if (darkness > 0) {
            gc.setFill(Color.color(0, 0, 0, darkness));
            gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
        }
    }

    public void setHome(GameState home) {
        this.home = home;
    }

    public GameState getHome() {
        return home;
    }

    public void goHome() {
        change(home);
    }

    public void setSettings(Settings settings) {
        this.settings = settings;
    }

    public Settings getSettings() {
        return settings;
    }

    public GameState getCurrent() {
        return current;
    }
}
