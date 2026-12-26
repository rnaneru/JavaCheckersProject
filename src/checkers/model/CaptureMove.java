package checkers.model;

import java.util.List;

public class CaptureMove extends Move {
    private final Square landing;
    private final Square victim;

    public CaptureMove(Square from, Square landing, Square victim) {
        super(from);
        this.landing = landing;
        this.victim = victim;
    }

    @Override
    public List<Square> path() {
        return List.of(landing);
    }

    @Override
    public List<Square> captured() {
        return List.of(victim);
    }
}
