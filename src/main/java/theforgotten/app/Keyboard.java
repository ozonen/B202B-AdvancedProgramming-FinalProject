package theforgotten.app;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

public class Keyboard implements EventHandler<KeyEvent> {

    private final Set<KeyCode> held = new HashSet<>();
    private final Set<KeyCode> justPressed = new HashSet<>();

    public Keyboard(Scene scene) {
        scene.setOnKeyPressed(this);
        scene.setOnKeyReleased(this);
    }

    @Override
    public void handle(KeyEvent event) {
        KeyCode key = event.getCode();
        if (event.getEventType() == KeyEvent.KEY_PRESSED) {
            if (!held.contains(key)) {
                justPressed.add(key);
            }
            held.add(key);
        } else {
            held.remove(key);
        }
    }

    public boolean wasJustPressed(KeyCode key) {
        return justPressed.contains(key);
    }

    public void endFrame() {
        justPressed.clear();
    }
}
