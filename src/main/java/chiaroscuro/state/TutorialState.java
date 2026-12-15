package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.view.Art;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Layer;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;

public class TutorialState implements GameState {

    private static final String[] LINES = {
            "Pick the next room on the map. Fights are played with cards.",
            "Every card costs energy. You get 3 energy each turn.",
            "Your flame burns down by 1 at the start of every turn.",
            "",
            "Bright (7-10): you see exactly what the enemy will do.",
            "Dim (4-6): you only see what kind of move it is.",
            "Pitch black (0-3): you see nothing, but shadow cards cost 0 and hit harder.",
            "",
            "At flame 0 the dark hurts you every turn. Shrines relight the flame.",
            "Beat the boss at the top of the map to escape."
    };

    private final GameStateMachine machine;
    private final Layer background = Art.load("/art/menu/Background.png");
    private final Layer border = Art.load("/art/menu/BorderFrame.png");

    public TutorialState(GameStateMachine machine) {
        this.machine = machine;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (keyboard.wasJustPressed(KeyCode.ESCAPE) || mouse.wasClicked()) {
            machine.goHome();
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        Art.draw(gc, border);
        double centre = gc.getCanvas().getWidth() / 2;
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Palette.TEXT);
        gc.setFont(Palette.BIG);
        gc.fillText("how to play", centre, 190);
        gc.setFont(Palette.MEDIUM);
        for (int i = 0; i < LINES.length; i++) {
            gc.fillText(LINES[i], centre, 260 + i * 30);
        }
        gc.setTextAlign(TextAlignment.LEFT);
        Hud.hint(gc, "click or press Esc to go back");
    }
}
