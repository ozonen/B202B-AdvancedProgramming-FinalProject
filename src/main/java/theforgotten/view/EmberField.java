package theforgotten.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;

public class EmberField {

    public static final int COUNT = 110;
    private static final int SPARK_SIZE = 32;

    private final double width;
    private final double height;
    private final Random random = new Random();
    private final ArrayList<Ember> embers = new ArrayList<>();
    private Image spark;

    public EmberField(double width, double height) {
        this.width = width;
        this.height = height;
        for (int i = 0; i < COUNT; i++) {
            embers.add(newEmber(random.nextDouble() * height));
        }
    }

    private Ember newEmber(double startY) {
        double x = random.nextDouble() * width;
        double speedX = random.nextDouble() * 20 - 10;
        double speedY = 30 + random.nextDouble() * 80;
        double size = 1.5 + random.nextDouble() * 2.5;
        double lifetime = 3 + random.nextDouble() * 6;
        double phase = random.nextDouble() * 6.28;
        return new Ember(x, startY, speedX, speedY, size, lifetime, phase);
    }

    public void update(double seconds) {
        for (int i = 0; i < embers.size(); i++) {
            Ember ember = embers.get(i);
            ember.update(seconds);
            if (ember.isDead()) {
                embers.set(i, newEmber(height + 10));
            }
        }
    }

    public int getCount() {
        return embers.size();
    }

    public void draw(GraphicsContext gc) {
        if (spark == null) {
            spark = paintSpark();
        }
        for (Ember ember : embers) {
            double size = ember.getSize();
            double sparkWidth = size * 8;
            double sparkHeight = size * 12;
            gc.setGlobalAlpha(ember.getHeat());
            gc.drawImage(spark, ember.getX() - sparkWidth / 2, ember.getY() - sparkHeight / 3, sparkWidth, sparkHeight);
        }
        gc.setGlobalAlpha(1);
    }

    private Image paintSpark() {
        WritableImage image = new WritableImage(SPARK_SIZE, SPARK_SIZE);
        PixelWriter writer = image.getPixelWriter();
        double middle = SPARK_SIZE / 2.0;
        for (int y = 0; y < SPARK_SIZE; y++) {
            for (int x = 0; x < SPARK_SIZE; x++) {
                double dx = (x + 0.5 - middle) / middle;
                double dy = (y + 0.5 - middle) / middle;
                double distance = Math.sqrt(dx * dx + dy * dy);
                double glow = Math.max(0, 1 - distance);
                double core = Math.max(0, 1 - distance * 5);
                double alpha = Math.min(1, glow * glow * 0.5 + core);
                writer.setColor(x, y, Color.rgb(255, 90 + (int) (130 * core), 30 + (int) (110 * core), alpha));
            }
        }
        return image;
    }
}
