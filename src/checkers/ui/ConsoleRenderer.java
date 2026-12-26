package checkers.ui;

import checkers.model.Board;
import checkers.model.Piece;
import checkers.model.Square;

public final class ConsoleRenderer {
    private static final String FILES = "  a b c d e f g h";

    public String render(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append(FILES).append('\n');
        for (int rank = Square.SIZE - 1; rank >= 0; rank--) {
            sb.append(rank + 1).append(' ');
            for (int file = 0; file < Square.SIZE; file++) {
                Square square = Square.at(file, rank);
                Piece piece = board.get(square);
                char cell = piece != null ? piece.symbol().charAt(0) : (square.isDark() ? '.' : ' ');
                sb.append(cell).append(' ');
            }
            sb.append(rank + 1).append('\n');
        }
        sb.append(FILES).append('\n');
        return sb.toString();
    }

    public void print(Board board) {
        System.out.print(render(board));
    }
}
