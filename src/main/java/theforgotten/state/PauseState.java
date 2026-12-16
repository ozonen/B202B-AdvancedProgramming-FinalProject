package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.sound.Sound;
import theforgotten.view.Hud;
import theforgotten.view.Palette;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class PauseState implements GameState {

    private static final String[] OPTIONS = { "resume", "settings", "main menu", "exit game" };
    private static final int RESUME = 0;
    private static final int SETTINGS = 1;
    private static final int MAIN_MENU = 2;
    private static final int EXIT = 3;

    private static final double CENTRE_X = 480;
    private static final double FIRST_Y = 320;
    private static final double STEP = 64;
    private static final double OPTION_WIDTH = 280;
    private static final double OPTION_HEIGHT = 48;
    private static final double DARKNESS = 0.7;

    private final GameStateMachine machine;
    private final GameState paused;
    private int hovered = -1;

    public PauseState(GameStateMachine machine, GameState paused) {
        this.machine = machine;
        this.paused = paused;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (keyboard.wasJustPressed(KeyCode.ESCAPE)) {
            machine.showNow(paused);
            return;
        }
        hovered = -1;
        for (int i = 0; i < OPTIONS.length; i++) {
            if (mouse.isOver(CENTRE_X - OPTION_WIDTH / 2, optionY(i) - OPTION_HEIGHT / 2, OPTION_WIDTH, OPTION_HEIGHT)) {
                hovered = i;
            }
        }
        if (hovered >= 0 && mouse.wasClicked()) {
            machine.playSound(Sound.CLICK);
            choose(hovered);
        }
    }

    private void choose(int option) {
        switch (option) {
            case RESUME:
                machine.showNow(paused);
                break;
            case SETTINGS:
                machine.change(new SettingsState(machine, machine.getSettings(), this));
                break;
            case MAIN_MENU:
                machine.goHome();
                break;
            case EXIT:
                Platform.exit();
                break;
        }
    }

    private double optionY(int index) {
        return FIRST_Y + index * STEP;
    }

    @Override
    public void draw(GraphicsContext gc) {
        paused.draw(gc);
        gc.setFill(Color.color(0, 0, 0, DARKNESS));
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Palette.TEXT);
        gc.setFont(Palette.BIG);
        gc.fillText("paused", CENTRE_X, 220);
        gc.setFont(Palette.MEDIUM);
        for (int i = 0; i < OPTIONS.length; i++) {
            gc.setFill(i == hovered ? Palette.HIGHLIGHT : Palette.TEXT);
            gc.fillText(OPTIONS[i], CENTRE_X, optionY(i) + 9);
        }
        gc.setTextAlign(TextAlignment.LEFT);
        Hud.hint(gc, "Esc: back to the game");
    }
}
