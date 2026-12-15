package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.Settings;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.view.Art;
import chiaroscuro.view.EmberField;
import chiaroscuro.view.ImageButton;
import chiaroscuro.view.Layer;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;

public class MenuState implements GameState {

    private static final int START = 0;
    private static final int SETTINGS = 1;
    private static final int TUTORIAL = 2;
    private static final int EXIT = 3;

    private static final double BUTTON_GROWTH = 0.12;
    private static final double[][] SWORD_MOVES = { { -7, -320 }, { -14, -216 }, { -11, -119 }, { 0, 0 } };

    private final GameStateMachine machine;
    private final CardLibrary library;
    private final Settings settings;
    private final Layer background = Art.load("/art/menu/Background.png");
    private final Layer border = Art.load("/art/menu/BorderFrame.png");
    private final Layer title = Art.load("/art/menu/MainTitle.png");
    private final Layer sword = Art.load("/art/menu/SwordButtonBackground.png");
    private final ImageButton[] buttons = {
            new ImageButton(Art.load("/art/menu/StartButton.png"), 667, 583, 194, 41, BUTTON_GROWTH),
            new ImageButton(Art.load("/art/menu/SettingsButton.png"), 667, 681, 313, 50, BUTTON_GROWTH),
            new ImageButton(Art.load("/art/menu/TutorialButton.png"), 668, 792, 303, 45, BUTTON_GROWTH),
            new ImageButton(Art.load("/art/menu/ExitButton.png"), 682, 910, 137, 45, BUTTON_GROWTH)
    };
    private final EmberField embers = new EmberField(Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);

    public MenuState(GameStateMachine machine, CardLibrary library, Settings settings) {
        this.machine = machine;
        this.library = library;
        this.settings = settings;
    }

    @Override
    public void enter() {
        for (ImageButton button : buttons) {
            button.reset();
        }
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        embers.update(seconds);
        for (ImageButton button : buttons) {
            button.update(mouse, seconds);
        }
        if (buttons[START].wasPressed()) {
            machine.change(new SelectState(machine, library));
        } else if (buttons[SETTINGS].wasPressed()) {
            machine.change(new SettingsState(machine, settings));
        } else if (buttons[TUTORIAL].wasPressed()) {
            machine.change(new TutorialState(machine));
        } else if (buttons[EXIT].wasPressed()) {
            Platform.exit();
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        embers.draw(gc);
        Art.draw(gc, border);
        Art.draw(gc, title);
        for (double[] move : SWORD_MOVES) {
            Art.draw(gc, sword, move[0], move[1]);
        }
        for (ImageButton button : buttons) {
            button.draw(gc);
        }
    }
}
