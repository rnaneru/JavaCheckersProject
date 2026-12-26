package checkers.player;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;

import java.util.List;
import java.util.Random;

public final class HeuristicStrategy implements MoveStrategy {
    private final Random random;

    public HeuristicStrategy(long seed) {
        random = new Random(seed);
    }

    @Override
    public Move select(List<Move> legal, Board board) {
        int best = legal.stream().mapToInt(move -> score(move, board)).max().orElseThrow();
        List<Move> top = legal.stream().filter(move -> score(move, board) == best).toList();
        return top.get(random.nextInt(top.size()));
    }

    private int score(Move move, Board board) {
        Piece piece = board.get(move.from());
        int score = move.captured().size() * 100;
        if (!piece.isKing() && move.to().rank() == piece.color().lastRank()) {
            score += 30;
        }
        int advancement = piece.color() == Color.WHITE ? move.to().rank() : 7 - move.to().rank();
        return score + advancement;
    }
}
