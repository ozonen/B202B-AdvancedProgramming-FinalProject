package theforgotten.model.history;

public class RunResult {

    public static final String WON = "won";
    public static final String LOST = "lost";

    private final String hero;
    private final String outcome;
    private final int fightsWon;
    private final int hpLeft;

    public RunResult(String hero, String outcome, int fightsWon, int hpLeft) {
        this.hero = hero;
        this.outcome = outcome;
        this.fightsWon = fightsWon;
        this.hpLeft = hpLeft;
    }

    public static RunResult fromLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("a run line needs 4 parts: " + line);
        }
        return new RunResult(parts[0].trim(), parts[1].trim(),
                Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim()));
    }

    public String toLine() {
        return hero + "," + outcome + "," + fightsWon + "," + hpLeft;
    }

    public boolean isWon() {
        return outcome.equals(WON);
    }

    public String getHero() {
        return hero;
    }

    public int getFightsWon() {
        return fightsWon;
    }

    public int getHpLeft() {
        return hpLeft;
    }

    public String describe() {
        return hero + " " + outcome + " after " + fightsWon + " fights";
    }
}
