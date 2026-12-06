package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.view.CandleLight;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;

public class CandleTestState implements GameState {

    private static final double TILE = 32;
    private static final double PLAYER_SIZE = 24;
    private static final double WALK_SPEED = 180;
    private static final double FLAME_SPEED = 4;
    private static final double MAX_FLAME = 10;

    private final double width;
    private final double height;
    private final CandleLight candleLight = new CandleLight();

    private double playerX;
    private double playerY;
    private double flame = 7;
    private double time = 0;

    private double stepX;
    private double stepY;
    private double flameStep;

    public CandleTestState(double width, double height) {
        this.width = width;
        this.height = height;
        playerX = width / 2 - PLAYER_SIZE / 2;
        playerY = height / 2 - PLAYER_SIZE / 2;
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

        flameStep = 0;
        if (keyboard.isHeld(KeyCode.Q)) { flameStep = -1; }
        if (keyboard.isHeld(KeyCode.E)) { flameStep = 1; }
    }

    @Override
    public void update(double seconds) {
        time += seconds;
        playerX = keepBetween(playerX + stepX * WALK_SPEED * seconds, 0, width - PLAYER_SIZE);
        playerY = keepBetween(playerY + stepY * WALK_SPEED * seconds, 0, height - PLAYER_SIZE);
        flame = keepBetween(flame + flameStep * FLAME_SPEED * seconds, 0, MAX_FLAME);
    }

    @Override
    public void draw(GraphicsContext gc) {
        drawFloor(gc);
        drawPlayer(gc);
        candleLight.paint(gc, playerX + PLAYER_SIZE / 2, playerY - 6, flame, time);
        drawHud(gc);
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
        gc.fillText("flame  " + Math.round(flame * 10) / 10.0, 16, 28);
        gc.setFill(Palette.ASH);
        gc.fillText("wasd  walk      q / e  starve or feed the flame", 16, height - 16);
    }

    private double keepBetween(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}