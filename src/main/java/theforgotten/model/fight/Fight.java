package theforgotten.model.fight;

import theforgotten.model.card.Card;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Fight {

    public static final int MANA_PER_TURN = 3;
    public static final int MAX_MANA = 4;
    public static final int HAND_SIZE = 3;

    private final Hero hero;
    private final Enemy enemy;
    private final Random random;
    private final List<Card> deck;
    private final List<Card> hand = new ArrayList<>();
    private final Map<Card, Integer> usesLeft = new HashMap<>();

    private int mana;
    private int turn;

    public Fight(Hero hero, Enemy enemy, List<Card> deck, Random random) {
        this.hero = hero;
        this.enemy = enemy;
        this.random = random;
        this.deck = new ArrayList<>(deck);
        for (Card card : deck) {
            if (card.isUnique()) {
                usesLeft.put(card, card.getUsesPerFight());
            }
        }
    }

    public void startTurn() {
        turn++;
        hero.clearBlock();
        hero.addBlock(hero.getBlockPerTurn());
        mana = Math.min(MAX_MANA, hero.getManaPerTurn());
        dealHand(hero.getCardsPerTurn());
    }

    private void dealHand(int count) {
        hand.clear();
        List<Card> choices = new ArrayList<>();
        for (Card card : deck) {
            if (getUsesLeft(card) != 0) {
                choices.add(card);
            }
        }
        for (int i = 0; i < count && !choices.isEmpty(); i++) {
            hand.add(choices.remove(random.nextInt(choices.size())));
        }
    }

    public boolean canPlay(Card card) {
        return card.getCost() <= mana;
    }

    public boolean play(int index) {
        Card card = hand.get(index);
        if (isOver() || !canPlay(card)) {
            return false;
        }
        mana -= card.getCost();
        hand.remove(index);
        if (card.isUnique()) {
            usesLeft.put(card, getUsesLeft(card) - 1);
        }
        card.play(this);
        return true;
    }

    public void endTurn() {
        hand.clear();
        enemy.clearBlock();
        enemy.act(this, turn);
        if (!isOver()) {
            startTurn();
        }
    }

    public int getUsesLeft(Card card) {
        Integer left = usesLeft.get(card);
        if (left == null) {
            return -1;
        }
        return left;
    }

    public void gainMana(int amount) {
        mana = Math.min(MAX_MANA, mana + amount);
    }

    public void hitEnemy(int damage) {
        enemy.takeHit(damage);
    }

    public void hitHero(int damage) {
        hero.takeHit(damage);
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

    public String describeEnemyIntent() {
        return enemy.describeIntent(turn);
    }

    public Hero getHero() {
        return hero;
    }

    public Enemy getEnemy() {
        return enemy;
    }

    public List<Card> getHand() {
        return hand;
    }

    public int getDeckSize() {
        return deck.size();
    }

    public int getMana() {
        return mana;
    }

    public int getTurn() {
        return turn;
    }
}
