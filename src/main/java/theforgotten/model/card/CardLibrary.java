package theforgotten.model.card;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardLibrary {

    private static final int COLUMNS = 9;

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
            int extra = Integer.parseInt(parts[5].trim());
            int copies = Integer.parseInt(parts[6].trim());
            int uses = Integer.parseInt(parts[7].trim());

            Card card = makeCard(kind, name, cost, power, extra, lineNumber);
            card.setUsesPerFight(uses);
            card.setPicture(parts[8].trim());
            List<Card> deck = decks.get(owner);
            if (deck == null) {
                deck = new ArrayList<>();
                decks.put(owner, deck);
            }
            for (int i = 0; i < copies; i++) {
                deck.add(card);
            }
        } catch (NumberFormatException e) {
            throw new CardFileException("cost, power, extra, copies and uses must be whole numbers", lineNumber);
        }
    }

    private Card makeCard(String kind, String name, int cost, int power, int extra, int lineNumber)
            throws CardFileException {
        switch (kind) {
            case "attack":
                return new AttackCard(name, cost, power, extra);
            case "block":
                return new BlockCard(name, cost, power, extra);
            case "bash":
                return new BashCard(name, cost, power, extra);
            case "fortify":
                return new FortifyCard(name, cost, power, extra);
            case "drain":
                return new DrainCard(name, cost, power, extra);
            case "mana":
                return new ManaCard(name, cost, power, extra);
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
