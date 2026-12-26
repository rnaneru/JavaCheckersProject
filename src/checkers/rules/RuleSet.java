package checkers.rules;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;

import java.util.List;

public interface RuleSet {
    List<Move> legalMoves(Board board, Color color);
}
