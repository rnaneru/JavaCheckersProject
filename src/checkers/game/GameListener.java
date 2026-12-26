package checkers.game;

import checkers.model.Color;
import checkers.model.Move;

public interface GameListener {
    void movePlayed(Color player, Move move);

    default void gameOver(GameState state) {
    }
}
