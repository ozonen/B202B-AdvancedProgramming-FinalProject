package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;

public class CombatState implements GameState {

    private final GameStateMachine machine;
    private final FlameMeter flame;
    private final GameState returnTo;

    private int turn;

    public CombatState(GameStateMachine machine, FlameMeter flame, GameState returnTo) {
        this.machine = machine;
        this.flame = flame;
        this.returnTo = returnTo;
    }

    @Override
    public void enter() {
        turn = 1;
    }

    @Override
    public void update(Keyboard keyboard, double seconds) {
        if (keyboard.wasJustPressed(KeyCode.ENTER)) {
            flame.burnDown();
            turn++;
        }
        if (keyboard.wasJustPressed(KeyCode.SPACE)) {
            machine.change(returnTo);
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();

        gc.setFill(Palette.INK);
        gc.fillRect(0, 0, width, height);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Palette.LARGE);
        gc.setFill(Palette.CRIMSON);
        gc.fillText("something stirs in the wax", width / 2, height * 0.3);

        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.BONE);
        gc.fillText("it intends:  " + intentText(), width / 2, height * 0.45);

        gc.setFill(Palette.EMBER);
        gc.fillText("turn " + turn, width / 2, height * 0.6);
        gc.setTextAlign(TextAlignment.LEFT);

        Hud.paintFlame(gc, flame);
        Hud.paintHint(gc, "enter  end turn (the candle burns)     space  flee");
    }

    private String intentText() {
        return switch (flame.getLightLevel()) {
            case BRIGHT -> "strike for 9";
            case DIM -> "strike for ?";
            case PITCH_BLACK -> "?";
        };
    }
}