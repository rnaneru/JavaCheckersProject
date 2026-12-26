package checkers.rules;

import checkers.model.Board;
import checkers.model.CaptureMove;
import checkers.model.ChainCaptureMove;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.QuietMove;
import checkers.model.Square;

import java.util.ArrayList;
import java.util.List;

public final class RussianCheckersRules implements RuleSet {
    private static final int[][] DIRECTIONS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    @Override
    public List<Move> legalMoves(Board board, Color color) {
        List<Move> captures = captureMoves(board, color);
        return captures.isEmpty() ? quietMoves(board, color) : captures;
    }

    private List<Move> captureMoves(Board board, Color color) {
        List<Move> result = new ArrayList<>();
        for (Square from : board.squaresOf(color)) {
            Board work = board.copy();
            Piece piece = work.remove(from);
            explore(work, from, from, piece.isKing(), color, new ArrayList<>(), new ArrayList<>(), result);
        }
        return result;
    }

    private void explore(Board work, Square from, Square pos, boolean king, Color color,
                         List<Square> path, List<Square> captured, List<Move> out) {
        boolean extended = false;
        for (int[] direction : DIRECTIONS) {
            if (king) {
                extended |= kingJumps(work, from, pos, color, direction, path, captured, out);
            } else {
                extended |= manJumps(work, from, pos, color, direction, path, captured, out);
            }
        }
        if (!extended && !path.isEmpty()) {
            out.add(build(from, path, captured));
        }
    }

    private boolean manJumps(Board work, Square from, Square pos, Color color, int[] direction,
                             List<Square> path, List<Square> captured, List<Move> out) {
        Square mid = pos.step(direction[0], direction[1]);
        if (mid == null) {
            return false;
        }
        Square landing = mid.step(direction[0], direction[1]);
        if (landing == null || work.get(landing) != null) {
            return false;
        }
        Piece victim = work.get(mid);
        if (victim == null || victim.color() == color || captured.contains(mid)) {
            return false;
        }
        path.add(landing);
        captured.add(mid);
        boolean becomesKing = landing.rank() == color.lastRank();
        explore(work, from, landing, becomesKing, color, path, captured, out);
        path.remove(path.size() - 1);
        captured.remove(captured.size() - 1);
        return true;
    }

    private boolean kingJumps(Board work, Square from, Square pos, Color color, int[] direction,
                              List<Square> path, List<Square> captured, List<Move> out) {
        Square cur = pos.step(direction[0], direction[1]);
        while (cur != null && work.get(cur) == null) {
            cur = cur.step(direction[0], direction[1]);
        }
        if (cur == null) {
            return false;
        }
        Piece victim = work.get(cur);
        if (victim.color() == color || captured.contains(cur)) {
            return false;
        }
        boolean found = false;
        Square landing = cur.step(direction[0], direction[1]);
        while (landing != null && work.get(landing) == null) {
            path.add(landing);
            captured.add(cur);
            explore(work, from, landing, true, color, path, captured, out);
            path.remove(path.size() - 1);
            captured.remove(captured.size() - 1);
            found = true;
            landing = landing.step(direction[0], direction[1]);
        }
        return found;
    }

    private Move build(Square from, List<Square> path, List<Square> captured) {
        if (path.size() == 1) {
            return new CaptureMove(from, path.get(0), captured.get(0));
        }
        return new ChainCaptureMove(from, path, captured);
    }

    private List<Move> quietMoves(Board board, Color color) {
        List<Move> result = new ArrayList<>();
        for (Square from : board.squaresOf(color)) {
            Piece piece = board.get(from);
            for (int[] direction : DIRECTIONS) {
                if (!piece.isKing() && direction[1] != color.forward()) {
                    continue;
                }
                Square to = from.step(direction[0], direction[1]);
                while (to != null && board.get(to) == null) {
                    result.add(new QuietMove(from, to));
                    if (!piece.isKing()) {
                        break;
                    }
                    to = to.step(direction[0], direction[1]);
                }
            }
        }
        return result;
    }
}
