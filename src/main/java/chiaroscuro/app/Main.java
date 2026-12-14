package chiaroscuro.app;

import chiaroscuro.model.card.CardFileException;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.state.EndState;
import chiaroscuro.state.GameStateMachine;
import chiaroscuro.state.SelectState;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 640;
    private static final String CARD_FILE = "data/cards.csv";

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        Scene scene = new Scene(new Pane(canvas));

        Keyboard keyboard = new Keyboard(scene);
        Mouse mouse = new Mouse(scene);
        GameStateMachine machine = new GameStateMachine();

        CardLibrary library = new CardLibrary();
        try {
            library.load(CARD_FILE);
            machine.change(new SelectState(machine, library));
        } catch (CardFileException e) {
            machine.change(new EndState(machine, null, "card file error", e.getMessage()));
        } catch (IOException e) {
            machine.change(new EndState(machine, null, "card file missing", "could not read " + CARD_FILE));
        }

        GameLoop loop = new GameLoop(canvas.getGraphicsContext2D(), keyboard, mouse, machine);

        stage.setTitle("Chiaroscuro");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        loop.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
