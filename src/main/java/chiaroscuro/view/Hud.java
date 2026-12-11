package chiaroscuro.view;

import chiaroscuro.model.flame.FlameMeter;
import javafx.scene.canvas.GraphicsContext;

public final class Hud {

    private Hud() {
    }

    public static void paintFlame(GraphicsContext gc, FlameMeter flame) {
        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.EMBER);
        gc.fillText("flame  " + flame.getFlame() + "   " + flame.getLightLevel().getName(), 16, 28);
    }

    public static void paintHint(GraphicsContext gc, String hint) {
        gc.setFont(Palette.SMALL);
        gc.setFill(Palette.ASH);
        gc.fillText(hint, 16, gc.getCanvas().getHeight() - 16);
    }
}