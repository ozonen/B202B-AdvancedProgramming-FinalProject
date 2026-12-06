package chiaroscuro.app;

import chiaroscuro.state.GameState;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;

public class GameLoop extends AnimationTimer {

    private static final double LONGEST_FRAME = 0.05;
    private final GraphicsContext gc;
    private final Keyboard keyboard;
    private final GameState state;
    private long lastBeat = 0;

    public GameLoop(GraphicsContext gc, Keyboard keyboard, GameState state) {
        this.gc = gc;
        this.keyboard = keyboard;
        this.state = state;
    }

    @Override
    public void handle(long now) {
        if (lastBeat == 0) {
            lastBeat = now;
            return;
        }
        double seconds = (now - lastBeat) / 1_000_000_000.0;
        lastBeat = now;
        seconds = Math.min(seconds, LONGEST_FRAME);

        state.readInput(keyboard);
        state.update(seconds);
        state.draw(gc);
    }
}