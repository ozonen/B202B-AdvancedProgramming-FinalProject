package chiaroscuro.model.world;

public class Room {

    public static final int TILE_SIZE = 32;

    private final Tile[][] tiles;

    public Room(String... rows) {
        tiles = new Tile[rows.length][];
        for (int row = 0; row < rows.length; row++) {
            tiles[row] = new Tile[rows[row].length()];
            for (int col = 0; col < rows[row].length(); col++) {
                tiles[row][col] = Tile.fromSymbol(rows[row].charAt(col));
            }
        }
    }

    public int getColumns() {
        return tiles[0].length;
    }

    public int getRows() {
        return tiles.length;
    }

    public double getWidth() {
        return getColumns() * TILE_SIZE;
    }

    public double getHeight() {
        return getRows() * TILE_SIZE;
    }

    public Tile getTile(int col, int row) {
        if (row < 0 || row >= getRows() || col < 0 || col >= getColumns()) {
            return Tile.WALL;
        }
        return tiles[row][col];
    }

    public boolean blocks(double left, double top, double size) {
        double right = left + size - 1;
        double bottom = top + size - 1;
        return isSolidAt(left, top) || isSolidAt(right, top)
                || isSolidAt(left, bottom) || isSolidAt(right, bottom);
    }

    private boolean isSolidAt(double x, double y) {
        int col = (int) Math.floor(x / TILE_SIZE);
        int row = (int) Math.floor(y / TILE_SIZE);
        return getTile(col, row).isSolid();
    }
}