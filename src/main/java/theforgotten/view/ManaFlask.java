package theforgotten.view;

import javafx.scene.canvas.GraphicsContext;

public class ManaFlask {

    private static final int LEVELS = 5;
    private static final double DIGIT_RIGHT = 0.5;
    private static final double DIGIT_DOWN = 3.5;

    private final Layer[] flasks = new Layer[LEVELS];
    private final Layer[] digits = new Layer[LEVELS];

    public ManaFlask() {
        for (int i = 0; i < LEVELS; i++) {
            flasks[i] = Art.load("/art/map/ManaBarLevel" + i + ".png");
            digits[i] = Art.load("/art/map/" + i + ".png");
        }
    }

    public void draw(GraphicsContext gc, int mana, double centreX, double centreY) {
        int level = Math.max(0, Math.min(LEVELS - 1, mana));
        Art.drawAt(gc, flasks[level], centreX, centreY, 1, 0);
        Art.drawAt(gc, digits[level], centreX + Art.toScreen(DIGIT_RIGHT), centreY + Art.toScreen(DIGIT_DOWN), 1, 0);
    }
}
