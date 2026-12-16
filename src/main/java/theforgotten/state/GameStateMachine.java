package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.Settings;
import theforgotten.model.history.RunHistory;
import theforgotten.sound.Sound;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GameStateMachine {

    private static final double FADE_TIME = 0.25;

    private GameState current;
    private GameState next;
    private GameState home;
    private Settings settings;
    private RunHistory history;
    private Sound sound;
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

    public void setHistory(RunHistory history) {
        this.history = history;
    }

    public RunHistory getHistory() {
        return history;
    }

    public void setSound(Sound sound) {
        this.sound = sound;
    }

    public void playSound(String name) {
        if (sound != null) {
            sound.play(name);
        }
    }

    public void playMusic(String name) {
        if (sound != null) {
            sound.playMusic(name);
        }
    }

    public void stopMusic() {
        if (sound != null) {
            sound.stopMusic();
        }
    }

    public void updateVolume() {
        if (sound != null) {
            sound.updateVolume();
        }
    }

    public GameState getCurrent() {
        return current;
    }
}
