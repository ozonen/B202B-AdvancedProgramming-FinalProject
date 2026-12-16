package theforgotten.model.history;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunHistoryTest {

    @TempDir
    File folder;

    @Test
    void aRunTurnsIntoALineAndBack() {
        RunResult result = new RunResult("Knight", RunResult.WON, 4, 23);
        RunResult again = RunResult.fromLine(result.toLine());

        assertEquals("Knight", again.getHero());
        assertTrue(again.isWon());
        assertEquals(4, again.getFightsWon());
        assertEquals(23, again.getHpLeft());
    }

    @Test
    void aBrokenLineIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> RunResult.fromLine("Knight,won"));
        assertThrows(IllegalArgumentException.class, () -> RunResult.fromLine("Knight,won,four,23"));
    }

    @Test
    void savedRunsAreThereNextTime() throws IOException {
        String path = new File(folder, "run_history.txt").getPath();
        RunHistory first = new RunHistory(path);
        first.save(new RunResult("Thief", RunResult.LOST, 2, 0));
        first.save(new RunResult("Sorcerer", RunResult.WON, 4, 17));

        RunHistory second = new RunHistory(path);
        second.load();

        assertEquals(2, second.countRuns());
        assertEquals(1, second.countWins());
        assertEquals("Sorcerer", second.getLatest(1).get(0).getHero());
    }

    @Test
    void twoThreadsCanAddAtTheSameTime() throws InterruptedException {
        RunHistory history = new RunHistory("unused.txt");
        Thread one = new Thread(new Adder(history, RunResult.WON));
        Thread two = new Thread(new Adder(history, RunResult.LOST));
        one.start();
        two.start();
        one.join();
        two.join();

        assertEquals(2 * Adder.TIMES, history.countRuns());
        assertEquals(Adder.TIMES, history.countWins());
    }

    @Test
    void theSaverThreadWritesTheFile() throws InterruptedException, IOException {
        String path = new File(folder, "saved.txt").getPath();
        RunHistory history = new RunHistory(path);
        Thread saver = new Thread(new HistorySaver(history, new RunResult("Knight", RunResult.LOST, 1, 0)));
        saver.start();
        saver.join();

        RunHistory loaded = new RunHistory(path);
        Thread loader = new Thread(new HistoryLoader(loaded));
        loader.start();
        loader.join();
        assertEquals(1, loaded.countRuns());
    }

    private static class Adder implements Runnable {

        static final int TIMES = 5000;
        private final RunHistory history;
        private final String outcome;

        Adder(RunHistory history, String outcome) {
            this.history = history;
            this.outcome = outcome;
        }

        @Override
        public void run() {
            for (int i = 0; i < TIMES; i++) {
                history.add(new RunResult("Knight", outcome, 0, 0));
            }
        }
    }
}
