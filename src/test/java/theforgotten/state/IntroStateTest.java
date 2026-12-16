package theforgotten.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntroStateTest {

    @Test
    void wordsAppearOneAfterAnother() {
        String[] words = { "But", "you", "have", "not", "forgotten." };
        double[] starts = IntroState.wordStarts(words, 0.1);
        assertEquals(0, starts[0], 0.0001);
        for (int i = 1; i < starts.length; i++) {
            assertTrue(starts[i] > starts[i - 1]);
        }
    }

    @Test
    void punctuationMakesAPause() {
        String[] words = { "Long", "ago,", "you", "were.", "Then" };
        double[] starts = IntroState.wordStarts(words, 0.1);
        double plainGap = starts[1] - starts[0];
        assertTrue(starts[2] - starts[1] > plainGap);
        assertTrue(starts[4] - starts[3] > starts[2] - starts[1]);
    }
}
