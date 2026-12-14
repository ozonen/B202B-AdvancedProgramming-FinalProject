package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;

public class EndState implements GameState {

    private final GameStateMachine machine;
    private final GameState next;
    private final String title;
    private final String line;
    private double time;

    public EndState(GameStateMachine machine, GameState next, String title, String line) {
        this.machine = machine;
        this.next = next;
        this.title = title;
        this.line = line;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        time += seconds;
        if (next != null && time > 1 && mouse.wasClicked()) {
            machine.change(next);
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();

        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, width, height);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Palette.BIG);
        gc.setFill(Palette.TEXT);
        gc.fillText(title, width / 2, height * 0.42);
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.LINE);
        gc.fillText(line, width / 2, height * 0.52);
        gc.setTextAlign(TextAlignment.LEFT);

        if (next != null) {
            Hud.hint(gc, "click to play again");
        }
    }
}
