package chiaroscuro.app;

import chiaroscuro.state.GameState;
import chiaroscuro.state.GameStateMachine;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;

public class GameLoop extends AnimationTimer {

    private static final double LONGEST_FRAME = 0.05;

    private final GraphicsContext gc;
    private final Keyboard keyboard;
    private final GameStateMachine machine;
    private long lastBeat = 0;

    public GameLoop(GraphicsContext gc, Keyboard keyboard, GameStateMachine machine) {
        this.gc = gc;
        this.keyboard = keyboard;
        this.machine = machine;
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

        GameState state = machine.getCurrent();
        state.readInput(keyboard);
        state.update(seconds);
        machine.getCurrent().draw(gc);
        keyboard.endFrame();
    }
}