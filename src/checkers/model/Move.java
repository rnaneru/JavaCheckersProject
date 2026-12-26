package checkers.model;

import java.util.List;
import java.util.Objects;

public abstract class Move {
    private final Square from;

    protected Move(Square from) {
        this.from = from;
    }

    public Square from() {
        return from;
    }

    public Square to() {
        List<Square> path = path();
        return path.get(path.size() - 1);
    }

    public abstract List<Square> path();

    public abstract List<Square> captured();

    public boolean isCapture() {
        return !captured().isEmpty();
    }

    public String notation() {
        StringBuilder sb = new StringBuilder(from.notation());
        for (Square square : path()) {
            sb.append(square.notation());
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Move other)) {
            return false;
        }
        return from.equals(other.from)
                && path().equals(other.path())
                && captured().equals(other.captured());
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, path(), captured());
    }

    @Override
    public String toString() {
        return notation();
    }
}
