package checkers.model;

public abstract class Piece {
    private final Color color;

    protected Piece(Color color) {
        this.color = color;
    }

    public Color color() {
        return color;
    }

    public abstract boolean isKing();

    public abstract String symbol();

    @Override
    public String toString() {
        return symbol();
    }
}
