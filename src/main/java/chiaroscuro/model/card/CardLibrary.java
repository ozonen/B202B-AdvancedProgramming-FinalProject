package chiaroscuro.model.card;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardLibrary {

    private static final int COLUMNS = 7;

    private final Map<String, List<Card>> decks = new HashMap<>();

    public void load(String fileName) throws IOException, CardFileException {
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        try {
            reader.readLine();
            int lineNumber = 1;
            String line = reader.readLine();
            while (line != null) {
                lineNumber++;
                if (!line.trim().isEmpty()) {
                    readLine(line, lineNumber);
                }
                line = reader.readLine();
            }
        } finally {
            reader.close();
        }
    }

    private void readLine(String line, int lineNumber) throws CardFileException {
        String[] parts = line.split(",");
        if (parts.length != COLUMNS) {
            throw new CardFileException("expected " + COLUMNS + " values but found " + parts.length, lineNumber);
        }
        String owner = parts[0].trim();
        String kind = parts[1].trim();
        String name = parts[2].trim();
        try {
            int cost = Integer.parseInt(parts[3].trim());
            int power = Integer.parseInt(parts[4].trim());
            int flame = Integer.parseInt(parts[5].trim());
            int copies = Integer.parseInt(parts[6].trim());

            Card card = makeCard(kind, name, cost, power, flame, lineNumber);
            List<Card> deck = decks.get(owner);
            if (deck == null) {
                deck = new ArrayList<>();
                decks.put(owner, deck);
            }
            for (int i = 0; i < copies; i++) {
                deck.add(card);
            }
        } catch (NumberFormatException e) {
            throw new CardFileException("cost, power, flame and copies must be whole numbers", lineNumber);
        }
    }

    private Card makeCard(String kind, String name, int cost, int power, int flame, int lineNumber)
            throws CardFileException {
        switch (kind) {
            case "attack":
                return new AttackCard(name, cost, power, flame);
            case "guard":
                return new GuardCard(name, cost, power, flame);
            case "kindle":
                return new KindleCard(name, cost, power, flame);
            case "shadow":
                return new ShadowCard(name, cost, power, flame);
            default:
                throw new CardFileException("unknown card kind '" + kind + "'", lineNumber);
        }
    }

    public List<Card> getDeck(String owner) {
        List<Card> deck = decks.get(owner);
        if (deck == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(deck);
    }
}
