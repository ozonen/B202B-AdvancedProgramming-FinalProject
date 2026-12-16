package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.history.RunHistory;
import theforgotten.model.history.RunResult;
import theforgotten.sound.Sound;
import theforgotten.view.Art;
import theforgotten.view.Hud;
import theforgotten.view.Layer;
import theforgotten.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;

public class EndState implements GameState {

    private static final int RUNS_SHOWN = 5;
    private static final double HISTORY_RIGHT = 30;
    private static final double HISTORY_Y = 40;
    private static final double LINE_STEP = 24;

    private final GameStateMachine machine;
    private final GameState next;
    private final String title;
    private final String line;
    private final Layer picture;
    private final RunHistory history;
    private final String sound;
    private double time;

    public EndState(GameStateMachine machine, GameState next, String title, String line) {
        this.machine = machine;
        this.next = next;
        this.title = title;
        this.line = line;
        this.picture = null;
        this.history = null;
        this.sound = "";
    }

    public EndState(GameStateMachine machine, GameState next, String picturePath, RunHistory history, String sound) {
        this.machine = machine;
        this.next = next;
        this.title = "";
        this.line = "";
        this.picture = Art.load(picturePath);
        this.history = history;
        this.sound = sound;
    }

    @Override
    public void enter() {
        if (!sound.isEmpty()) {
            machine.stopMusic();
            machine.playSound(sound);
        }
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

        if (picture == null) {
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
        } else {
            Art.draw(gc, picture);
            paintHistory(gc, width - HISTORY_RIGHT);
        }

        if (next != null) {
            Hud.hint(gc, "click to play again");
        }
    }

    private void paintHistory(GraphicsContext gc, double right) {
        if (history == null) {
            return;
        }
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.TEXT);
        gc.fillText("runs played: " + history.countRuns() + "   won: " + history.countWins(), right, HISTORY_Y);
        gc.setFill(Palette.LINE);
        ArrayList<RunResult> latest = history.getLatest(RUNS_SHOWN);
        for (int i = 0; i < latest.size(); i++) {
            gc.fillText(latest.get(i).describe(), right, HISTORY_Y + (i + 1) * LINE_STEP);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
