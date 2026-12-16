package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.model.fight.Hero;
import chiaroscuro.model.fight.Knight;
import chiaroscuro.model.fight.Sorcerer;
import chiaroscuro.model.fight.Thief;
import chiaroscuro.model.run.Run;
import chiaroscuro.view.Art;
import chiaroscuro.view.EmberField;
import chiaroscuro.view.Hud;
import chiaroscuro.view.ImageButton;
import chiaroscuro.view.Layer;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;

public class SelectState implements GameState {

    private static final double FRAME_TOP = 129;
    private static final double FRAME_WIDTH = 382;
    private static final double FRAME_HEIGHT = 910;
    private static final double SHADOW = 0.45;
    private static final double LIGHT = 1.4;

    private final GameStateMachine machine;
    private final CardLibrary library;
    private final Layer background = Art.load("/art/menu/Background.png");
    private final Layer frameBackground = Art.load("/art/select/FrameBackground.png");
    private final Layer frames = Art.load("/art/select/CharacterSelectionFrames.png");
    private final Hero[] heroes = { new Knight(), new Sorcerer(), new Thief() };
    private final Layer[] pictures = {
            Art.load("/art/select/Knight.png"),
            Art.load("/art/select/Sorcerer.png"),
            Art.load("/art/select/Thief.png")
    };
    private final Layer[] litPictures = {
            Art.shade(pictures[0], LIGHT),
            Art.shade(pictures[1], LIGHT),
            Art.shade(pictures[2], LIGHT)
    };
    private final ImageButton[] portraits = {
            new ImageButton(Art.shade(pictures[0], SHADOW), 184, FRAME_TOP, FRAME_WIDTH, FRAME_HEIGHT, 0),
            new ImageButton(Art.shade(pictures[1], SHADOW), 621, FRAME_TOP, FRAME_WIDTH, FRAME_HEIGHT, 0),
            new ImageButton(Art.shade(pictures[2], SHADOW), 1061, FRAME_TOP, FRAME_WIDTH, FRAME_HEIGHT, 0)
    };
    private final EmberField embers = new EmberField(Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);
    private int hovered = -1;

    public SelectState(GameStateMachine machine, CardLibrary library) {
        this.machine = machine;
        this.library = library;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        embers.update(seconds);
        if (keyboard.wasJustPressed(KeyCode.ESCAPE)) {
            machine.goHome();
            return;
        }
        hovered = -1;
        for (int i = 0; i < portraits.length; i++) {
            portraits[i].update(mouse, seconds);
            if (portraits[i].isUnder(mouse)) {
                hovered = i;
            }
            if (portraits[i].wasPressed()) {
                Run run = new Run(heroes[i], library);
                machine.change(new MapState(machine, run));
                return;
            }
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        embers.draw(gc);
        Art.draw(gc, frameBackground);
        Art.draw(gc, frames);

        for (int i = 0; i < portraits.length; i++) {
            gc.setGlobalAlpha(1);
            portraits[i].draw(gc);
            gc.setGlobalAlpha(portraits[i].getGlow());
            Art.draw(gc, litPictures[i]);
        }
        gc.setGlobalAlpha(1);

        if (hovered >= 0) {
            paintInfo(gc, heroes[hovered]);
        }
        Hud.hint(gc, "click a character to begin   -   Esc: back");
    }

    private void paintInfo(GraphicsContext gc, Hero hero) {
        double centre = gc.getCanvas().getWidth() / 2;
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Palette.TEXT);
        gc.setFont(Palette.MEDIUM);
        gc.fillText(hero.getName() + "      hp " + hero.getMaxHp() + "      mana " + hero.getManaPerTurn()
                + "      cards " + hero.getCardsPerTurn(), centre, 652);
        gc.setFont(Palette.SMALL);
        gc.fillText(hero.getAbilityText(), centre, 676);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
