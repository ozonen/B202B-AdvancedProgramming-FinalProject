package theforgotten.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsTest {

    @Test
    void volumeStaysBetweenZeroAndOne() {
        Settings settings = new Settings();
        settings.setVolume(Settings.MUSIC, 1.7);
        assertEquals(1.0, settings.getVolume(Settings.MUSIC));
        settings.setVolume(Settings.EFFECTS, -0.3);
        assertEquals(0.0, settings.getVolume(Settings.EFFECTS));
    }

    @Test
    void theDotsStartWhereTheyAreDrawn() {
        Settings settings = new Settings();
        assertEquals(0.5, settings.getVolume(Settings.SOUND));
        assertEquals(3, settings.getCount());
    }
}
