package chiaroscuro.app;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

public class Keyboard {

    private final Set<KeyCode> held = new HashSet<>();

    public Keyboard(Scene scene) {
        scene.setOnKeyPressed(event -> held.add(event.getCode()));
        scene.setOnKeyReleased(event -> held.remove(event.getCode()));
    }

    public boolean isHeld(KeyCode key) {
        return held.contains(key);
    }
}