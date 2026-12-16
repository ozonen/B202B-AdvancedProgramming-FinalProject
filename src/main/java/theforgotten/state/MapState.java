package theforgotten.state;

import theforgotten.app.Keyboard;
import theforgotten.app.Mouse;
import theforgotten.model.fight.Hero;
import theforgotten.model.run.MapNode;
import theforgotten.model.run.Run;
import theforgotten.model.run.RunMap;
import theforgotten.sound.Sound;
import theforgotten.view.Art;
import theforgotten.view.CardArt;
import theforgotten.view.Hud;
import theforgotten.view.Layer;
import theforgotten.view.ManaFlask;
import theforgotten.view.Palette;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;

public class MapState implements GameState {

    private static final double BOTTOM_ROW = 615;
    private static final double TOP_ROW = 135;
    private static final double SPACING = 160;
    private static final double NODE_SIZE = 80;
    private static final double ICON_SIZE = 0.7;
    private static final double HOVER_GROW = 1.12;
    private static final double ARROW_SIZE = 0.5;
    private static final double BOSS_CROWN = 25.5;
    private static final double BOSS_ICON_LEFT = 5;
    private static final double BOSS_ICON_DOWN = 8;
    private static final double BOSS_ICON_SIZE = 0.85;
    private static final double LABEL_DROP = 6;
    private static final double VISITED_FADE = 0.45;
    private static final double PATH_FADE = 0.35;
    private static final double SHADOW = 0.4;
    private static final double SHADOW_WORD = 0.45;
    private static final double HERO_SIZE = 0.9;
    private static final double HERO_CENTRE_X = 196;
    private static final double HERO_TOP = 560;
    private static final double HERO_BOTTOM = 1130;
    private static final double FLASK_X = 398;
    private static final double FLASK_Y = 1059;
    private static final double HEALTH_X = 259.5;
    private static final double HEALTH_Y = 1157;
    private static final double DECK_X = 1330;
    private static final double DECK_Y = 1176;

    private final GameStateMachine machine;
    private final Run run;
    private final RunMap map;
    private final Layer background = Art.load("/art/map/MapBackground.png");
    private final Layer frame = Art.load("/art/map/IconFrame.png");
    private final Layer bossFrame = Art.load("/art/map/BossFrame.png");
    private final Layer enemyIcon = Art.load("/art/map/EnemyIcon.png");
    private final Layer bossIcon = Art.load("/art/map/BossIcon.png");
    private final Layer unknownIcon = Art.load("/art/map/QuestionMark.png");
    private final Layer arrow = Art.load("/art/map/PointArrow.png");
    private final Layer shadowFrame = Art.shade(frame, SHADOW);
    private final Layer shadowBossFrame = Art.shade(bossFrame, SHADOW);
    private final Layer shadowEnemyIcon = Art.shade(enemyIcon, SHADOW);
    private final Layer shadowBossIcon = Art.shade(bossIcon, SHADOW);
    private final Layer shadowUnknownIcon = Art.shade(unknownIcon, SHADOW);
    private final Layer heroPanel = Art.load("/art/map/CharacterBackgroundMap.png");
    private final Layer healthFrame = Art.load("/art/map/HealthBarFrame.png");
    private final Layer healthBar = Art.load("/art/map/HealthBar.png");
    private final Layer deckBackground = Art.load("/art/map/DeckBackground.png");
    private final Layer deckIcon = Art.load("/art/map/DeckIcon.png");
    private final Layer deckText = Art.load("/art/map/DeckText.png");
    private final ManaFlask flask = new ManaFlask();
    private final Layer heroPicture;
    private final CardArt cardArt;
    private MapNode hovered;
    private String message = "pick the next room";

    public MapState(GameStateMachine machine, Run run) {
        this.machine = machine;
        this.run = run;
        this.map = run.getMap();
        heroPicture = Art.load("/art/select/" + run.getHero().getName() + ".png");
        cardArt = new CardArt(run.getHero().getName(), run.getDeck());
    }

    @Override
    public void enter() {
        machine.playMusic(Sound.MENU_MUSIC);
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
        if (keyboard.wasJustPressed(KeyCode.ESCAPE)) {
            machine.showNow(new PauseState(machine, this));
            return;
        }
        if (mouse.wasClicked() && deckBackground.contains(mouse.getX(), mouse.getY())) {
            machine.playSound(Sound.CLICK);
            machine.showNow(new DeckState(machine, this, cardArt, run.getDeck(), null));
            return;
        }
        hovered = null;
        for (MapNode node : map.getNodes()) {
            if (map.canTravelTo(node) && mouse.isOver(nodeX(node) - NODE_SIZE / 2, nodeY(node) - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE)) {
                hovered = node;
            }
        }
        if (hovered != null && mouse.wasClicked()) {
            walkInto(hovered);
        }
    }

    private void walkInto(MapNode node) {
        map.travelTo(node);
        if (node.isFight()) {
            machine.playSound(Sound.MAP_STEP);
            machine.change(new CombatState(machine, run, this));
        } else {
            machine.playSound(Sound.HEAL);
            message = node.getKind() + ": healed " + run.rest() + " hp";
        }
    }

