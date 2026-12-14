package chiaroscuro.model.fight;

import chiaroscuro.model.card.AttackCard;
import chiaroscuro.model.card.Card;
import chiaroscuro.model.card.GuardCard;
import chiaroscuro.model.card.KindleCard;
import chiaroscuro.model.card.ShadowCard;
import chiaroscuro.model.flame.FlameMeter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FightTest {

    private Fight fightWith(Hero hero, int flame, Card card) {
        List<Card> deck = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            deck.add(card);
        }
        Enemy dummy = new Enemy("a dummy", 40, new Intent[] { new Intent(Intent.ATTACK, 10) });
        return new Fight(hero, dummy, new FlameMeter(flame), deck, new Random(1));
    }

    @Test
    void theCandleBurnsOnceEveryTurn() {
        Fight fight = fightWith(new Character3(), 8, new AttackCard("attack1", 1, 6, 0));
        fight.startTurn();
        assertEquals(7, fight.getFlame().getFlame());
        fight.endTurn();
        assertEquals(6, fight.getFlame().getFlame());
    }

    @Test
    void playingACardSpendsEnergyAndHits() {
        Fight fight = fightWith(new Character1(), 10, new AttackCard("attack1", 1, 6, 0));
        fight.startTurn();

        assertTrue(fight.play(0));

        assertEquals(2, fight.getEnergy());
        assertEquals(34, fight.getEnemy().getHp());
        assertEquals(4, fight.getHand().size());
    }

    @Test
    void blockSoaksUpTheEnemyAttack() {
        Fight fight = fightWith(new Character2(), 10, new GuardCard("guard1", 1, 5, 0));
        fight.startTurn();
        fight.play(0);
        fight.play(0);

        fight.endTurn();

        assertEquals(70, fight.getHero().getHp());
    }

    @Test
    void shadowCardsAreFreeAndCruelInPitchBlack() {
        ShadowCard shadow = new ShadowCard("shadow1", 2, 10, -1);
        assertEquals(2, shadow.costIn(FlameMeter.BRIGHT));
        assertEquals(1, shadow.costIn(FlameMeter.DIM));
        assertEquals(0, shadow.costIn(FlameMeter.PITCH_BLACK));
        assertEquals(15, shadow.damageIn(FlameMeter.PITCH_BLACK));
    }

    @Test
    void theEnemyIntentHidesInTheDark() {
        Intent attack = new Intent(Intent.ATTACK, 9);
        assertEquals("attack 9", attack.describe(FlameMeter.BRIGHT));
        assertEquals("attack", attack.describe(FlameMeter.DIM));
        assertEquals("?", attack.describe(FlameMeter.PITCH_BLACK));
    }

    @Test
    void character1GainsBlockWhenTheFlameIsFed() {
        Fight fight = fightWith(new Character1(), 6, new KindleCard("kindle1", 1, 3, 0));
        fight.startTurn();
        fight.play(0);
        assertEquals(2, fight.getHero().getBlock());
        assertEquals(8, fight.getFlame().getFlame());
    }

    @Test
    void character3GainsEnergyWhenTheLightChanges() {
        Fight fight = fightWith(new Character3(), 7, new AttackCard("attack1", 1, 6, 0));
        fight.startTurn();
        assertEquals(Fight.ENERGY_PER_TURN + 1, fight.getEnergy());
    }

    @Test
    void youCannotPlayWithoutEnoughEnergy() {
        Fight fight = fightWith(new Character1(), 10, new AttackCard("attack2", 2, 13, 0));
        fight.startTurn();
        assertTrue(fight.play(0));
        assertFalse(fight.play(0));
    }
}
