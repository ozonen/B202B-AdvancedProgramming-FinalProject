package chiaroscuro.model.world;

public class Bearer {

    public static final double SIZE = 22;
    private static final double SPEED = 200;

    private double x;
    private double y;

    public Bearer(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void walk(double stepX, double stepY, double seconds, Room room) {
        double nextX = x + stepX * SPEED * seconds;
        if (!room.blocks(nextX, y, SIZE)) {
            x = nextX;
        }

        double nextY = y + stepY * SPEED * seconds;
        if (!room.blocks(x, nextY, SIZE)) {
            y = nextY;
        }
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getCentreX() {
        return x + SIZE / 2;
    }

    public double getCentreY() {
        return y + SIZE / 2;
    }
}