package chiaroscuro.model.card;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CardLibraryTest {

    @Test
    void everyCharacterStartsWithTenCards() throws IOException, CardFileException {
        CardLibrary library = new CardLibrary();
        library.load("data/cards.csv");

        assertEquals(10, library.getDeck("character1").size());
        assertEquals(10, library.getDeck("character2").size());
        assertEquals(10, library.getDeck("character3").size());
        assertTrue(library.getDeck("prize").size() > 0);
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
