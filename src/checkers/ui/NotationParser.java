package checkers.ui;

import checkers.model.Move;
import checkers.model.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class NotationParser {
    private NotationParser() {
    }

    public static List<Square> parsePath(String notation) {
        String text = notation.trim().toLowerCase();
        if (text.length() < 4 || text.length() % 2 != 0) {
            throw new IllegalArgumentException("Нотация вида e2f3 или e3c5a7, получено: " + notation);
        }
        List<Square> path = new ArrayList<>();
        for (int i = 0; i < text.length(); i += 2) {
            path.add(Square.parse(text.substring(i, i + 2)));
        }
        return path;
    }

    public static Move findMove(List<Move> legal, String notation) {
        List<Square> path;
        try {
            path = parsePath(notation);
        } catch (IllegalArgumentException e) {
            return null;
        }
        List<Move> matches = new ArrayList<>();
        for (Move move : legal) {
            if (path.size() == 2) {
                if (move.from().equals(path.get(0)) && move.to().equals(path.get(1))) {
                    matches.add(move);
                }
            } else {
                List<Square> full = new ArrayList<>();
                full.add(move.from());
                full.addAll(move.path());
                if (full.equals(path)) {
                    matches.add(move);
                }
            }
        }
        return matches.size() == 1 ? matches.get(0) : null;
    }

    public static String notations(List<Move> moves) {
        return moves.stream().map(Move::notation).collect(Collectors.joining(", "));
    }
}
