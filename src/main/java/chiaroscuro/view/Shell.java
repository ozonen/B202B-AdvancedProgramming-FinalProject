package chiaroscuro.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;

public final class Shell {

    private Shell() {
    }

    public static void paint(GraphicsContext gc, double x, double y, double width, double height, String name) {
        gc.setStroke(Palette.BONE);
        gc.setLineWidth(1);
        gc.setLineDashes(3);
        gc.strokeRect(x + 0.5, y + 0.5, width - 1, height - 1);
        gc.setLineDashes();

        gc.setFont(Palette.TINY);
        gc.setFill(Palette.BONE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(name, x + width / 2, y + height + 12);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}