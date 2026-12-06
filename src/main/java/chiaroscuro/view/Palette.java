package chiaroscuro.view;

import javafx.scene.paint.Color;

public final class Palette {

    public static final Color INK     = Color.web("#0B0A0C");
    public static final Color ASH     = Color.web("#55505C");
    public static final Color BONE    = Color.web("#E8E2D0");
    public static final Color CRIMSON = Color.web("#A3101A");
    public static final Color EMBER   = Color.web("#F2A03D");

    private Palette() {

    }

    public static Color fade(Color colour, double opacity) {
        return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), opacity);
    }
}