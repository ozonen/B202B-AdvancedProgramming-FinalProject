package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.model.fight.Character1;
import chiaroscuro.model.fight.Character2;
import chiaroscuro.model.fight.Character3;
import chiaroscuro.model.fight.Hero;
import chiaroscuro.model.run.Run;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import chiaroscuro.view.Shell;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;

public class SelectState implements GameState {

    private static final double PANEL_WIDTH = 236;
    private static final double PANEL_HEIGHT = 380;
    private static final double PANEL_TOP = 150;
    private static final double PANEL_GAP = 40;

    private final GameStateMachine machine;
    private final CardLibrary library;
    private final Hero[] heroes = { new Character1(), new Character2(), new Character3() };
    private int hovered = -1;

    public SelectState(GameStateMachine machine, CardLibrary library) {
        this.machine = machine;
        this.library = library;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        hovered = -1;
        for (int i = 0; i < heroes.length; i++) {
            if (mouse.isOver(panelX(i), PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT)) {
                hovered = i;
            }
        }
        if (hovered >= 0 && mouse.wasClicked()) {
            Run run = new Run(heroes[hovered], library);
            machine.change(new MapState(machine, run));
        }
    }

    private double panelX(int index) {
        double total = heroes.length * PANEL_WIDTH + (heroes.length - 1) * PANEL_GAP;
        return (960 - total) / 2 + index * (PANEL_WIDTH + PANEL_GAP);
    }

    @Override
    public void draw(GraphicsContext gc) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();
        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, width, height);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Palette.BIG);
        gc.setFill(Palette.TEXT);
        gc.fillText("Chiaroscuro", width / 2, 80);
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.LINE);
        gc.fillText("choose a character", width / 2, 115);
        gc.setTextAlign(TextAlignment.LEFT);

        for (int i = 0; i < heroes.length; i++) {
            paintPanel(gc, heroes[i], panelX(i), i == hovered);
        }
        Hud.hint(gc, "click a character to start");
    }

    private void paintPanel(GraphicsContext gc, Hero hero, double x, boolean hover) {
        double centre = x + PANEL_WIDTH / 2;
        gc.setFill(Palette.PANEL);
        gc.fillRect(x, PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT);
        gc.setStroke(hover ? Palette.HIGHLIGHT : Palette.LINE);
        gc.setLineWidth(2);
        gc.strokeRect(x + 1, PANEL_TOP + 1, PANEL_WIDTH - 2, PANEL_HEIGHT - 2);

        Shell.paint(gc, x + 48, PANEL_TOP + 58, PANEL_WIDTH - 96, 150, Palette.LINE);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Palette.TEXT);
        gc.setFont(Palette.MEDIUM);
        gc.fillText(hero.getName(), centre, PANEL_TOP + 36);
        gc.fillText("flame " + hero.getStartingFlame() + "    hp " + hero.getMaxHp(), centre, PANEL_TOP + 240);
        gc.setFont(Palette.SMALL);
        gc.fillText(hero.getAbilityText(), centre, PANEL_TOP + 280);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
