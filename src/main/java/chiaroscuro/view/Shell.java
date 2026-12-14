package chiaroscuro.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Shell {

    public static void paint(GraphicsContext gc, double x, double y, double width, double height, Color colour) {
        gc.setStroke(colour);
        gc.setLineWidth(1);
        gc.strokeRect(x, y, width, height);
        gc.strokeLine(x, y, x + width, y + height);
        gc.strokeLine(x + width, y, x, y + height);
    }
}
