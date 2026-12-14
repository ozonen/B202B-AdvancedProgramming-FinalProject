package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.app.Mouse;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.model.run.MapNode;
import chiaroscuro.model.run.Run;
import chiaroscuro.model.run.RunMap;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import javafx.scene.canvas.GraphicsContext;

public class MapState implements GameState {

    private static final double BOTTOM_ROW = 530;
    private static final double TOP_ROW = 120;
    private static final double SPACING = 210;
    private static final double NODE_SIZE = 46;

    private final GameStateMachine machine;
    private final Run run;
    private final RunMap map;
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
        for (MapNode node : map.getNodes()) {
            if (map.canTravelTo(node) && mouse.clickedOn(nodeX(node) - NODE_SIZE / 2, nodeY(node) - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE)) {
                walkInto(node);
                return;
            }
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
        gc.setFill(Palette.BACKGROUND);
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());

        paintPaths(gc);
        int light = run.getFlame().getLight();
        for (MapNode node : map.getNodes()) {
            paintNode(gc, node, light);
        }

        Hud.flame(gc, run.getFlame(), 20, 30);
        Hud.label(gc, run.getHero().getName() + "   deck " + run.getDeck().size(), 480, 30);
        Hud.health(gc, run.getHero(), 760, 14, 180);
        Hud.label(gc, message, 480, 610);
    }

    private void paintPaths(GraphicsContext gc) {
        gc.setStroke(Palette.PANEL);
        gc.setLineWidth(2);
        for (MapNode from : map.getNodes()) {
            for (MapNode to : map.getNodes()) {
                if (to.getRow() == from.getRow() + 1) {
                    gc.strokeLine(nodeX(from), nodeY(from), nodeX(to), nodeY(to));
                }
            }
        }
    }

    private void paintNode(GraphicsContext gc, MapNode node, int light) {
        double x = nodeX(node);
        double y = nodeY(node);
        boolean seen = map.canSee(node, light);
        boolean next = map.canTravelTo(node);

        gc.setFill(node == map.getCurrent() ? Palette.HIGHLIGHT : Palette.PANEL);
        gc.fillOval(x - NODE_SIZE / 2, y - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);
        gc.setStroke(next ? Palette.HIGHLIGHT : Palette.LINE);
        gc.setLineWidth(next ? 3 : 1);
        gc.strokeOval(x - NODE_SIZE / 2, y - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);

        String label = seen ? node.getKind() : "?";
        Hud.label(gc, label, x, y + NODE_SIZE / 2 + 20);
    }
}
