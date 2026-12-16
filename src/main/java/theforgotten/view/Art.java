package theforgotten.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.net.URL;

public class Art {

    public static final double ART_WIDTH = 1600;
    public static final double SCREEN_WIDTH = 960;
    public static final double SCREEN_HEIGHT = 720;
    public static final double SCALE = SCREEN_WIDTH / ART_WIDTH;

    public static Layer load(String path) {
        URL url = Art.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("missing picture " + path);
        }
        double screenScale = Screen.getPrimary().getOutputScaleX();
        Image full = new Image(url.toExternalForm(), SCREEN_WIDTH * screenScale, SCREEN_HEIGHT * screenScale, false, true);
        PixelReader reader = full.getPixelReader();
        int fullWidth = (int) full.getWidth();
        int fullHeight = (int) full.getHeight();

        int left = fullWidth;
        int top = fullHeight;
        int right = 0;
        int bottom = 0;
        for (int y = 0; y < fullHeight; y++) {
            for (int x = 0; x < fullWidth; x++) {
                int alpha = reader.getArgb(x, y) >>> 24;
                if (alpha > 0) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x + 1);
                    bottom = Math.max(bottom, y + 1);
                }
            }
        }
        if (right <= left || bottom <= top) {
            throw new IllegalStateException("empty picture " + path);
        }

        WritableImage piece = new WritableImage(reader, left, top, right - left, bottom - top);
        return new Layer(piece, left / screenScale, top / screenScale,
                (right - left) / screenScale, (bottom - top) / screenScale);
    }

    public static Layer shade(Layer layer, double brightness) {
        Image picture = layer.getPicture();
        int width = (int) picture.getWidth();
        int height = (int) picture.getHeight();
        PixelReader reader = picture.getPixelReader();
        WritableImage lit = new WritableImage(width, height);
        PixelWriter writer = lit.getPixelWriter();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color colour = reader.getColor(x, y);
                writer.setColor(x, y, colour.deriveColor(0, 1, brightness, 1));
            }
        }
        return new Layer(lit, layer.getX(), layer.getY(), layer.getWidth(), layer.getHeight());
    }

    public static double toScreen(double artPixels) {
        return artPixels * SCALE;
    }

    public static double toArt(double screenPixels) {
        return screenPixels / SCALE;
    }

    public static void draw(GraphicsContext gc, Layer layer) {
        draw(gc, layer, 0, 0);
    }

    public static void draw(GraphicsContext gc, Layer layer, double moveX, double moveY) {
        gc.drawImage(layer.getPicture(), layer.getX() + toScreen(moveX), layer.getY() + toScreen(moveY),
                layer.getWidth(), layer.getHeight());
    }

    public static void drawLeftPart(GraphicsContext gc, Layer layer, double part) {
        Image picture = layer.getPicture();
        gc.drawImage(picture, 0, 0, picture.getWidth() * part, picture.getHeight(),
                layer.getX(), layer.getY(), layer.getWidth() * part, layer.getHeight());
    }

    public static void drawTopPart(GraphicsContext gc, Layer layer, double left, double top,
                                   double size, double part) {
        Image picture = layer.getPicture();
        gc.drawImage(picture, 0, 0, picture.getWidth(), picture.getHeight() * part,
                left, top, layer.getWidth() * size, layer.getHeight() * size * part);
    }

    public static void drawAt(GraphicsContext gc, Layer layer, double centreX, double centreY,
                              double size, double degrees) {
        gc.save();
        gc.translate(centreX, centreY);
        gc.rotate(degrees);
        gc.scale(size, size);
        gc.drawImage(layer.getPicture(), -layer.getWidth() / 2, -layer.getHeight() / 2,
                layer.getWidth(), layer.getHeight());
        gc.restore();
    }

    public static void draw(GraphicsContext gc, Layer layer, double moveX, double moveY,
                            double pivotX, double pivotY, double grow, double degrees) {
        gc.save();
        gc.translate(toScreen(pivotX + moveX), toScreen(pivotY + moveY));
        gc.rotate(degrees);
        gc.scale(grow, grow);
        gc.translate(-toScreen(pivotX), -toScreen(pivotY));
        draw(gc, layer);
        gc.restore();
    }
}
