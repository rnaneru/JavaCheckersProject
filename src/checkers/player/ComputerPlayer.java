package checkers.player;

import checkers.game.Game;
import checkers.model.Color;
import checkers.model.Move;

import java.util.List;

public final class ComputerPlayer extends AbstractPlayer {
    private final MoveStrategy strategy;

    public ComputerPlayer(Color color, String name, MoveStrategy strategy) {
        super(color, name);
        this.strategy = strategy;
    }

    @Override
    public Move chooseMove(Game game, List<Move> legal) {
        return strategy.select(legal, game.board());
    }
}
