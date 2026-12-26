package checkers.game;

import checkers.model.Board;
import checkers.model.King;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.Square;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MoveCommand {
    private final Board board;
    private final Move move;
    private final Map<Square, Piece> capturedPieces = new LinkedHashMap<>();
    private Piece movedPiece;

    public MoveCommand(Board board, Move move) {
        this.board = board;
        this.move = move;
    }

    public Move move() {
        return move;
    }

    public void execute() {
        movedPiece = board.remove(move.from());
        for (Square square : move.captured()) {
            capturedPieces.put(square, board.remove(square));
        }
        Piece placed = movedPiece;
        if (!movedPiece.isKing() && promotes()) {
            placed = new King(movedPiece);
        }
        board.set(move.to(), placed);
    }

    public void undo() {
        board.remove(move.to());
        board.set(move.from(), movedPiece);
        capturedPieces.forEach(board::set);
        capturedPieces.clear();
    }

    private boolean promotes() {
        int lastRank = movedPiece.color().lastRank();
        return move.path().stream().anyMatch(square -> square.rank() == lastRank);
    }
}
