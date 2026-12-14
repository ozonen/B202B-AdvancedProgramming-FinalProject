package chiaroscuro.model.fight;

import java.util.Random;

public class Bestiary {

    public static Enemy summonCommon(Random random) {
        int pick = random.nextInt(3);
        if (pick == 0) {
            return enemy1();
        }
        if (pick == 1) {
            return enemy2();
        }
        return enemy3();
    }

    private static Enemy enemy1() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 7),
                new Intent(Intent.GUARD, 6),
                new Intent(Intent.SNUFF, 1)
        };
        return new Enemy("enemy1", 26, moves);
    }

    private static Enemy enemy2() {
        Intent[] moves = {
                new Intent(Intent.GUARD, 9),
                new Intent(Intent.ATTACK, 12)
        };
        return new Enemy("enemy2", 34, moves);
    }

    private static Enemy enemy3() {
        Intent[] moves = {
                new Intent(Intent.SNUFF, 2),
                new Intent(Intent.ATTACK, 6),
                new Intent(Intent.ATTACK, 6)
        };
        return new Enemy("enemy3", 20, moves);
    }

    public static Enemy elite() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 13),
                new Intent(Intent.GUARD, 10),
                new Intent(Intent.SNUFF, 2)
        };
        return new Enemy("enemy4", 52, moves);
    }

    public static Enemy boss() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 11),
                new Intent(Intent.ATTACK, 15),
                new Intent(Intent.SNUFF, 3)
        };
        return new Enemy("boss", 110, moves);
    }
}
