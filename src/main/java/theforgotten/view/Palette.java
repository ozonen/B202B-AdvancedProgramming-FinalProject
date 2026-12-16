package theforgotten.view;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Palette {

    public static final Color BACKGROUND = Color.web("#1E1E1E");
    public static final Color PANEL = Color.web("#3A3A3A");
    public static final Color LINE = Color.web("#9A9A9A");
    public static final Color TEXT = Color.WHITE;
    public static final Color HIGHLIGHT = Color.web("#F2C94C");
    public static final Color DANGER = Color.web("#D64545");
    public static final Color INK = Color.web("#24170E");

    public static final Font BIG = gothic(48);
    public static final Font MEDIUM = gothic(26);
    public static final Font SMALL = gothic(19);
    public static final Font TINY = gothic(16);

    private static Font gothic(double size) {
        return Font.loadFont(Palette.class.getResource("/fonts/GrenzeGotisch.ttf").toExternalForm(), size);
    }
}
