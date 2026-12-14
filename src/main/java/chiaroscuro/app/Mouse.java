package chiaroscuro.app;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;

public class Mouse implements EventHandler<MouseEvent> {

    private double x;
    private double y;
    private boolean clicked;

    public Mouse(Scene scene) {
        scene.setOnMouseMoved(this);
        scene.setOnMousePressed(this);
    }

    @Override
    public void handle(MouseEvent event) {
        x = event.getX();
        y = event.getY();
        if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
            clicked = true;
        }
    }

    public boolean isOver(double left, double top, double width, double height) {
        return x >= left && x <= left + width && y >= top && y <= top + height;
    }

    public boolean clickedOn(double left, double top, double width, double height) {
        return clicked && isOver(left, top, width, height);
    }

    public boolean wasClicked() {
        return clicked;
    }

    public void endFrame() {
        clicked = false;
    }
}
