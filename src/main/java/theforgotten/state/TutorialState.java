package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.view.Art;
import theforgotten.view.Hud;
import theforgotten.view.Layer;
import theforgotten.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;

public class TutorialState implements GameState {

    private static final String[] LINES = {
            "Pick the next room on the map. Fights are played with cards.",
            "Every card costs mana. The Knight and the Thief get 3 mana, the Sorcerer 4.",
            "Each turn you get 3 random cards from your deck (the Thief gets 4).",
            "Play as many as your mana allows, then press end turn.",
            "Unique cards can be used only 2 times in each fight.",
            "",
            "You always see what the enemy will do next.",
            "Rage makes its attacks hit harder for the rest of the fight.",
            "Block stops damage until your next turn, then it is gone.",
            "Health rooms heal you. Beat the boss at the top of the map."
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
