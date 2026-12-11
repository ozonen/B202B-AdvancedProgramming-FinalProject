package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import javafx.scene.canvas.GraphicsContext;

public interface GameState {

    default void enter() {
    }

    void update(Keyboard keyboard, double seconds);

    void draw(GraphicsContext gc);
}