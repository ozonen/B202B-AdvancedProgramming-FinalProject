package theforgotten.model.history;

import java.io.IOException;

public class HistorySaver implements Runnable {

    private final RunHistory history;
    private final RunResult result;

    public HistorySaver(RunHistory history, RunResult result) {
        this.history = history;
        this.result = result;
    }

    @Override
    public void run() {
        try {
            history.save(result);
        } catch (IOException e) {
            System.err.println("could not save the run: " + e.getMessage());
        }
    }
}
