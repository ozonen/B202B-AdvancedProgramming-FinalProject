package chiaroscuro.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public class CandleLight {

    private static final double SMALLEST_RADIUS = 40;
    private static final double BIGGEST_RADIUS = 340;
    private static final double MAX_FLAME = 10;

    public void paint(GraphicsContext gc, double x, double y, double flame, double time) {
        double radius = radiusFor(flame) * flicker(time);
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();

        gc.setFill(new RadialGradient(0, 0, x, y, radius * 0.6, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Palette.fade(Palette.EMBER, 0.18)),
                new Stop(1.0, Color.TRANSPARENT)));
        gc.fillRect(0, 0, w, h);
        gc.setFill(new RadialGradient(0, 0, x, y, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.55, Palette.fade(Palette.INK, 0.35)),
                new Stop(1.0, Palette.INK)));
        gc.fillRect(0, 0, w, h);
    }

    private double radiusFor(double flame) {
        double howBright = flame / MAX_FLAME;   // 0.0 to 1.0
        return SMALLEST_RADIUS + (BIGGEST_RADIUS - SMALLEST_RADIUS) * howBright;
    }

    private double flicker(double time) {
        return 1.0 + 0.03 * Math.sin(time * 11.0) + 0.02 * Math.sin(time * 23.7);
    }
}