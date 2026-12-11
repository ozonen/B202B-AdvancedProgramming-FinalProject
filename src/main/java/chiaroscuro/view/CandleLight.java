package chiaroscuro.view;

import chiaroscuro.model.flame.FlameMeter;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public class CandleLight {

    private static final double SMALLEST_RADIUS = 40;
    private static final double BIGGEST_RADIUS = 340;
    private static final double EASING = 0.08;
    private static final Color GLOW = Palette.fade(Palette.EMBER, 0.18);
    private static final Color HALF_DARK = Palette.fade(Palette.INK, 0.35);

    private double shownFlame;

    public CandleLight(int startingFlame) {
        shownFlame = startingFlame;
    }

    public void paint(GraphicsContext gc, double x, double y, int flame, double time) {
        shownFlame += (flame - shownFlame) * EASING;

        double radius = radiusFor(shownFlame) * flicker(time);
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();

        gc.setFill(new RadialGradient(0, 0, x, y, radius * 0.6, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, GLOW),
                new Stop(1.0, Color.TRANSPARENT)));
        gc.fillRect(0, 0, w, h);

        gc.setFill(new RadialGradient(0, 0, x, y, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.55, HALF_DARK),
                new Stop(1.0, Palette.INK)));
        gc.fillRect(0, 0, w, h);
    }

    private double radiusFor(double flame) {
        double howBright = flame / FlameMeter.MAX_FLAME;
        return SMALLEST_RADIUS + (BIGGEST_RADIUS - SMALLEST_RADIUS) * howBright;
    }

    private double flicker(double time) {
        return 1.0 + 0.03 * Math.sin(time * 11.0) + 0.02 * Math.sin(time * 23.7);
    }
}