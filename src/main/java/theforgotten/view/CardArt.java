package theforgotten.view;

import theforgotten.app.Mouse;
import theforgotten.model.card.Card;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardArt {

    private static final double SIZE = 0.88;
    private static final double SHADOW = 0.6;
    private static final double PICTURE_Y = -91.5;
    private static final double NAME_Y = 18;
    private static final double EFFECT_Y = 42;
    private static final double LINE_STEP = 18;
    private static final double BOTTOM_Y = 86;
    private static final double TEXT_WIDTH = 120;
    private static final double BOTTOM_X = 32;

    private final Layer base;
    private final Layer darkBase;
    private final Map<String, Layer> pictures = new HashMap<>();
    private final Map<String, Layer> darkPictures = new HashMap<>();

    public CardArt(String heroName, List<Card> deck) {
        base = Art.load("/art/cards/" + heroName + "CardBase.png");
        darkBase = Art.shade(base, SHADOW);
        for (Card card : deck) {
            String picture = card.getPicture();
            if (!picture.equals("none") && !pictures.containsKey(picture)) {
                Layer layer = Art.load("/art/cards/" + picture + ".png");
                pictures.put(picture, layer);
                darkPictures.put(picture, Art.shade(layer, SHADOW));
            }
        }
    }

    public void draw(GraphicsContext gc, Card card, double x, double y, double degrees,
                     boolean lit, boolean affordable, int usesLeft) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(degrees);
        paintCentred(gc, lit ? base : darkBase, 0);
        Layer picture = lit ? pictures.get(card.getPicture()) : darkPictures.get(card.getPicture());
        if (picture != null) {
            paintCentred(gc, picture, Art.toScreen(PICTURE_Y) * SIZE);
        }

        Color text = lit ? Palette.TEXT : Palette.LINE;
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(text);
        gc.setFont(Palette.MEDIUM);
        gc.fillText(card.getName(), 0, NAME_Y, TEXT_WIDTH);
        gc.setFont(Palette.SMALL);
        String[] lines = card.describe().split("\n");
        for (int i = 0; i < lines.length; i++) {
            gc.fillText(lines[i], 0, EFFECT_Y + i * LINE_STEP, TEXT_WIDTH);
        }

        gc.setFont(Palette.TINY);
        gc.setFill(affordable ? text : Palette.DANGER);
        if (card.isUnique()) {
            gc.fillText(card.getCost() + " mana", -BOTTOM_X, BOTTOM_Y);
            gc.setFill(text);
            gc.fillText(usesLeft + "/" + card.getUsesPerFight() + " uses", BOTTOM_X, BOTTOM_Y);
        } else {
            gc.fillText(card.getCost() + " mana", 0, BOTTOM_Y);
        }
        gc.setTextAlign(TextAlignment.LEFT);
        gc.restore();
    }

    private void paintCentred(GraphicsContext gc, Layer layer, double y) {
        double width = layer.getWidth() * SIZE;
        double height = layer.getHeight() * SIZE;
        gc.drawImage(layer.getPicture(), -width / 2, y - height / 2, width, height);
    }

    public boolean isUnder(Mouse mouse, double x, double y, double degrees) {
        double angle = Math.toRadians(-degrees);
        double dx = mouse.getX() - x;
        double dy = mouse.getY() - y;
        double alongX = dx * Math.cos(angle) - dy * Math.sin(angle);
        double alongY = dx * Math.sin(angle) + dy * Math.cos(angle);
        return Math.abs(alongX) <= base.getWidth() * SIZE / 2 && Math.abs(alongY) <= base.getHeight() * SIZE / 2;
    }
}
