package chiaroscuro.state;

public class GameStateMachine {

    private GameState current;

    public void change(GameState next) {
        if (current != null) {
            current.exit();
        }
        current = next;
        current.enter();
    }

    public GameState getCurrent() {
        return current;
    }
}