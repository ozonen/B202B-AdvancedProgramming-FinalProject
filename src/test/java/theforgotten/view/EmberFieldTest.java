package theforgotten.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmberFieldTest {

    @Test
    void emberRisesAndBurnsOut() {
        Ember ember = new Ember(100, 300, 0, 40, 2, 5, 0);
        ember.update(2);
        assertTrue(ember.getY() < 300);
        assertFalse(ember.isDead());
        ember.update(3);
        assertTrue(ember.isDead());
        assertEquals(0.0, ember.getHeat());
    }

    @Test
    void burntOutEmbersAreReplaced() {
        EmberField field = new EmberField(960, 720);
        for (int i = 0; i < 600; i++) {
            field.update(0.05);
        }
        assertEquals(EmberField.COUNT, field.getCount());
    }
}
