package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.card.CardLibrary;
import theforgotten.view.Art;
import theforgotten.view.EmberField;
import theforgotten.view.Hud;
import theforgotten.view.Layer;
import theforgotten.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.ArrayList;

public class IntroState implements GameState {

    private static final String[][] PAGES = {
            {
                    "Long ago, you were the sworn protector of the Town of Forlorn."
            },
            {
                    "But in a single night, a demon host came forth from the far woods, and the city fell. "
                            + "None who lived could say what had befallen it",
                    "You were not there to defend it. When at last you returned, you found naught but ash and death.",
                    "No other city or kingdom grieved for Lordflorn. It was simply forgotten."
            },
            {
                    "But you have not forgotten.",
                    "Now you have found the traces of the evil in the woods. You must end it, and avenge your people."
            }
    };
    private static final int LAST_SLIDE = 2;
    private static final double[] WORD_TIME = { 0.22, 0.12, 0.3 };
    private static final double COMMA_PAUSE = 2;
    private static final double STOP_PAUSE = 5;
    private static final double FADE = 0.6;
    private static final double RISE = 8;
    private static final double TEXT_CENTRE_X = 480;
    private static final double TEXT_CENTRE_Y = 172;
    private static final double TEXT_WIDTH = 600;
    private static final double LINE_HEIGHT = 34;
    private static final double SPACE = 7;
    private static final Color FIRE = Color.web("#FF8A3D");
    private static final Color GLOW = Color.web("#8FD07A");

    private final GameStateMachine machine;
    private final CardLibrary library;
    private final int slide;
    private final Layer background;
    private final Layer frame = Art.load("/art/intro/TextFrame.png");
    private final EmberField embers;
    private final ArrayList<String> words = new ArrayList<>();
    private final ArrayList<Double> wordX = new ArrayList<>();
    private final ArrayList<Double> wordY = new ArrayList<>();
    private double[] starts;
    private int page;
    private double time;

    public IntroState(GameStateMachine machine, CardLibrary library, int slide) {
        this.machine = machine;
        this.library = library;
        this.slide = slide;
        background = Art.load("/art/intro/BackgroundOpeningSlide" + (slide + 1) + ".png");
        if (slide == 1) {
            embers = new EmberField(Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);
        } else {
            embers = null;
        }
        openPage(0);
    }

    private void openPage(int number) {
        page = number;
        time = 0;
        String[] split = PAGES[slide][page].split(" ");
        starts = wordStarts(split, WORD_TIME[slide]);
        placeWords(split);
    }

    public static double[] wordStarts(String[] split, double wordTime) {
        double[] result = new double[split.length];
        double clock = 0;
        for (int i = 0; i < split.length; i++) {
            result[i] = clock;
            clock = clock + wordTime;
            if (split[i].endsWith(",")) {
                clock = clock + wordTime * COMMA_PAUSE;
            } else if (split[i].endsWith(".")) {
                clock = clock + wordTime * STOP_PAUSE;
            }
        }
        return result;
    }

    private void placeWords(String[] split) {
        words.clear();
        wordX.clear();
        wordY.clear();
        Text measure = new Text();
        measure.setFont(Palette.MEDIUM);

        ArrayList<Integer> lineStarts = new ArrayList<>();
        ArrayList<Double> lineWidths = new ArrayList<>();
        double[] widths = new double[split.length];
        double lineWidth = 0;
        lineStarts.add(0);
        for (int i = 0; i < split.length; i++) {
            measure.setText(split[i]);
            widths[i] = measure.getLayoutBounds().getWidth();
            if (lineWidth > 0 && lineWidth + SPACE + widths[i] > TEXT_WIDTH) {
                lineWidths.add(lineWidth);
                lineStarts.add(i);
                lineWidth = 0;
            }
            if (lineWidth > 0) {
                lineWidth = lineWidth + SPACE;
            }
            lineWidth = lineWidth + widths[i];
        }
        lineWidths.add(lineWidth);

        double top = TEXT_CENTRE_Y - (lineStarts.size() - 1) * LINE_HEIGHT / 2;
        for (int line = 0; line < lineStarts.size(); line++) {
            int end = split.length;
            if (line + 1 < lineStarts.size()) {
                end = lineStarts.get(line + 1);
            }
            double x = TEXT_CENTRE_X - lineWidths.get(line) / 2;
            for (int i = lineStarts.get(line); i < end; i++) {
                words.add(split[i]);
                wordX.add(x);
                wordY.add(top + line * LINE_HEIGHT);
                x = x + widths[i] + SPACE;
            }
        }
    }

    private boolean isPageShown() {
        return time >= starts[starts.length - 1] + FADE;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        time = time + seconds;
        if (embers != null) {
            embers.update(seconds);
        }
        if (keyboard.wasJustPressed(KeyCode.ESCAPE)) {
            machine.change(new SelectState(machine, library));
        } else if (mouse.wasClicked() || keyboard.wasJustPressed(KeyCode.SPACE)) {
            if (!isPageShown()) {
                time = starts[starts.length - 1] + FADE;
            } else if (page + 1 < PAGES[slide].length) {
                openPage(page + 1);
            } else if (slide + 1 < PAGES.length) {
                machine.change(new IntroState(machine, library, slide + 1));
            } else {
                machine.change(new SelectState(machine, library));
            }
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        if (embers != null) {
            embers.draw(gc);
        }
        if (slide != LAST_SLIDE) {
            Art.draw(gc, frame);
        }

        gc.setFont(Palette.MEDIUM);
        for (int i = 0; i < words.size(); i++) {
            double shown = Math.min(1, Math.max(0, (time - starts[i]) / FADE));
            if (shown > 0) {
                gc.setGlobalAlpha(shown);
                gc.setFill(colourOf(shown));
                gc.fillText(words.get(i), wordX.get(i), wordY.get(i) + RISE * (1 - shown));
            }
        }
        gc.setGlobalAlpha(1);

        if (isPageShown()) {
            Hud.hint(gc, "click to continue    esc to skip");
        }
    }

    private Color colourOf(double shown) {
        if (slide == 1) {
            return FIRE.interpolate(Palette.TEXT, shown);
        }
        if (slide == LAST_SLIDE) {
            return GLOW.interpolate(Palette.TEXT, shown);
        }
        return Palette.TEXT;
    }
}
