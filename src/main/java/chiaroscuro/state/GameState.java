package chiaroscuro.state;
import chiaroscuro.app.Keyboard;
import javafx.scene.canvas.GraphicsContext;


public interface GameState {

    void readInput(Keyboard keyboard);

    void update(double seconds);

    void draw(GraphicsContext gc);
}