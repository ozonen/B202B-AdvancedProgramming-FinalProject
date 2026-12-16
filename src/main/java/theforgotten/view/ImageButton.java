package theforgotten.view;

import theforgotten.app.Mouse;
import javafx.scene.canvas.GraphicsContext;

public class ImageButton {

    private static final double PADDING = 12;
    private static final double PRESS_TIME = 0.15;

    private final Layer layer;
    private final double left;
    private final double top;
    private final double width;
    private final double height;
    private final double growth;
    private double glow;
    private double pressTimer;
    private boolean pressed;

    public ImageButton(Layer layer, double left, double top, double width, double height, double growth) {
        this.layer = layer;
        this.left = left - PADDING;
        this.top = top - PADDING;
        this.width = width + 2 * PADDING;
        this.height = height + 2 * PADDING;
        this.growth = growth;
    }

    public void update(Mouse mouse, double seconds) {
        pressed = false;
        boolean over = isUnder(mouse);
        double target = over ? 1 : 0;
        glow = glow + (target - glow) * Math.min(1, seconds * 10);
        if (pressTimer > 0) {
            pressTimer -= seconds;
            if (pressTimer <= 0) {
                pressTimer = 0;
                pressed = true;
            }
        } else if (over && mouse.wasClicked()) {
            pressTimer = PRESS_TIME;
        }
    }

    public boolean isUnder(Mouse mouse) {
        return mouse.isOver(Art.toScreen(left), Art.toScreen(top), Art.toScreen(width), Art.toScreen(height));
    }

    public boolean wasPressed() {
        return pressed;
    }

    public double getGlow() {
        return glow;
    }

    public void reset() {
        glow = 0;
        pressTimer = 0;
        pressed = false;
    }

    public void draw(GraphicsContext gc) {
        double grow = 1 + growth * glow;
        if (pressTimer > 0) {
            grow -= growth / 2;
        }
        Art.draw(gc, layer, 0, 0, left + width / 2, top + height / 2, grow, 0);
    }
}
