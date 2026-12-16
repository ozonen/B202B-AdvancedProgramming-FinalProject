package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.card.Card;
import chiaroscuro.model.fight.Enemy;
import chiaroscuro.model.fight.Fight;
import chiaroscuro.model.fight.Hero;
import chiaroscuro.model.fight.Intent;
import chiaroscuro.model.run.MapNode;
import chiaroscuro.model.run.Run;
import chiaroscuro.view.CardArt;
import chiaroscuro.view.FightScene;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.List;

public class CombatState implements GameState {

    private static final double HAND_X = 480;
    private static final double HAND_Y = 513;
    private static final double CARD_STEP = 146;
    private static final double CARD_DROP = 7;
    private static final double CARD_TILT = 9;
    private static final double BUTTON_X = 500;
    private static final double BUTTON_Y = 655;
    private static final double BUTTON_WIDTH = 120;
    private static final double BUTTON_HEIGHT = 44;
    private static final double AUTO_END_PAUSE = 0.4;
    private static final double INTENT_X = 492;
    private static final double INTENT_Y = 140;

    private final GameStateMachine machine;
    private final Run run;
    private final MapState map;
    private final Fight fight;
    private final FightScene scene;
    private final CardArt cardArt;
    private int hovered = -1;
    private boolean buttonHovered;
    private int hpBeforeHit;
    private double autoEndTime = -1;

    public CombatState(GameStateMachine machine, Run run, MapState map) {
        this.machine = machine;
        this.run = run;
        this.map = map;
        this.fight = run.startFight();
        boolean boss = run.getMap().getCurrent().getKind().equals(MapNode.BOSS);
        this.scene = new FightScene(run.getHero().getName(), boss);
        this.cardArt = new CardArt(run.getHero().getName(), run.getDeck());
    }

    @Override
    public void enter() {
        fight.startTurn();
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        scene.update(seconds);
        if (keyboard.wasJustPressed(KeyCode.ESCAPE) && !fight.isOver()) {
            machine.showNow(new PauseState(machine, this));
            return;
        }
        if (scene.strikesNow()) {
            finishEnemyTurn();
        }
        if (scene.isSwinging()) {
            return;
        }
        if (fight.isOver()) {
            if (mouse.wasClicked()) {
                leave();
            }
            return;
        }
        if (autoEndTime >= 0) {
            autoEndTime += seconds;
            if (autoEndTime >= AUTO_END_PAUSE) {
                startEnemyTurn();
            }
            return;
        }
        buttonHovered = mouse.isOver(BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);
        if (keyboard.wasJustPressed(KeyCode.SPACE) || (buttonHovered && mouse.wasClicked())) {
            startEnemyTurn();
            return;
        }
        hovered = cardUnderMouse(mouse);
        if (hovered >= 0 && mouse.wasClicked()) {
            playCard(hovered);
        }
    }

    private void playCard(int index) {
        Enemy enemy = fight.getEnemy();
        int hpBefore = enemy.getHp();
        int blockBefore = enemy.getBlock();
        if (!fight.play(index)) {
            return;
        }
        hovered = -1;
        if (enemy.getHp() < hpBefore || enemy.getBlock() < blockBefore) {
            scene.showEnemyHit(hpBefore - enemy.getHp());
        }
        if (!fight.isOver() && !canPlayAnyCard()) {
            autoEndTime = 0;
        }
    }

    private boolean canPlayAnyCard() {
        for (Card card : fight.getHand()) {
            if (fight.canPlay(card)) {
                return true;
            }
        }
        return false;
    }

    private void startEnemyTurn() {
        autoEndTime = -1;
        hovered = -1;
        buttonHovered = false;
        Intent intent = fight.getEnemy().getIntent(fight.getTurn());
        if (intent.getKind().equals(Intent.ATTACK)) {
            hpBeforeHit = fight.getHero().getHp();
            scene.swing();
        } else {
            fight.endTurn();
        }
    }

    private void finishEnemyTurn() {
        fight.endTurn();
        scene.showHeroHit(hpBeforeHit - fight.getHero().getHp());
    }

    private void leave() {
        GameState chooseAgain = machine.getHome();
        if (fight.isLost()) {
            machine.change(new EndState(machine, chooseAgain, "you lost", "your hp reached 0"));
        } else if (run.getMap().isAtTheEnd()) {
            machine.change(new EndState(machine, chooseAgain, "you won", "the boss is defeated"));
        } else {
            map.setMessage("the heretic falls");
            machine.change(map);
        }
    }

    private int cardUnderMouse(Mouse mouse) {
        int count = fight.getHand().size();
        if (hovered >= 0 && hovered < count && cardArt.isUnder(mouse, cardX(hovered), cardY(hovered), cardTilt(hovered))) {
            return hovered;
        }
        for (int i = count - 1; i >= 0; i--) {
            if (cardArt.isUnder(mouse, cardX(i), cardY(i), cardTilt(i))) {
                return i;
            }
        }
        return -1;
    }

    private double fromMiddle(int index) {
        return index - (fight.getHand().size() - 1) / 2.0;
    }

    private double cardX(int index) {
        return HAND_X + fromMiddle(index) * CARD_STEP;
    }

    private double cardY(int index) {
        return HAND_Y + Math.abs(fromMiddle(index)) * CARD_DROP;
    }

    private double cardTilt(int index) {
        return fromMiddle(index) * CARD_TILT;
    }

    @Override
    public void draw(GraphicsContext gc) {
        Hero hero = fight.getHero();
        Enemy enemy = fight.getEnemy();
        scene.drawScene(gc);
        scene.drawBars(gc, hero, enemy);

        if (!fight.isOver()) {
            Hud.label(gc, fight.describeEnemyIntent(), INTENT_X, INTENT_Y, Palette.HIGHLIGHT);
        }
        String status = "";
        if (enemy.getBlock() > 0) {
            status = "block " + enemy.getBlock() + "  ";
        }
        if (enemy.getStrength() > 0) {
            status = status + "rage +" + enemy.getStrength();
        }
        Hud.word(gc, status, INTENT_X, INTENT_Y + 24);

        Hud.word(gc, "turn " + fight.getTurn(), 60, 34);
        if (hero.getBlock() > 0 && !fight.isOver()) {
            Hud.word(gc, "block " + hero.getBlock(), 195, 656);
        }

        paintHand(gc);
        Hud.label(gc, "end turn", BUTTON_X + BUTTON_WIDTH / 2, BUTTON_Y + 30,
                buttonHovered ? Palette.HIGHLIGHT : Palette.TEXT);
        scene.drawFront(gc, fight);
        if (fight.isOver() && !scene.isSwinging()) {
            paintResult(gc);
        }
    }

    private void paintHand(GraphicsContext gc) {
        List<Card> hand = fight.getHand();
        for (int i = 0; i < hand.size(); i++) {
            if (i != hovered) {
                paintCard(gc, i, false);
            }
        }
        if (hovered >= 0 && hovered < hand.size()) {
            paintCard(gc, hovered, true);
        }
    }

    private void paintCard(GraphicsContext gc, int index, boolean lit) {
        Card card = fight.getHand().get(index);
        cardArt.draw(gc, card, cardX(index), cardY(index), cardTilt(index),
                lit, fight.canPlay(card), fight.getUsesLeft(card));
    }

    private void paintResult(GraphicsContext gc) {
        String text = fight.isWon() ? "the heretic falls" : "you were defeated";
        Hud.label(gc, text + "  (click to continue)", 480, 300, Palette.HIGHLIGHT);
    }
}
