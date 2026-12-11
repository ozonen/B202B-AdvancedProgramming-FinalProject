package chiaroscuro.model.world;

public enum Tile {
    FLOOR('.', false),
    WALL('#', true),
    DOOR('D', false);

    private final char symbol;
    private final boolean solid;

    Tile(char symbol, boolean solid) {
        this.symbol = symbol;
        this.solid = solid;
    }

    public static Tile fromSymbol(char symbol) {
        for (Tile tile : values()) {
            if (tile.symbol == symbol) {
                return tile;
            }
        }
        throw new IllegalArgumentException("No tile is drawn as '" + symbol + "'");
    }

    public boolean isSolid() {
        return solid;
    }
}