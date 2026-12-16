package theforgotten.model.run;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunMapTest {

    @Test
    void theMapFollowsTheSketch() {
        RunMap map = new RunMap(new Random(5));
        assertEquals(5, map.getRows());
        assertEquals(1, map.countInRow(0));
        assertEquals(3, map.countInRow(1));
        assertEquals(2, map.countInRow(2));
        assertEquals(2, map.countInRow(3));
        assertEquals(1, map.countInRow(4));
    }

    @Test
    void everyMapHasExactlyOneHealthRoom() {
        for (int seed = 0; seed < 50; seed++) {
            RunMap map = new RunMap(new Random(seed));
            int health = 0;
            for (MapNode node : map.getNodes()) {
                if (node.getKind().equals(MapNode.HEALTH)) {
                    health++;
                    assertTrue(node.getRow() >= 1 && node.getRow() <= 3);
                }
            }
            assertEquals(1, health);
        }
    }

    @Test
    void youCanOnlyClimbOneRowAtATime() {
        RunMap map = new RunMap(new Random(5));
        MapNode oneUp = null;
        MapNode twoUp = null;
        for (MapNode node : map.getNodes()) {
            if (node.getRow() == 1) {
                oneUp = node;
            }
            if (node.getRow() == 2) {
                twoUp = node;
            }
        }
        assertTrue(map.canTravelTo(oneUp));
        assertFalse(map.canTravelTo(twoUp));
    }

    @Test
    void youSeeTheNextRowAndTheBoss() {
        RunMap map = new RunMap(new Random(5));
        for (MapNode node : map.getNodes()) {
            boolean shouldSee = node.getRow() <= 1 || node.getKind().equals(MapNode.BOSS);
            assertEquals(shouldSee, map.canSee(node));
        }
    }
}
