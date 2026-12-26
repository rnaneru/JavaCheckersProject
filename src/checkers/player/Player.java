package checkers.player;

import checkers.game.Game;
import checkers.model.Color;
import checkers.model.Move;

import java.util.List;

public interface Player {
    Color color();

    String name();

    Move chooseMove(Game game, List<Move> legal);
}
