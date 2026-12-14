package chiaroscuro.model.flame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlameMeterTest {

    @Test
    void lightLevelsMatchTheThresholds() {
        assertEquals(FlameMeter.PITCH_BLACK, FlameMeter.lightOf(0));
        assertEquals(FlameMeter.PITCH_BLACK, FlameMeter.lightOf(3));
        assertEquals(FlameMeter.DIM, FlameMeter.lightOf(4));
        assertEquals(FlameMeter.DIM, FlameMeter.lightOf(6));
        assertEquals(FlameMeter.BRIGHT, FlameMeter.lightOf(7));
        assertEquals(FlameMeter.BRIGHT, FlameMeter.lightOf(10));
    }

    @Test
    void feedingNeverGoesAboveTen() {
        FlameMeter meter = new FlameMeter(9);
        meter.feed(5);
        assertEquals(10, meter.getFlame());
    }

    @Test
    void burningNeverGoesBelowZero() {
        FlameMeter meter = new FlameMeter(1);
        meter.burn(3);
        assertEquals(0, meter.getFlame());
    }

    @Test
    void listenerHearsTheOldAndNewFlame() {
        FlameMeter meter = new FlameMeter(8);
        RecordingListener listener = new RecordingListener();
        meter.setListener(listener);

        meter.burn(2);

        assertEquals(1, listener.calls);
        assertEquals(8, listener.oldFlame);
        assertEquals(6, listener.newFlame);
    }

    @Test
    void listenerStaysQuietWhenNothingChanges() {
        FlameMeter meter = new FlameMeter(10);
        RecordingListener listener = new RecordingListener();
        meter.setListener(listener);

        meter.feed(1);

        assertEquals(0, listener.calls);
    }

    private static class RecordingListener implements FlameListener {
        int calls = 0;
        int oldFlame;
        int newFlame;

        @Override
        public void flameChanged(int oldFlame, int newFlame) {
            calls++;
            this.oldFlame = oldFlame;
            this.newFlame = newFlame;
        }
    }
}
