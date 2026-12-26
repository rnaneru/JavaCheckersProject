package checkers.model;

import java.util.List;

public final class ChainCaptureMove extends CaptureMove {
    private final List<Square> landings;
    private final List<Square> victims;

    public ChainCaptureMove(Square from, List<Square> landings, List<Square> victims) {
        super(from, landings.get(0), victims.get(0));
        if (landings.size() < 2 || landings.size() != victims.size()) {
            throw new IllegalArgumentException("Цепное взятие требует не менее двух прыжков");
        }
        this.landings = List.copyOf(landings);
        this.victims = List.copyOf(victims);
    }

    @Override
    public List<Square> path() {
        return landings;
    }

    @Override
    public List<Square> captured() {
        return victims;
    }
}
