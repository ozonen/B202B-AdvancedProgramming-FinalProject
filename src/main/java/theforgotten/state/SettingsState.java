package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.Settings;
import theforgotten.view.Art;
import theforgotten.view.Hud;
import theforgotten.view.Layer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class SettingsState implements GameState {

    private static final double BAR_LEFT = 695;
    private static final double BAR_TOP = 445;
    private static final double BAR_WIDTH = 449;
    private static final double BAR_HEIGHT = 76;
    private static final double[][] BAR_MOVES = { { 0, 0 }, { 4, 116 }, { 3, 220 } };
    private static final double TRACK_LEFT = 719.5;
    private static final double TRACK_LENGTH = 400;
    private static final double DOT_X = 919.5;
    private static final double DOT_Y = 483;
    private static final double DOT_GROWTH = 0.25;
    private static final double SWORD_MOVE_X = -39;
    private static final double SWORD_MOVE_Y = -696;

    private final GameStateMachine machine;
    private final Settings settings;
    private final GameState back;
    private final Layer background = Art.load("/art/menu/Background.png");
    private final Layer border = Art.load("/art/menu/BorderFrame.png");
    private final Layer sword = Art.load("/art/menu/SwordButtonBackground.png");
    private final Layer title = Art.load("/art/settings/settingsbutton.png");
    private final Layer[] labels = {
            Art.load("/art/settings/soundbutton.png"),
            Art.load("/art/settings/musicsoundbutton.png"),
            Art.load("/art/settings/effectsoundbutton.png")
    };
    private final Layer bar = Art.load("/art/settings/AdjustableBar.png");
    private final Layer dot = Art.load("/art/settings/toggledot.png");
    private final double[] dotGlow = new double[3];
    private int dragging = -1;

    public SettingsState(GameStateMachine machine, Settings settings, GameState back) {
        this.machine = machine;
        this.settings = settings;
        this.back = back;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (keyboard.wasJustPressed(KeyCode.ESCAPE)) {
            machine.change(back);
            return;
        }
        for (int i = 0; i < settings.getCount(); i++) {
            boolean over = mouse.isOver(Art.toScreen(BAR_LEFT + BAR_MOVES[i][0]), Art.toScreen(BAR_TOP + BAR_MOVES[i][1]),
                    Art.toScreen(BAR_WIDTH), Art.toScreen(BAR_HEIGHT));
            if (over && mouse.wasClicked()) {
                dragging = i;
            }
            double target = (over || dragging == i) ? 1 : 0;
            dotGlow[i] = dotGlow[i] + (target - dotGlow[i]) * Math.min(1, seconds * 10);
        }
        if (!mouse.isDown()) {
            dragging = -1;
        }
        if (dragging >= 0) {
            double artX = Art.toArt(mouse.getX()) - BAR_MOVES[dragging][0];
            settings.setVolume(dragging, (artX - TRACK_LEFT) / TRACK_LENGTH);
            machine.updateVolume();
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        Art.draw(gc, border);
        Art.draw(gc, sword, SWORD_MOVE_X, SWORD_MOVE_Y);
        Art.draw(gc, title);
        for (Layer label : labels) {
            Art.draw(gc, label);
        }
        for (int i = 0; i < settings.getCount(); i++) {
            Art.draw(gc, bar, BAR_MOVES[i][0], BAR_MOVES[i][1]);
        }
        for (int i = 0; i < settings.getCount(); i++) {
            double dotX = TRACK_LEFT + settings.getVolume(i) * TRACK_LENGTH + BAR_MOVES[i][0];
            Art.draw(gc, dot, dotX - DOT_X, BAR_MOVES[i][1], DOT_X, DOT_Y, 1 + DOT_GROWTH * dotGlow[i], 0);
        }
        Hud.hint(gc, "drag the stars to change the volume   -   Esc: back");
    }
}
