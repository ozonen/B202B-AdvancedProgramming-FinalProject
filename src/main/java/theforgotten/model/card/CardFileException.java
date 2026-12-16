package theforgotten.model.card;

public class CardFileException extends Exception {

    private final int lineNumber;

    public CardFileException(String message, int lineNumber) {
        super("cards.csv, line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
