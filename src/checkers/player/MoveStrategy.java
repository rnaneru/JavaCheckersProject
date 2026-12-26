package checkers.player;

import checkers.model.Board;
import checkers.model.Move;

import java.util.List;

public interface MoveStrategy {
    Move select(List<Move> legal, Board board);
}
