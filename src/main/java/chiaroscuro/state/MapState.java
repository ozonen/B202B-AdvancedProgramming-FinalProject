package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.model.run.MapNode;
import chiaroscuro.model.run.Run;
import chiaroscuro.model.run.RunMap;
import chiaroscuro.view.Art;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Layer;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;

public class MapState implements GameState {

    private static final double BOTTOM_ROW = 615;
    private static final double TOP_ROW = 135;
    private static final double SPACING = 210;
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
    private MapNode hovered;
    private String message = "pick the next room";

    public MapState(GameStateMachine machine, Run run) {
        this.machine = machine;
        this.run = run;
        this.map = run.getMap();
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public void update(Keyboard keyboard, Mouse mouse, double seconds) {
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
            machine.change(new CombatState(machine, run, this));
        } else if (node.getKind().equals(MapNode.SHRINE)) {
            run.getFlame().feed(FlameMeter.MAX_FLAME);
            message = "shrine: flame back to " + FlameMeter.MAX_FLAME;
        } else {
            message = "prize: " + run.takePrize().getName() + " added to deck";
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
        int light = run.getFlame().getLight();
        for (MapNode node : map.getNodes()) {
            paintNode(gc, node, light);
        }

        Hud.flame(gc, run.getFlame(), 30, 40);
        Hud.label(gc, run.getHero().getName() + "   deck " + run.getDeck().size(), 480, 40);
        Hud.health(gc, run.getHero(), 750, 22, 180);
        Hud.label(gc, message, 480, 690);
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

    private void paintNode(GraphicsContext gc, MapNode node, int light) {
        double x = nodeX(node);
        double y = nodeY(node);
        boolean seen = map.canSee(node, light);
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
