package checkers.player;

import checkers.model.Color;

public abstract class AbstractPlayer implements Player {
    private final Color color;
    private final String name;

    protected AbstractPlayer(Color color, String name) {
        this.color = color;
        this.name = name;
    }

    @Override
    public Color color() {
        return color;
    }

    @Override
    public String name() {
        return name;
    }
}
