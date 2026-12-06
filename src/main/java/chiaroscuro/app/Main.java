package chiaroscuro.app;

import chiaroscuro.state.CandleTestState;
import chiaroscuro.state.GameState;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Main extends Application {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        Scene scene = new Scene(new Pane(canvas));

        Keyboard keyboard = new Keyboard(scene);
        GameState firstState = new CandleTestState(WIDTH, HEIGHT);
        GameLoop loop = new GameLoop(canvas.getGraphicsContext2D(), keyboard, firstState);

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