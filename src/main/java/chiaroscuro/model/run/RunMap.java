package chiaroscuro.model.run;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RunMap {

    private final List<MapNode> nodes = new ArrayList<>();
    private int rows;
    private MapNode current;

    public RunMap(Random random) {
        addRow(new String[] { MapNode.START }, random);
        addRow(new String[] { MapNode.HEALTH, MapNode.FIGHT, MapNode.FIGHT }, random);
        addRow(new String[] { MapNode.FIGHT, MapNode.SHRINE }, random);
        addRow(new String[] { MapNode.FIGHT, MapNode.FIGHT }, random);
        addRow(new String[] { MapNode.BOSS }, random);
        current = nodes.get(0);
        current.visit();
    }

    private void addRow(String[] kinds, Random random) {
        mix(kinds, random);
        for (int column = 0; column < kinds.length; column++) {
            nodes.add(new MapNode(kinds[column], rows, column));
        }
        rows++;
    }

    private void mix(String[] kinds, Random random) {
        for (int i = kinds.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            String swap = kinds[i];
            kinds[i] = kinds[j];
            kinds[j] = swap;
        }
    }

    public boolean canTravelTo(MapNode node) {
        return node.getRow() == current.getRow() + 1;
    }

    public void travelTo(MapNode node) {
        current = node;
        node.visit();
    }

    public boolean canSee(MapNode node) {
        return node.getRow() <= current.getRow() + 1 || node.getKind().equals(MapNode.BOSS);
    }

    public int countInRow(int row) {
        int count = 0;
        for (MapNode node : nodes) {
            if (node.getRow() == row) {
                count++;
            }
        }
        return count;
    }

    public boolean isAtTheEnd() {
        return current.getRow() == rows - 1;
    }

    public List<MapNode> getNodes() {
        return nodes;
    }

    public MapNode getCurrent() {
        return current;
    }

    public int getRows() {
        return rows;
    }
}
