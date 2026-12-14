package chiaroscuro.model.fight;

import chiaroscuro.model.card.Card;
import chiaroscuro.model.flame.FlameListener;
import chiaroscuro.model.flame.FlameMeter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Fight implements FlameListener {

    public static final int ENERGY_PER_TURN = 3;
    public static final int HAND_SIZE = 5;
    public static final int DARK_DAMAGE = 2;

    private final Hero hero;
    private final Enemy enemy;
    private final FlameMeter flame;
    private final Random random;
    private final List<Card> drawPile;
    private final List<Card> hand = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();

    private int energy;
    private int turn;
    private String news = "";

    public Fight(Hero hero, Enemy enemy, FlameMeter flame, List<Card> deck, Random random) {
        this.hero = hero;
        this.enemy = enemy;
        this.flame = flame;
        this.random = random;
        this.drawPile = new ArrayList<>(deck);
        flame.setListener(this);
    }

    public void startTurn() {
        turn++;
        hero.clearBlock();
        energy = ENERGY_PER_TURN;
        drawCards(HAND_SIZE);
        flame.burn(1);
        if (flame.getFlame() == 0) {
            hero.loseHp(DARK_DAMAGE);
            news = "darkness: -" + DARK_DAMAGE + " hp";
        }
    }

    public boolean canPlay(Card card) {
        return card.costIn(getLight()) <= energy;
    }

    public boolean play(int index) {
        Card card = hand.get(index);
        if (isOver() || !canPlay(card)) {
            return false;
        }
        energy -= card.costIn(getLight());
        hand.remove(index);
        discardPile.add(card);
        card.play(this);
        return true;
    }

    public void endTurn() {
        discardPile.addAll(hand);
        hand.clear();
        enemy.clearBlock();
        enemy.act(this, turn);
        if (!isOver()) {
            startTurn();
        }
    }

    public void drawCards(int count) {
        for (int i = 0; i < count; i++) {
            if (drawPile.isEmpty()) {
                drawPile.addAll(discardPile);
                discardPile.clear();
            }
            if (drawPile.isEmpty()) {
                return;
            }
            int pick = random.nextInt(drawPile.size());
            hand.add(drawPile.remove(pick));
        }
    }

    @Override
    public void flameChanged(int oldFlame, int newFlame) {
        int newLight = FlameMeter.lightOf(newFlame);
        if (newLight != FlameMeter.lightOf(oldFlame)) {
            news = "light is now " + FlameMeter.nameOf(newLight);
        }
        hero.useAbility(this, oldFlame, newFlame);
    }

    public void hitEnemy(int damage) {
        enemy.takeHit(damage);
    }

    public void hitHero(int damage) {
        hero.takeHit(damage);
    }

    public void gainEnergy(int amount) {
        energy += amount;
    }

    public void finish() {
        flame.setListener(null);
    }

    public boolean isWon() {
        return enemy.isDead();
    }

    public boolean isLost() {
        return hero.isDead();
    }

    public boolean isOver() {
        return isWon() || isLost();
    }

    public Intent getEnemyIntent() {
        return enemy.getIntent(turn);
    }

    public int getLight() {
        return flame.getLight();
    }

    public Hero getHero() {
        return hero;
    }

    public Enemy getEnemy() {
        return enemy;
    }

    public FlameMeter getFlame() {
        return flame;
    }

    public List<Card> getHand() {
        return hand;
    }

    public int getDrawPileSize() {
        return drawPile.size();
    }

    public int getDiscardPileSize() {
        return discardPile.size();
    }

    public int getEnergy() {
        return energy;
    }

    public int getTurn() {
        return turn;
    }

    public String getNews() {
        return news;
    }
}
