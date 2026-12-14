package chiaroscuro.model.run;

public class MapNode {

    public static final String START = "start";
    public static final String FIGHT = "fight";
    public static final String ELITE = "elite";
    public static final String PRIZE = "prize";
    public static final String SHRINE = "shrine";
    public static final String BOSS = "boss";

    private final String kind;
    private final int row;
    private final int column;
    private boolean visited;

    public MapNode(String kind, int row, int column) {
        this.kind = kind;
        this.row = row;
        this.column = column;
    }

    public boolean isFight() {
        return kind.equals(FIGHT) || kind.equals(ELITE) || kind.equals(BOSS);
    }

    public void visit() {
        visited = true;
    }

    public boolean isVisited() {
        return visited;
    }

    public String getKind() {
        return kind;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
