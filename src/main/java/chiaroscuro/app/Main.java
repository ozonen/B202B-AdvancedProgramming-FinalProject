package chiaroscuro.app;

import chiaroscuro.model.Settings;
import chiaroscuro.model.card.CardFileException;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.state.EndState;
import chiaroscuro.state.GameStateMachine;
import chiaroscuro.state.MenuState;
import chiaroscuro.view.Art;
import javafx.application.Application;
import javafx.scene.ImageCursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 720;
    private static final String CARD_FILE = "data/cards.csv";
    private static final double CURSOR_TIP_X = 0.14;
    private static final double CURSOR_TIP_Y = 0.03;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        Scene scene = new Scene(new Pane(canvas));
        Image pointer = Art.load("/art/map/Cursor.png").getPicture();
        scene.setCursor(new ImageCursor(pointer, pointer.getWidth() * CURSOR_TIP_X, pointer.getHeight() * CURSOR_TIP_Y));

        Keyboard keyboard = new Keyboard(scene);
        Mouse mouse = new Mouse(scene);
        GameStateMachine machine = new GameStateMachine();
        machine.setSettings(new Settings());

        CardLibrary library = new CardLibrary();
        try {
            library.load(CARD_FILE);
            MenuState menu = new MenuState(machine, library);
            machine.setHome(menu);
            machine.change(menu);
        } catch (CardFileException e) {
            machine.change(new EndState(machine, null, "card file error", e.getMessage()));
        } catch (IOException e) {
            machine.change(new EndState(machine, null, "card file missing", "could not read " + CARD_FILE));
        }

        GameLoop loop = new GameLoop(canvas.getGraphicsContext2D(), keyboard, mouse, machine);

        stage.setTitle("The Forgotten");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        loop.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
