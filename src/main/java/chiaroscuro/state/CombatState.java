package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.card.Card;
import chiaroscuro.model.fight.Fight;
import chiaroscuro.model.run.Run;
import chiaroscuro.view.CardPainter;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import chiaroscuro.view.Shell;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.List;

public class CombatState implements GameState {

    private static final double HERO_X = 140;
    private static final double ENEMY_X = 600;
    private static final double FIGHTER_Y = 110;
    private static final double FIGHTER_WIDTH = 200;
    private static final double FIGHTER_HEIGHT = 220;
    private static final double HAND_LEFT = 150;
    private static final double HAND_WIDTH = 650;
    private static final double HAND_Y = 440;
    private static final double BUTTON_X = 820;
    private static final double BUTTON_Y = 560;
    private static final double BUTTON_WIDTH = 110;
    private static final double BUTTON_HEIGHT = 44;

    private final GameStateMachine machine;
    private final Run run;
    private final MapState map;
    private final Fight fight;
    private int hovered = -1;

    public CombatState(GameStateMachine machine, Run run, MapState map) {
        this.machine = machine;
        this.run = run;
        this.map = map;
        this.fight = run.startFight();
    }

    @Override
    public void enter() {
        fight.startTurn();
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (fight.isOver()) {
            if (mouse.wasClicked()) {
                leave();
            }
            return;
        }
        if (keyboard.wasJustPressed(KeyCode.Q)) {
            run.getFlame().burn(1);
        }
        if (keyboard.wasJustPressed(KeyCode.E)) {
            run.getFlame().feed(1);
        }
        if (keyboard.wasJustPressed(KeyCode.SPACE)
                || mouse.clickedOn(BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            fight.endTurn();
            return;
        }
        hovered = cardUnderMouse(mouse);
        if (hovered >= 0 && mouse.wasClicked()) {
            fight.play(hovered);
        }
    }

    private void leave() {
        fight.finish();
        GameState chooseAgain = new SelectState(machine, run.getLibrary());
        if (fight.isLost()) {
            machine.change(new EndState(machine, chooseAgain, "you lost", "your hp reached 0"));
        } else if (run.getMap().isAtTheEnd()) {
            machine.change(new EndState(machine, chooseAgain, "you won", "the boss is defeated"));
        } else {
            Card prize = run.takePrize();
            map.setMessage("reward: " + prize.getName() + " added to deck");
            machine.change(map);
        }
    }

    private int cardUnderMouse(Mouse mouse) {
        int found = -1;
        for (int i = 0; i < fight.getHand().size(); i++) {
            if (mouse.isOver(cardX(i), HAND_Y, cardStep(), CardPainter.HEIGHT)) {
                found = i;
            }
        }
        return found;
    }

    private double cardStep() {
        int count = fight.getHand().size();
        double step = CardPainter.WIDTH + 8;
        if (count > 1 && count * step > HAND_WIDTH) {
            step = (HAND_WIDTH - CardPainter.WIDTH) / (count - 1);
        }
        return step;
    }

    private double cardX(int index) {
        int count = fight.getHand().size();
        double used = (count - 1) * cardStep() + CardPainter.WIDTH;
        return HAND_LEFT + (HAND_WIDTH - used) / 2 + index * cardStep();
    }

    @Override
    public void draw(GraphicsContext gc) {
        int light = fight.getLight();
        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        Shell.paint(gc, HERO_X, FIGHTER_Y, FIGHTER_WIDTH, FIGHTER_HEIGHT, Palette.LINE);
        Shell.paint(gc, ENEMY_X, FIGHTER_Y, FIGHTER_WIDTH, FIGHTER_HEIGHT, Palette.LINE);

        double heroCentre = HERO_X + FIGHTER_WIDTH / 2;
        double enemyCentre = ENEMY_X + FIGHTER_WIDTH / 2;
        Hud.label(gc, "intent: " + fight.getEnemyIntent().describe(light), enemyCentre, FIGHTER_Y - 12, Palette.HIGHLIGHT);
        Hud.label(gc, fight.getHero().getName(), heroCentre, 360);
        Hud.health(gc, fight.getHero(), HERO_X, 372, FIGHTER_WIDTH);
        Hud.label(gc, fight.getEnemy().getName(), enemyCentre, 360);
        Hud.health(gc, fight.getEnemy(), ENEMY_X, 372, FIGHTER_WIDTH);

        Hud.flame(gc, fight.getFlame(), 20, 30);
        Hud.label(gc, "turn " + fight.getTurn() + "   draw " + fight.getDrawPileSize()
                + "   discard " + fight.getDiscardPileSize(), 760, 30);
        Hud.label(gc, fight.getNews(), 480, 70);

        paintHand(gc, light);
        paintEnergy(gc);
        paintButton(gc);
        if (fight.isOver()) {
            paintResult(gc);
        }
    }

    private void paintHand(GraphicsContext gc, int light) {
        List<Card> hand = fight.getHand();
        for (int i = 0; i < hand.size(); i++) {
            if (i != hovered) {
                CardPainter.paint(gc, hand.get(i), cardX(i), HAND_Y, light, fight.canPlay(hand.get(i)));
            }
        }
        if (hovered >= 0 && hovered < hand.size()) {
            Card card = hand.get(hovered);
            CardPainter.paint(gc, card, cardX(hovered), HAND_Y - 20, light, fight.canPlay(card));
        }
    }

    private void paintEnergy(GraphicsContext gc) {
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.TEXT);
        gc.fillText("energy " + fight.getEnergy() + "/" + Fight.ENERGY_PER_TURN, 30, 590);
    }

    private void paintButton(GraphicsContext gc) {
        gc.setFill(Palette.PANEL);
        gc.fillRect(BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);
        gc.setStroke(Palette.LINE);
        gc.setLineWidth(1);
        gc.strokeRect(BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);
        Hud.label(gc, "end turn", BUTTON_X + BUTTON_WIDTH / 2, BUTTON_Y + 28);
    }

    private void paintResult(GraphicsContext gc) {
        String text = fight.isWon() ? fight.getEnemy().getName() + " defeated" : "you were defeated";
        Hud.label(gc, text + "  (click to continue)", 480, 250, Palette.HIGHLIGHT);
    }
}
