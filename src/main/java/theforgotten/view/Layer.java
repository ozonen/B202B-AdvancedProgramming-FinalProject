package theforgotten.view;

import javafx.scene.image.Image;

public class Layer {

    private final Image picture;
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Layer(Image picture, double x, double y, double width, double height) {
        this.picture = picture;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= x && pointX <= x + width && pointY >= y && pointY <= y + height;
    }

    public Image getPicture() {
        return picture;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
