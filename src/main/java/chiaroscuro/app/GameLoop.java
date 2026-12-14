package chiaroscuro.app;

import chiaroscuro.state.GameStateMachine;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;

public class GameLoop extends AnimationTimer {

    private static final double LONGEST_FRAME = 0.05;

    private final GraphicsContext gc;
    private final Keyboard keyboard;
    private final Mouse mouse;
    private final GameStateMachine machine;
    private long lastBeat = 0;

    public GameLoop(GraphicsContext gc, Keyboard keyboard, Mouse mouse, GameStateMachine machine) {
        this.gc = gc;
        this.keyboard = keyboard;
        this.mouse = mouse;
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

        machine.getCurrent().update(keyboard, mouse, seconds);
        machine.getCurrent().draw(gc);
        keyboard.endFrame();
        mouse.endFrame();
    }
}
