package checkers.model;

public final class King extends Piece {
    public King(Color color) {
        super(color);
    }

    public King(Piece promoted) {
        this(promoted.color());
    }

    @Override
    public boolean isKing() {
        return true;
    }

    @Override
    public String symbol() {
        return color() == Color.WHITE ? "W" : "B";
    }
}
