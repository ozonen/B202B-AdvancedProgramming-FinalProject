package chiaroscuro.view;

import chiaroscuro.model.fight.Fighter;
import chiaroscuro.model.flame.FlameMeter;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class Hud {

    public static void label(GraphicsContext gc, String text, double centreX, double y) {
        label(gc, text, centreX, y, Palette.TEXT);
    }

    public static void label(GraphicsContext gc, String text, double centreX, double y, Color colour) {
        gc.setFont(Palette.MEDIUM);
        gc.setFill(colour);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, centreX, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public static void flame(GraphicsContext gc, FlameMeter flame, double x, double y) {
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.TEXT);
        gc.fillText("flame " + flame.getFlame() + "/" + FlameMeter.MAX_FLAME
                + "  (" + FlameMeter.nameOf(flame.getLight()) + ")", x, y);
    }

    public static void health(GraphicsContext gc, Fighter fighter, double x, double y, double width) {
        gc.setFill(Palette.PANEL);
        gc.fillRect(x, y, width, 20);
        gc.setFill(Palette.DANGER);
        gc.fillRect(x, y, width * fighter.getHp() / fighter.getMaxHp(), 20);

        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.TEXT);
        gc.setTextAlign(TextAlignment.CENTER);
        String text = fighter.getHp() + " / " + fighter.getMaxHp();
        if (fighter.getBlock() > 0) {
            text = text + "   block " + fighter.getBlock();
        }
        gc.fillText(text, x + width / 2, y + 15);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public static void word(GraphicsContext gc, String text, double centreX, double y) {
        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.TEXT);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, centreX, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public static void hint(GraphicsContext gc, String text) {
        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.LINE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, gc.getCanvas().getWidth() / 2, gc.getCanvas().getHeight() - 16);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
