package theforgotten.model.history;

import java.io.IOException;

public class HistoryLoader implements Runnable {

    private final RunHistory history;

    public HistoryLoader(RunHistory history) {
        this.history = history;
    }

    @Override
    public void run() {
        try {
            history.load();
        } catch (IOException e) {
            System.err.println("could not read the run history: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("broken line in the run history: " + e.getMessage());
        }
    }
}
