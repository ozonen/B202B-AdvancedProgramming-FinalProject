package chiaroscuro.model.run;

import chiaroscuro.model.card.Card;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.model.fight.Bestiary;
import chiaroscuro.model.fight.Enemy;
import chiaroscuro.model.fight.Fight;
import chiaroscuro.model.fight.Hero;

import java.util.List;
import java.util.Random;

public class Run {

    public static final int HEAL_PERCENT = 30;

    private final Hero hero;
    private final List<Card> deck;
    private final Random random = new Random();
    private final RunMap map;

    public Run(Hero hero, CardLibrary library) {
        this.hero = hero;
        this.deck = library.getDeck(hero.getName());
        this.map = new RunMap(random);
    }

    public Fight startFight() {
        Enemy enemy;
        if (map.getCurrent().getKind().equals(MapNode.BOSS)) {
            enemy = Bestiary.boss();
        } else {
            enemy = Bestiary.summonCommon(random);
        }
        return new Fight(hero, enemy, deck, random);
    }

    public int rest() {
        int before = hero.getHp();
        hero.heal(hero.getMaxHp() * HEAL_PERCENT / 100);
        return hero.getHp() - before;
    }

    public Hero getHero() {
        return hero;
    }

    public List<Card> getDeck() {
        return deck;
    }

    public RunMap getMap() {
        return map;
    }
}
