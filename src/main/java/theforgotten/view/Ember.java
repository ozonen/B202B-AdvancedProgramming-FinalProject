package theforgotten.view;

public class Ember {

    private static final double SWAY = 14;

    private double x;
    private double y;
    private final double speedX;
    private final double speedY;
    private final double size;
    private final double lifetime;
    private final double phase;
    private double age;

    public Ember(double x, double y, double speedX, double speedY, double size, double lifetime, double phase) {
        this.x = x;
        this.y = y;
        this.speedX = speedX;
        this.speedY = speedY;
        this.size = size;
        this.lifetime = lifetime;
        this.phase = phase;
    }

    public void update(double seconds) {
        age += seconds;
        x += (speedX + Math.sin(age * 2 + phase) * SWAY) * seconds;
        y -= speedY * seconds;
    }

    public boolean isDead() {
        return age >= lifetime || y < -size * 5;
    }

    public double getHeat() {
        double fadeIn = Math.min(1, age * 2);
        double fadeOut = Math.max(0, 1 - age / lifetime);
        double flicker = 0.75 + 0.25 * Math.sin(age * 11 + phase);
        return fadeIn * fadeOut * flicker;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSize() {
        return size;
    }
}
