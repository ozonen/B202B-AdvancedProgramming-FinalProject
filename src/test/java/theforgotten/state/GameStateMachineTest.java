package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import javafx.scene.canvas.GraphicsContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GameStateMachineTest {

    @Test
    void goingHomeEntersTheHomeScreenAgain() {
        GameStateMachine machine = new GameStateMachine();
        CountingState home = new CountingState();
        CountingState other = new CountingState();
        machine.setHome(home);
        machine.change(home);
        machine.change(other);
        machine.update(null, null, 1);

        machine.goHome();
        machine.update(null, null, 1);

        assertSame(home, machine.getCurrent());
        assertEquals(2, home.entered);
    }

    @Test
    void theScreenChangesOnlyWhenTheFadeIsBlack() {
        GameStateMachine machine = new GameStateMachine();
        CountingState first = new CountingState();
        CountingState second = new CountingState();
        machine.change(first);
        machine.change(second);

        machine.update(null, null, 0.1);
        assertSame(first, machine.getCurrent());

        machine.update(null, null, 0.2);
        assertSame(second, machine.getCurrent());
        assertEquals(1, second.entered);
    }

    private static class CountingState implements GameState {
        int entered = 0;

        @Override
        public void enter() {
            entered++;
        }

        @Override
        public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        }

        @Override
        public void draw(GraphicsContext gc) {
        }
    }
}
