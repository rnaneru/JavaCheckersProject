package checkers.model;

public enum Color {
    WHITE,
    BLACK;

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public int forward() {
        return this == WHITE ? 1 : -1;
    }

    public int lastRank() {
        return this == WHITE ? 7 : 0;
    }

    public String label() {
        return this == WHITE ? "белые" : "чёрные";
    }
}
