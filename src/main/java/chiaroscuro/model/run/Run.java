package chiaroscuro.model.run;

import chiaroscuro.model.card.Card;
import chiaroscuro.model.card.CardLibrary;
import chiaroscuro.model.fight.Bestiary;
import chiaroscuro.model.fight.Enemy;
import chiaroscuro.model.fight.Fight;
import chiaroscuro.model.fight.Hero;
import chiaroscuro.model.flame.FlameMeter;

import java.util.List;
import java.util.Random;

public class Run {

    public static final String PRIZE_POOL = "prize";

    private final Hero hero;
    private final CardLibrary library;
    private final List<Card> deck;
    private final FlameMeter flame;
    private final Random random = new Random();
    private final RunMap map;

    public Run(Hero hero, CardLibrary library) {
        this.hero = hero;
        this.library = library;
        this.deck = library.getDeck(hero.getName());
        this.flame = new FlameMeter(hero.getStartingFlame());
        this.map = new RunMap(random);
    }

    public Fight startFight() {
        Enemy enemy;
        String kind = map.getCurrent().getKind();
        if (kind.equals(MapNode.BOSS)) {
            enemy = Bestiary.boss();
        } else if (kind.equals(MapNode.ELITE)) {
            enemy = Bestiary.elite();
        } else {
            enemy = Bestiary.summonCommon(random);
        }
        return new Fight(hero, enemy, flame, deck, random);
    }

    public Card takePrize() {
        List<Card> pool = library.getDeck(PRIZE_POOL);
        Card prize = pool.get(random.nextInt(pool.size()));
        deck.add(prize);
        return prize;
    }

    public Hero getHero() {
        return hero;
    }

    public CardLibrary getLibrary() {
        return library;
    }

    public List<Card> getDeck() {
        return deck;
    }

    public FlameMeter getFlame() {
        return flame;
    }

    public RunMap getMap() {
        return map;
    }
}