    private double nodeX(MapNode node) {
        int count = map.countInRow(node.getRow());
        return 480 + (node.getColumn() - (count - 1) / 2.0) * SPACING;
    }

    private double nodeY(MapNode node) {
        double step = (BOTTOM_ROW - TOP_ROW) / (map.getRows() - 1);
        return BOTTOM_ROW - node.getRow() * step;
    }

    @Override
    public void draw(GraphicsContext gc) {
        Art.draw(gc, background);
        paintPaths(gc);
        paintArrows(gc);
        for (MapNode node : map.getNodes()) {
            paintNode(gc, node);
        }

        paintHeroPanel(gc);
        paintDeckPanel(gc);
        Hud.label(gc, message, 480, 690);
    }

    private void paintHeroPanel(GraphicsContext gc) {
        Art.draw(gc, heroPanel);
        double heroLeft = Art.toScreen(HERO_CENTRE_X) - heroPicture.getWidth() * HERO_SIZE / 2;
        double heroTop = Art.toScreen(HERO_TOP);
        double shown = (Art.toScreen(HERO_BOTTOM) - heroTop) / (heroPicture.getHeight() * HERO_SIZE);
        Art.drawTopPart(gc, heroPicture, heroLeft, heroTop, HERO_SIZE, Math.min(1, shown));

        Hero hero = run.getHero();
        Art.drawLeftPart(gc, healthBar, (double) hero.getHp() / hero.getMaxHp());
        Art.draw(gc, healthFrame);
        Hud.word(gc, hero.getHp() + " / " + hero.getMaxHp(), Art.toScreen(HEALTH_X), Art.toScreen(HEALTH_Y));

        flask.draw(gc, hero.getManaPerTurn(), Art.toScreen(FLASK_X), Art.toScreen(FLASK_Y));
    }

    private void paintDeckPanel(GraphicsContext gc) {
        Art.draw(gc, deckBackground);
        Art.draw(gc, deckIcon);
        Art.draw(gc, deckText);
        gc.setFont(Palette.MEDIUM);
        gc.setFill(Palette.TEXT);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(String.valueOf(run.getDeck().size()), Art.toScreen(DECK_X), Art.toScreen(DECK_Y));
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void paintPaths(GraphicsContext gc) {
        gc.setStroke(Palette.INK);
        gc.setLineWidth(2);
        gc.setGlobalAlpha(PATH_FADE);
        for (MapNode from : map.getNodes()) {
            for (MapNode to : map.getNodes()) {
                if (to.getRow() == from.getRow() + 1) {
                    gc.strokeLine(nodeX(from), nodeY(from), nodeX(to), nodeY(to));
                }
            }
        }
        gc.setGlobalAlpha(1);
    }

    private void paintArrows(GraphicsContext gc) {
        MapNode here = map.getCurrent();
        for (MapNode node : map.getNodes()) {
            if (map.canTravelTo(node)) {
                double middleX = (nodeX(here) + nodeX(node)) / 2;
                double middleY = (nodeY(here) + nodeY(node)) / 2;
                double degrees = Math.toDegrees(Math.atan2(nodeX(node) - nodeX(here), nodeY(here) - nodeY(node)));
                Art.drawAt(gc, arrow, middleX, middleY, ARROW_SIZE, degrees);
            }
        }
    }

    private void paintNode(GraphicsContext gc, MapNode node) {
        double x = nodeX(node);
        double y = nodeY(node);
        boolean seen = map.canSee(node);
        double size = ICON_SIZE;
        if (node == hovered) {
            size = ICON_SIZE * HOVER_GROW;
        }
        boolean unopened = node.getRow() > map.getCurrent().getRow() + 1;
        if (node.isVisited() && node != map.getCurrent()) {
            gc.setGlobalAlpha(VISITED_FADE);
        }

        if (node.getKind().equals(MapNode.BOSS)) {
            Art.drawAt(gc, unopened ? shadowBossFrame : bossFrame, x, y - Art.toScreen(BOSS_CROWN) * size, size, 0);
        } else {
            Art.drawAt(gc, unopened ? shadowFrame : frame, x, y, size, 0);
        }

        if (!seen) {
            Art.drawAt(gc, unopened ? shadowUnknownIcon : unknownIcon, x, y, size, 0);
        } else if (node.getKind().equals(MapNode.BOSS)) {
            double iconX = x - Art.toScreen(BOSS_ICON_LEFT) * size;
            double iconY = y + Art.toScreen(BOSS_ICON_DOWN) * size;
            Art.drawAt(gc, unopened ? shadowBossIcon : bossIcon, iconX, iconY, size * BOSS_ICON_SIZE, 0);
        } else if (node.getKind().equals(MapNode.FIGHT)) {
            Art.drawAt(gc, unopened ? shadowEnemyIcon : enemyIcon, x, y, size, 0);
        } else {
            if (unopened) {
                gc.setGlobalAlpha(SHADOW_WORD);
            }
            Hud.word(gc, node.getKind(), x, y + LABEL_DROP);
        }
        gc.setGlobalAlpha(1);
    }
}
