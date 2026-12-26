package checkers.model;

import java.util.ArrayList;
import java.util.List;

public final class Board {
    private final Piece[][] cells;

    public Board() {
        cells = new Piece[Square.SIZE][Square.SIZE];
    }

    public static Board standard() {
        Board board = new Board();
        for (int file = 0; file < Square.SIZE; file++) {
            for (int rank = 0; rank < Square.SIZE; rank++) {
                Square square = Square.at(file, rank);
                if (!square.isDark()) {
                    continue;
                }
                if (rank <= 2) {
                    board.set(square, new Man(Color.WHITE));
                } else if (rank >= 5) {
                    board.set(square, new Man(Color.BLACK));
                }
            }
        }
        return board;
    }

    public Piece get(Square square) {
        return cells[square.file()][square.rank()];
    }

    public void set(Square square, Piece piece) {
        cells[square.file()][square.rank()] = piece;
    }

    public Piece remove(Square square) {
        Piece piece = get(square);
        set(square, null);
        return piece;
    }

    public Board copy() {
        Board copy = new Board();
        for (int file = 0; file < Square.SIZE; file++) {
            for (int rank = 0; rank < Square.SIZE; rank++) {
                copy.cells[file][rank] = cells[file][rank];
            }
        }
        return copy;
    }

    public int count(Color color) {
        int count = 0;
        for (Piece[] column : cells) {
            for (Piece piece : column) {
                if (piece != null && piece.color() == color) {
                    count++;
                }
            }
        }
        return count;
    }

    public List<Square> squaresOf(Color color) {
        List<Square> squares = new ArrayList<>();
        for (int file = 0; file < Square.SIZE; file++) {
            for (int rank = 0; rank < Square.SIZE; rank++) {
                Piece piece = cells[file][rank];
                if (piece != null && piece.color() == color) {
                    squares.add(Square.at(file, rank));
                }
            }
        }
        return squares;
    }
}
