package theforgotten.model.run;

import theforgotten.model.card.CardFileException;
import theforgotten.model.card.CardLibrary;
import theforgotten.model.fight.Knight;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RunTest {

    private Run newRun() throws IOException, CardFileException {
        CardLibrary library = new CardLibrary();
        library.load("data/cards.csv");
        return new Run(new Knight(), library);
    }

    @Test
    void theHealthRoomHealsThirtyPercent() throws IOException, CardFileException {
        Run run = newRun();
        run.getHero().loseHp(40);
        assertEquals(19, run.rest());
        assertEquals(45, run.getHero().getHp());
    }
}
