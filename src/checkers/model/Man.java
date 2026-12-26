package checkers.model;

public final class Man extends Piece {
    public Man(Color color) {
        super(color);
    }

    @Override
    public boolean isKing() {
        return false;
    }

    @Override
    public String symbol() {
        return color() == Color.WHITE ? "w" : "b";
    }
}
