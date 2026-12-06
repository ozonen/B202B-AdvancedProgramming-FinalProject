package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.model.flame.LightLevel;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class CombatState implements GameState {

    private final GameStateMachine machine;
    private final FlameMeter flame;
    private final GameState returnTo;

    private int turn;
    private boolean wantsToEndTurn;
    private boolean wantsToFlee;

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
    public void readInput(Keyboard keyboard) {
        wantsToEndTurn = keyboard.wasJustPressed(KeyCode.ENTER);
        wantsToFlee = keyboard.wasJustPressed(KeyCode.SPACE);
    }

    @Override
    public void update(double seconds) {
        if (wantsToEndTurn) {
            flame.burnDown();
            turn++;
        }
        if (wantsToFlee) {
            machine.change(returnTo);
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();
        double middle = width / 2;

        gc.setFill(Palette.INK);
        gc.fillRect(0, 0, width, height);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Monospaced", 28));
        gc.setFill(Palette.CRIMSON);
        gc.fillText("something stirs in the wax", middle, height * 0.3);

        gc.setFont(Font.font("Monospaced", 20));
        gc.setFill(Palette.BONE);
        gc.fillText("it intends:  " + intentText(), middle, height * 0.45);

        gc.setFill(Palette.EMBER);
        gc.fillText("turn " + turn + "     flame " + flame.getFlame() + "   "
                + flame.getLightLevel().getName(), middle, height * 0.6);

        gc.setFont(Font.font("Monospaced", 16));
        gc.setFill(Palette.ASH);
        gc.fillText("enter  end turn (the candle burns)     space  flee", middle, height - 16);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private String intentText() {
        LightLevel light = flame.getLightLevel();
        if (light == LightLevel.BRIGHT) {
            return "strike for 9";
        } else if (light == LightLevel.DIM) {
            return "strike for ?";
        } else {
            return "?";
        }
    }
}