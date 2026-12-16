package theforgotten.model.card;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class CardLibraryTest {

    private int count(List<Card> deck, String name) {
        int found = 0;
        for (Card card : deck) {
            if (card.getName().equals(name)) {
                found++;
            }
        }
        return found;
    }

    @Test
    void everyHeroStartsWithEightCards() throws IOException, CardFileException {
        CardLibrary library = new CardLibrary();
        library.load("data/cards.csv");

        List<Card> knight = library.getDeck("Knight");
        assertEquals(8, knight.size());
        assertEquals(3, count(knight, "Attack"));
        assertEquals(3, count(knight, "Block"));

        List<Card> sorcerer = library.getDeck("Sorcerer");
        assertEquals(8, sorcerer.size());
        assertEquals(2, count(sorcerer, "Attack"));
        assertEquals(2, count(sorcerer, "Block"));
        assertEquals(2, count(sorcerer, "Mana"));

        List<Card> thief = library.getDeck("Thief");
        assertEquals(8, thief.size());
        assertEquals(5, count(thief, "Attack"));
        assertEquals(1, count(thief, "Block"));
    }

    @Test
    void onlyUniqueCardsHaveTwoUsesPerFight() throws IOException, CardFileException {
        CardLibrary library = new CardLibrary();
        library.load("data/cards.csv");

        for (Card card : library.getDeck("Knight")) {
            if (card.getName().equals("Attack") || card.getName().equals("Block")) {
                assertEquals(0, card.getUsesPerFight());
            } else {
                assertEquals(2, card.getUsesPerFight());
            }
        }
    }

    @Test
    void aBrokenLineIsReportedWithItsNumber() throws IOException {
        CardLibrary library = new CardLibrary();
        try {
            library.load("src/test/resources/broken-cards.csv");
            fail("a broken file should not load");
        } catch (CardFileException e) {
            assertEquals(3, e.getLineNumber());
        }
    }
}
