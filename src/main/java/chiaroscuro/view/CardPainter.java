package chiaroscuro.view;

import chiaroscuro.model.card.Card;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;

public class CardPainter {

    public static final double WIDTH = 116;
    public static final double HEIGHT = 166;

    public static void paint(GraphicsContext gc, Card card, double x, double y, int light, boolean playable) {
        gc.setFill(Palette.PANEL);
        gc.fillRect(x, y, WIDTH, HEIGHT);
        gc.setStroke(playable ? Palette.HIGHLIGHT : Palette.LINE);
        gc.setLineWidth(2);
        gc.strokeRect(x + 1, y + 1, WIDTH - 2, HEIGHT - 2);

        Shell.paint(gc, x + 18, y + 50, WIDTH - 36, 56, Palette.LINE);

        gc.setFill(Palette.TEXT);
        gc.setFont(Palette.MEDIUM);
        gc.fillText(String.valueOf(card.costIn(light)), x + 8, y + 22);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(card.getName(), x + WIDTH / 2, y + 42, WIDTH - 16);
        gc.setFont(Palette.SMALL);
        gc.fillText(card.describe(light), x + WIDTH / 2, y + 128, WIDTH - 16);
        gc.fillText(card.flameText(), x + WIDTH / 2, y + 146, WIDTH - 16);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Palette.LINE);
        gc.fillText(card.getKind(), x + WIDTH - 8, y + 20);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
