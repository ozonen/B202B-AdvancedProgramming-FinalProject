package chiaroscuro.state;

public class GameStateMachine {

    private GameState current;

    public void change(GameState next) {
        current = next;
        current.enter();
    }

    public GameState getCurrent() {
        return current;
    }
}
