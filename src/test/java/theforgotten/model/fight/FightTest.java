package theforgotten.model.fight;

import theforgotten.model.card.AttackCard;
import theforgotten.model.card.BashCard;
import theforgotten.model.card.BlockCard;
import theforgotten.model.card.Card;
import theforgotten.model.card.DrainCard;
import theforgotten.model.card.ManaCard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FightTest {

    private Fight fightWith(Hero hero, Card card, Intent[] moves) {
        List<Card> deck = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            deck.add(card);
        }
        Enemy dummy = new Enemy("a dummy", 40, moves);
        return new Fight(hero, dummy, deck, new Random(1));
    }

    private Fight fightWith(Hero hero, Card card) {
        return fightWith(hero, card, new Intent[] { new Intent(Intent.ATTACK, 10) });
    }

    @Test
    void playingACardSpendsManaAndHits() {
        Fight fight = fightWith(new Knight(), new AttackCard("Sword Strike", 1, 8, 0));
        fight.startTurn();

        assertTrue(fight.play(0));

        assertEquals(2, fight.getMana());
        assertEquals(32, fight.getEnemy().getHp());
        assertEquals(2, fight.getHand().size());
    }

    @Test
    void blockSoaksUpTheEnemyAttack() {
        Fight fight = fightWith(new Thief(), new BlockCard("Dodge", 1, 6, 0));
        fight.startTurn();
        fight.play(0);
        fight.play(0);

        fight.endTurn();

        assertEquals(60, fight.getHero().getHp());
    }

    @Test
    void youCannotPlayWithoutEnoughMana() {
        Fight fight = fightWith(new Knight(), new AttackCard("Big Swing", 2, 13, 0));
        fight.startTurn();
        assertTrue(fight.play(0));
        assertFalse(fight.play(0));
    }

    @Test
    void eachHeroBendsOneRule() {
        Fight knight = fightWith(new Knight(), new AttackCard("Sword Strike", 1, 8, 0));
        knight.startTurn();
        assertEquals(3, knight.getHero().getBlock());

        Fight sorcerer = fightWith(new Sorcerer(), new AttackCard("Hex Bolt", 2, 13, 0));
        sorcerer.startTurn();
        assertEquals(Fight.MANA_PER_TURN + 1, sorcerer.getMana());

        Fight thief = fightWith(new Thief(), new AttackCard("Dagger", 0, 3, 0));
        thief.startTurn();
        assertEquals(Fight.HAND_SIZE + 1, thief.getHand().size());
    }

    @Test
    void cardsCanBePlayedUntilTheManaRunsOut() {
        Fight fight = fightWith(new Thief(), new AttackCard("Attack", 1, 7, 0));
        fight.startTurn();
        assertTrue(fight.play(0));
        assertTrue(fight.play(0));
        assertTrue(fight.play(0));
        assertFalse(fight.play(0));
        assertEquals(40 - 21, fight.getEnemy().getHp());
    }

    @Test
    void shieldBashHitsAsHardAsYourBlock() {
        Fight fight = fightWith(new Knight(), new BashCard("Shield Bash", 1, 4, 0));
        fight.startTurn();
        fight.play(0);
        assertEquals(40 - 3 - 4, fight.getEnemy().getHp());
    }

    @Test
    void manaCardsNeverGoAboveFourMana() {
        Fight fight = fightWith(new Knight(), new ManaCard("Mana", 0, 2, 0));
        fight.startTurn();
        fight.play(0);
        assertEquals(Fight.MAX_MANA, fight.getMana());
    }

    @Test
    void drainHealsButNotAboveMaxHp() {
        Fight fight = fightWith(new Sorcerer(), new DrainCard("Soul Drain", 2, 9, 8));
        fight.getHero().loseHp(5);
        fight.startTurn();
        fight.play(0);
        assertEquals(31, fight.getEnemy().getHp());
        assertEquals(62, fight.getHero().getHp());
    }

    @Test
    void rageMakesLaterAttacksHarder() {
        Intent[] moves = { new Intent(Intent.RAGE, 4), new Intent(Intent.ATTACK, 10) };
        Fight fight = fightWith(new Sorcerer(), new AttackCard("Hex Bolt", 2, 13, 0), moves);
        fight.startTurn();
        fight.endTurn();
        assertEquals("attack 14", fight.describeEnemyIntent());
        fight.endTurn();
        assertEquals(62 - 14, fight.getHero().getHp());
    }

    @Test
    void blockIsGoneWhenTheNextTurnStarts() {
        Intent[] moves = { new Intent(Intent.GUARD, 5) };
        Fight thief = fightWith(new Thief(), new BlockCard("Block", 1, 10, 0), moves);
        thief.startTurn();
        thief.play(0);
        thief.play(0);
        assertEquals(20, thief.getHero().getBlock());
        thief.endTurn();
        assertEquals(0, thief.getHero().getBlock());

        Fight knight = fightWith(new Knight(), new BlockCard("Block", 1, 8, 0), moves);
        knight.startTurn();
        knight.play(0);
        knight.endTurn();
        assertEquals(3, knight.getHero().getBlock());
    }

    @Test
    void everyTurnDealsThreeNewCards() {
        Intent[] moves = { new Intent(Intent.GUARD, 5) };
        Fight fight = fightWith(new Knight(), new AttackCard("Attack", 2, 15, 0), moves);
        fight.startTurn();
        assertEquals(3, fight.getHand().size());
        fight.play(0);
        fight.endTurn();
        assertEquals(3, fight.getHand().size());
    }

    @Test
    void aUniqueCardCanBeUsedOnlyTwiceInAFight() {
        Card backstab = new AttackCard("Backstab", 0, 5, 0);
        backstab.setUsesPerFight(2);
        List<Card> deck = new ArrayList<>();
        deck.add(backstab);
        Intent[] moves = { new Intent(Intent.GUARD, 0) };
        Fight fight = new Fight(new Thief(), new Enemy("a dummy", 40, moves), deck, new Random(1));

        fight.startTurn();
        assertEquals(2, fight.getUsesLeft(backstab));
        fight.play(0);
        fight.endTurn();
        fight.play(0);
        fight.endTurn();

        assertEquals(0, fight.getUsesLeft(backstab));
        assertEquals(0, fight.getHand().size());
        assertEquals(30, fight.getEnemy().getHp());
    }
}
