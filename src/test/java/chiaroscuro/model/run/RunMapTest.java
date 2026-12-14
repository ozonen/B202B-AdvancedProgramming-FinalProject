package chiaroscuro.model.run;

import chiaroscuro.model.flame.FlameMeter;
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
    void theLightDecidesHowFarYouSee() {
        RunMap map = new RunMap(new Random(5));
        MapNode far = null;
        MapNode near = null;
        for (MapNode node : map.getNodes()) {
            if (node.getRow() == 1) {
                near = node;
            }
            if (node.getRow() == 3) {
                far = node;
            }
        }
        assertTrue(map.canSee(far, FlameMeter.BRIGHT));
        assertTrue(map.canSee(near, FlameMeter.DIM));
        assertFalse(map.canSee(far, FlameMeter.DIM));
        assertFalse(map.canSee(near, FlameMeter.PITCH_BLACK));
    }
}
