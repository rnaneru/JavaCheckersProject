package checkers.model;

import java.util.List;

public final class QuietMove extends Move {
    private final Square landing;

    public QuietMove(Square from, Square landing) {
        super(from);
        this.landing = landing;
    }

    @Override
    public List<Square> path() {
        return List.of(landing);
    }

    @Override
    public List<Square> captured() {
        return List.of();
    }
}
