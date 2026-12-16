package theforgotten.model.fight;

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
                new Intent(Intent.ATTACK, 13),
                new Intent(Intent.GUARD, 8),
                new Intent(Intent.RAGE, 4),
                new Intent(Intent.ATTACK, 11)
        };
        return new Enemy("enemy1", 50, moves);
    }

    private static Enemy enemy2() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 11),
                new Intent(Intent.GUARD, 14),
                new Intent(Intent.ATTACK, 19),
                new Intent(Intent.GUARD, 10)
        };
        return new Enemy("enemy2", 62, moves);
    }

    private static Enemy enemy3() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 12),
                new Intent(Intent.RAGE, 5),
                new Intent(Intent.GUARD, 8),
                new Intent(Intent.ATTACK, 12)
        };
        return new Enemy("enemy3", 44, moves);
    }

    public static Enemy boss() {
        Intent[] moves = {
                new Intent(Intent.ATTACK, 14),
                new Intent(Intent.GUARD, 12),
                new Intent(Intent.RAGE, 4),
                new Intent(Intent.ATTACK, 11),
                new Intent(Intent.ATTACK, 18),
                new Intent(Intent.GUARD, 10)
        };
        return new Enemy("boss", 125, moves);
    }
}
