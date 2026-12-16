package theforgotten.view;

import theforgotten.model.fight.Fight;
import theforgotten.model.fight.Fighter;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class FightScene {

    private static final double SWING_TIME = 0.6;
    private static final double LIFT_END = 0.3;
    private static final double STRIKE_END = 0.45;
    private static final double LIFT_DEGREES = 12;
    private static final double STRIKE_DEGREES = -35;
    private static final double STRIKE_GROW = 0.7;
    private static final double STRIKE_RIGHT = 120;
    private static final double STRIKE_DOWN = 160;
    private static final double PIVOT_X = 900;
    private static final double PIVOT_Y = 760;
    private static final double MIRROR_PIVOT_X = 720;

    private static final double FLASH_TIME = 0.35;
    private static final double FLASH_STRENGTH = 0.3;
    private static final double SHAKE = 6;
    private static final double GLOW_TIME = 0.3;
    private static final double GLOW = 2.0;
    private static final double ENEMY_SHAKE = 4;
    private static final double WORD_TIME = 0.8;
    private static final double WORD_RISE = 24;
    private static final double HERO_WORD_Y = 400;
    private static final double FADE_TIME = 1.2;

    private static final double PANEL_X = 116;
    private static final double PANEL_Y = 751;
    private static final double HERO_HP_X = 325.5;
    private static final double HERO_HP_Y = 1137;
    private static final double ENEMY_HP_X = 821;
    private static final double ENEMY_HP_Y = 155;
    private static final double FLASK_X = 644;
    private static final double FLASK_Y = 1119.5;
    private static final double DECK_X = 1330;
    private static final double DECK_Y = 1176;

    private final boolean boss;
    private final Layer background = Art.load("/art/fight/Background.png");
    private final Layer scythe = Art.load("/art/fight/Scythe.png");
    private final Layer mirroredScythe = Art.load("/art/fight/ScytheMirrored.png");
    private final Layer enemy;
    private final Layer litEnemy;
    private final Layer name;
    private final Layer enemyBar = Art.load("/art/fight/EnemyHealthBar.png");
    private final Layer enemyBarFrame = Art.load("/art/fight/EnemyHealthBarFrame.png");
    private final Layer panel;
    private final Layer panelFrame = Art.load("/art/fight/DeckBackgroundFrame.png");
    private final Layer heroBar = Art.load("/art/fight/HealthBar.png");
    private final Layer heroBarFrame = Art.load("/art/fight/HealthBarFrame.png");
    private final Layer deckBackground = Art.load("/art/map/DeckBackground.png");
    private final Layer deckIcon = Art.load("/art/map/DeckIcon.png");
    private final Layer deckText = Art.load("/art/map/DeckText.png");
    private final ManaFlask flask = new ManaFlask();
    private final EmberField embers = new EmberField(Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);

    private double swingTime = -1;
    private boolean struck;
    private double flashTime = -1;
    private double glowTime = -1;
    private String heroWord = "";
    private double heroWordTime = -1;
    private String enemyWord = "";
    private double enemyWordTime = -1;
    private double fadeTime = -1;
    private boolean enemyGone;

    public FightScene(String heroName, boolean boss) {
        this.boss = boss;
        if (boss) {
            enemy = Art.load("/art/fight/Boss.png");
            name = Art.load("/art/fight/Boss-Name.png");
        } else {
            enemy = Art.load("/art/fight/Enemy.png");
            name = Art.load("/art/fight/EnemyName.png");
        }
        litEnemy = Art.shade(enemy, GLOW);
        panel = Art.load("/art/fight/" + heroName + "DeckBackground.png");
    }

    public void update(double seconds) {
        embers.update(seconds);
        swingTime = tick(swingTime, seconds, SWING_TIME);
        flashTime = tick(flashTime, seconds, FLASH_TIME);
        glowTime = tick(glowTime, seconds, GLOW_TIME);
        heroWordTime = tick(heroWordTime, seconds, WORD_TIME);
        enemyWordTime = tick(enemyWordTime, seconds, WORD_TIME);
        if (fadeTime >= 0) {
            fadeTime += seconds;
            if (fadeTime >= FADE_TIME) {
                fadeTime = -1;
                enemyGone = true;
            }
        }
    }

    private double tick(double time, double seconds, double length) {
        if (time < 0) {
            return time;
        }
        time += seconds;
        if (time >= length) {
            return -1;
        }
        return time;
    }

    public void swing() {
        swingTime = 0;
        struck = false;
    }

    public boolean isSwinging() {
        return swingTime >= 0;
    }

    public boolean strikesNow() {
        if (isSwinging() && !struck && swingTime >= STRIKE_END * SWING_TIME) {
            struck = true;
            return true;
        }
        return false;
    }

    public void showHeroHit(int lost) {
        if (lost > 0) {
            flashTime = 0;
            heroWord = "-" + lost;
        } else {
            heroWord = "blocked";
        }
        heroWordTime = 0;
    }

    public void showEnemyHit(int lost) {
        if (lost > 0) {
            glowTime = 0;
            enemyWord = "-" + lost;
        } else {
            enemyWord = "blocked";
        }
        enemyWordTime = 0;
    }

    public void fadeEnemy() {
        if (fadeTime < 0 && !enemyGone) {
            fadeTime = 0;
        }
    }

    public boolean isFading() {
        return fadeTime >= 0;
    }

    private double enemyAlpha() {
        if (enemyGone) {
            return 0;
        }
        if (fadeTime >= 0) {
            return 1 - fadeTime / FADE_TIME;
        }
        return 1;
    }

    public boolean isOverDeck(double x, double y) {
        return deckBackground.contains(x, y);
    }

    public void drawScene(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);
        gc.save();
        if (flashTime >= 0) {
            double left = 1 - flashTime / FLASH_TIME;
            gc.translate(SHAKE * left * Math.sin(flashTime * 60), SHAKE * left * Math.cos(flashTime * 45));
        }
        Art.draw(gc, background);
        if (!scytheInFront()) {
            paintScythes(gc);
        }
        drawEnemy(gc);
        embers.draw(gc);
        gc.restore();

        gc.drawImage(panel.getPicture(), Art.toScreen(PANEL_X), Art.toScreen(PANEL_Y), panel.getWidth(), panel.getHeight());
        Art.draw(gc, panelFrame);
    }

    private void drawEnemy(GraphicsContext gc) {
        double moveX = 0;
        if (glowTime >= 0) {
            moveX = ENEMY_SHAKE * (1 - glowTime / GLOW_TIME) * Math.sin(glowTime * 70);
        }
        double alpha = enemyAlpha();
        gc.setGlobalAlpha(alpha);
        Art.draw(gc, enemy, moveX, 0);
        if (glowTime >= 0) {
            gc.setGlobalAlpha(alpha * (1 - glowTime / GLOW_TIME));
            Art.draw(gc, litEnemy, moveX, 0);
        }
        gc.setGlobalAlpha(1);
    }

    public void drawBars(GraphicsContext gc, Fighter hero, Fighter foe) {
        gc.setGlobalAlpha(enemyAlpha());
        Art.drawLeftPart(gc, enemyBar, part(foe));
        Art.draw(gc, enemyBarFrame);
        Art.draw(gc, name);
        Hud.word(gc, foe.getHp() + " / " + foe.getMaxHp(), Art.toScreen(ENEMY_HP_X), Art.toScreen(ENEMY_HP_Y));
        gc.setGlobalAlpha(1);

        Art.drawLeftPart(gc, heroBar, part(hero));
        Art.draw(gc, heroBarFrame);
        Hud.word(gc, hero.getHp() + " / " + hero.getMaxHp(), Art.toScreen(HERO_HP_X), Art.toScreen(HERO_HP_Y));
    }

    private double part(Fighter fighter) {
        return (double) fighter.getHp() / fighter.getMaxHp();
    }

    public void drawFront(GraphicsContext gc, Fight fight) {
        flask.draw(gc, fight.getMana(), Art.toScreen(FLASK_X), Art.toScreen(FLASK_Y));
        Art.draw(gc, deckBackground);
        Art.draw(gc, deckIcon);
        Art.draw(gc, deckText);
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.TEXT);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(String.valueOf(fight.getDeckSize()), Art.toScreen(DECK_X), Art.toScreen(DECK_Y));
        gc.setTextAlign(TextAlignment.LEFT);

        if (scytheInFront()) {
            paintScythes(gc);
        }
        if (flashTime >= 0) {
            gc.setGlobalAlpha(FLASH_STRENGTH * (1 - flashTime / FLASH_TIME));
            gc.setFill(Palette.DANGER);
            gc.fillRect(0, 0, Art.SCREEN_WIDTH, Art.SCREEN_HEIGHT);
            gc.setGlobalAlpha(1);
        }
        paintWord(gc, heroWord, heroWordTime, Art.SCREEN_WIDTH / 2, HERO_WORD_Y);
        paintWord(gc, enemyWord, enemyWordTime, Art.toScreen(ENEMY_HP_X), Art.toScreen(ENEMY_HP_Y) + 90);
    }

    private boolean scytheInFront() {
        return isSwinging() && swingTime >= LIFT_END * SWING_TIME;
    }

    private void paintScythes(GraphicsContext gc) {
        double t = 0;
        if (isSwinging()) {
            t = swingTime / SWING_TIME;
        }
        double degrees;
        double grow;
        double reach;
        if (t < LIFT_END) {
            degrees = LIFT_DEGREES * t / LIFT_END;
            grow = 1;
            reach = 0;
        } else if (t < STRIKE_END) {
            double k = (t - LIFT_END) / (STRIKE_END - LIFT_END);
            degrees = LIFT_DEGREES + (STRIKE_DEGREES - LIFT_DEGREES) * k;
            grow = 1 + STRIKE_GROW * k;
            reach = k;
        } else {
            double k = (t - STRIKE_END) / (1 - STRIKE_END);
            degrees = STRIKE_DEGREES * (1 - k);
            grow = 1 + STRIKE_GROW * (1 - k);
            reach = 1 - k;
        }
        gc.setGlobalAlpha(enemyAlpha());
        Art.draw(gc, scythe, STRIKE_RIGHT * reach, STRIKE_DOWN * reach, PIVOT_X, PIVOT_Y, grow, degrees);
        if (boss) {
            Art.draw(gc, mirroredScythe, -STRIKE_RIGHT * reach, STRIKE_DOWN * reach, MIRROR_PIVOT_X, PIVOT_Y, grow, -degrees);
        }
        gc.setGlobalAlpha(1);
    }

    private void paintWord(GraphicsContext gc, String word, double time, double x, double y) {
        if (time < 0) {
            return;
        }
        double k = time / WORD_TIME;
        gc.setGlobalAlpha(1 - k);
        gc.setFont(Palette.MEDIUM);
        gc.setFill(word.equals("blocked") ? Palette.TEXT : Palette.DANGER);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(word, x, y - WORD_RISE * k);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setGlobalAlpha(1);
    }
}
