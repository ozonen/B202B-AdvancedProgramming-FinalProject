package chiaroscuro.view;

import chiaroscuro.model.world.Room;
import javafx.scene.canvas.GraphicsContext;

public final class RoomPainter {

    private static final double SIZE = Room.TILE_SIZE;

    private RoomPainter() {
    }

    public static void paint(GraphicsContext gc, Room room) {
        for (int row = 0; row < room.getRows(); row++) {
            for (int col = 0; col < room.getColumns(); col++) {
                double x = col * SIZE;
                double y = row * SIZE;
                switch (room.getTile(col, row)) {
                    case FLOOR -> paintFloor(gc, x, y);
                    case WALL -> paintWall(gc, x, y);
                    case DOOR -> paintDoor(gc, x, y);
                }
            }
        }
    }

    private static void paintFloor(GraphicsContext gc, double x, double y) {
        gc.setFill(Palette.INK);
        gc.fillRect(x, y, SIZE, SIZE);
        gc.setStroke(Palette.fade(Palette.ASH, 0.5));
        gc.strokeRect(x + 0.5, y + 0.5, SIZE - 1, SIZE - 1);
    }

    private static void paintWall(GraphicsContext gc, double x, double y) {
        gc.setFill(Palette.ASH);
        gc.fillRect(x, y, SIZE, SIZE);
        gc.setStroke(Palette.INK);
        gc.strokeLine(x, y + SIZE / 2 + 0.5, x + SIZE, y + SIZE / 2 + 0.5);
    }

    private static void paintDoor(GraphicsContext gc, double x, double y) {
        gc.setFill(Palette.INK);
        gc.fillRect(x, y, SIZE, SIZE);
        gc.setStroke(Palette.BONE);
        gc.strokeRect(x + 4.5, y + 4.5, SIZE - 9, SIZE - 9);
    }
}