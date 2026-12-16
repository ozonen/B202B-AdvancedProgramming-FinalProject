package theforgotten.model.history;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class RunHistory {

    private final String path;
    private final ArrayList<RunResult> results = new ArrayList<>();

    public RunHistory(String path) {
        this.path = path;
    }

    public synchronized void add(RunResult result) {
        results.add(result);
    }

    public synchronized int countRuns() {
        return results.size();
    }

    public synchronized int countWins() {
        int wins = 0;
        for (RunResult result : results) {
            if (result.isWon()) {
                wins++;
            }
        }
        return wins;
    }

    public synchronized ArrayList<RunResult> getLatest(int count) {
        ArrayList<RunResult> latest = new ArrayList<>();
        for (int i = results.size() - 1; i >= 0 && latest.size() < count; i--) {
            latest.add(results.get(i));
        }
        return latest;
    }

    public void load() throws IOException {
        if (!new File(path).exists()) {
            return;
        }
        BufferedReader reader = new BufferedReader(new FileReader(path));
        try {
            String line = reader.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    add(RunResult.fromLine(line));
                }
                line = reader.readLine();
            }
        } finally {
            reader.close();
        }
    }

    public synchronized void save(RunResult result) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(path, true));
        try {
            writer.write(result.toLine());
            writer.newLine();
        } finally {
            writer.close();
        }
    }
}
