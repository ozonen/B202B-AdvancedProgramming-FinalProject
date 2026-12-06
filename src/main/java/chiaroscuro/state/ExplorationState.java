package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.model.flame.FlameListener;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.model.flame.LightLevel;
import chiaroscuro.view.CandleLight;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;

public class ExplorationState implements GameState, FlameListener {

    private static final double TILE = 32;
    private static final double PLAYER_SIZE = 24;
    private static final double WALK_SPEED = 180;
    private static final double WHISPER_SECONDS = 2.5;

    private final GameStateMachine machine;
    private final FlameMeter flame;
    private final double width;
    private final double height;
    private final CandleLight candleLight = new CandleLight();

    private double playerX;
    private double playerY;
    private double time = 0;

    private double stepX;
    private double stepY;
    private int flameChange;
    private boolean wantsToFight;

    private String whisper = "";
    private double whisperTimer = 0;
    private boolean beenHereBefore = false;

    public ExplorationState(GameStateMachine machine, FlameMeter flame, double width, double height) {
        this.machine = machine;
        this.flame = flame;
        this.width = width;
        this.height = height;
        playerX = width / 2 - PLAYER_SIZE / 2;
        playerY = height / 2 - PLAYER_SIZE / 2;
        flame.addListener(this);
    }

    @Override
    public void enter() {
        if (beenHereBefore) {
            whisper("the halls are quiet again");
        }
        beenHereBefore = true;
    }

    @Override
    public void readInput(Keyboard keyboard) {
        stepX = 0;
        stepY = 0;
        if (keyboard.isHeld(KeyCode.A) || keyboard.isHeld(KeyCode.LEFT))  { stepX = -1; }
        if (keyboard.isHeld(KeyCode.D) || keyboard.isHeld(KeyCode.RIGHT)) { stepX = 1; }
        if (keyboard.isHeld(KeyCode.W) || keyboard.isHeld(KeyCode.UP))    { stepY = -1; }
        if (keyboard.isHeld(KeyCode.S) || keyboard.isHeld(KeyCode.DOWN))  { stepY = 1; }

        if (stepX != 0 && stepY != 0) {
            stepX = stepX * 0.7071;
            stepY = stepY * 0.7071;
        }

        flameChange = 0;
        if (keyboard.wasJustPressed(KeyCode.Q)) { flameChange = -1; }
        if (keyboard.wasJustPressed(KeyCode.E)) { flameChange = 1; }

        wantsToFight = keyboard.wasJustPressed(KeyCode.F);
    }

    @Override
    public void update(double seconds) {
        time += seconds;
        whisperTimer = Math.max(0, whisperTimer - seconds);

        playerX = keepBetween(playerX + stepX * WALK_SPEED * seconds, 0, width - PLAYER_SIZE);
        playerY = keepBetween(playerY + stepY * WALK_SPEED * seconds, 0, height - PLAYER_SIZE);

        if (flameChange < 0) {
            flame.burnDown();
        } else if (flameChange > 0) {
            flame.feed(1);
        }

        if (wantsToFight) {
            machine.change(new CombatState(machine, flame, this));
        }
    }

    @Override
    public void lightChanged(LightLevel from, LightLevel to) {
        if (to.isDarkerThan(from)) {
            whisper("the dark creeps closer");
        } else {
            whisper("the flame steadies");
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        drawFloor(gc);
        drawPlayer(gc);
        candleLight.paint(gc, playerX + PLAYER_SIZE / 2, playerY - 6, flame.getFlame(), time);
        drawHud(gc);
    }

    private void whisper(String text) {
        whisper = text;
        whisperTimer = WHISPER_SECONDS;
    }

    private void drawFloor(GraphicsContext gc) {
        gc.setFill(Palette.INK);
        gc.fillRect(0, 0, width, height);

        gc.setStroke(Palette.ASH);
        gc.setLineWidth(1);
        int row = 0;
        for (double y = 0; y < height; y += TILE) {
            double shift = (row % 2 == 0) ? 0 : TILE / 2;
            for (double x = -shift; x < width; x += TILE) {
                gc.strokeRect(x + 0.5, y + 0.5, TILE - 1, TILE - 1);
            }
            row++;
        }
    }

    private void drawPlayer(GraphicsContext gc) {
        gc.setFill(Palette.BONE);
        gc.fillRect(playerX, playerY, PLAYER_SIZE, PLAYER_SIZE);

        gc.setFill(Palette.EMBER);
        gc.fillRect(playerX + PLAYER_SIZE / 2 - 2, playerY - 10, 4, 8);
    }

    private void drawHud(GraphicsContext gc) {
        gc.setFont(Font.font("Monospaced", 16));
        gc.setFill(Palette.EMBER);
        gc.fillText("flame  " + flame.getFlame() + "   " + flame.getLightLevel().getName(), 16, 28);

        if (whisperTimer > 0) {
            gc.setFill(Palette.fade(Palette.BONE, Math.min(1, whisperTimer)));
            gc.fillText(whisper, 16, 56);
        }

        gc.setFill(Palette.ASH);
        gc.fillText("wasd  walk     q / e  starve or feed     f  test a fight", 16, height - 16);
    }

    private double keepBetween(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}