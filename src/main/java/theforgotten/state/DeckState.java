package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.card.Card;
import theforgotten.model.fight.Fight;
import theforgotten.sound.Sound;
import theforgotten.view.CardArt;
import theforgotten.view.Hud;
import theforgotten.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.List;

public class DeckState implements GameState {

    private static final int PER_ROW = 4;
    private static final double CENTRE_X = 480;
    private static final double FIRST_Y = 250;
    private static final double STEP_X = 170;
    private static final double STEP_Y = 225;
    private static final double DARKNESS = 0.88;

    private final GameStateMachine machine;
    private final GameState back;
    private final CardArt cardArt;
    private final List<Card> deck;
    private final Fight fight;
    private int hovered = -1;
    private double time;

    public DeckState(GameStateMachine machine, GameState back, CardArt cardArt, List<Card> deck, Fight fight) {
        this.machine = machine;
        this.back = back;
        this.cardArt = cardArt;
        this.deck = deck;
        this.fight = fight;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        time += seconds;
        if (keyboard.wasJustPressed(KeyCode.ESCAPE) || (time > 0.2 && mouse.wasClicked())) {
            machine.playSound(Sound.CLICK);
            machine.showNow(back);
            return;
        }
        hovered = -1;
        for (int i = 0; i < deck.size(); i++) {
            if (cardArt.isUnder(mouse, cardX(i), cardY(i), 0)) {
                hovered = i;
            }
        }
    }

    private double cardX(int index) {
        int inRow = Math.min(PER_ROW, deck.size() - index / PER_ROW * PER_ROW);
        int column = index % PER_ROW;
        return CENTRE_X + (column - (inRow - 1) / 2.0) * STEP_X;
    }

    private double cardY(int index) {
        return FIRST_Y + index / PER_ROW * STEP_Y;
    }

    private int usesLeft(Card card) {
        if (fight == null) {
            return card.getUsesPerFight();
        }
        return fight.getUsesLeft(card);
    }

    @Override
    public void draw(GraphicsContext gc) {
        back.draw(gc);
        gc.setFill(Color.color(0, 0, 0, DARKNESS));
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Palette.BIG);
        gc.setFill(Palette.TEXT);
        gc.fillText("your deck", CENTRE_X, 90);
        gc.setTextAlign(TextAlignment.LEFT);

        for (int i = 0; i < deck.size(); i++) {
            Card card = deck.get(i);
            cardArt.draw(gc, card, cardX(i), cardY(i), 0, i == hovered, true, usesLeft(card));
        }
        Hud.hint(gc, "click or press Esc to go back");
    }
}
