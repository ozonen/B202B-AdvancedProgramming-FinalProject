package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import javafx.scene.canvas.GraphicsContext;

public interface GameState {

    default void enter() {
    }

    void update(Keyboard keyboard, Mouse mouse, double seconds);

    void draw(GraphicsContext gc);
}
