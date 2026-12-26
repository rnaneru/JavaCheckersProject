package checkers.game;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Square;
import checkers.rules.RuleSet;
import checkers.ui.NotationParser;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class Game {
    private static final int DRAW_HALFMOVES = 30;

    private final Board board;
    private final RuleSet rules;
    private final MoveHistory history = new MoveHistory();
    private final List<GameListener> listeners = new ArrayList<>();
    private final Deque<MoveCommand> commands = new ArrayDeque<>();
    private final Deque<Integer> quietCounters = new ArrayDeque<>();

    private Color turn;
    private GameState state = GameState.PLAYING;
    private int quietHalfmoves;

    public Game(RuleSet rules) {
        this(Board.standard(), rules, Color.WHITE);
    }

    public Game(Board board, RuleSet rules, Color turn) {
        this.board = board;
        this.rules = rules;
        this.turn = turn;
    }

    public Board board() {
        return board;
    }

    public Color turn() {
        return turn;
    }

    public GameState state() {
        return state;
    }

    public MoveHistory history() {
        return history;
    }

    public void subscribe(GameListener listener) {
        listeners.add(listener);
    }

    public List<Move> legalMoves() {
        return state == GameState.PLAYING ? rules.legalMoves(board, turn) : List.of();
    }

    public void move(Square from, Square to) throws InvalidMoveException {
        List<Move> matches = legalMoves().stream()
                .filter(m -> m.from().equals(from) && m.to().equals(to))
                .toList();
        if (matches.isEmpty()) {
            throw new InvalidMoveException("Ход " + from.notation() + to.notation() + " недопустим");
        }
        if (matches.size() > 1) {
            throw new InvalidMoveException("Ход неоднозначен, укажите полную нотацию: "
                    + NotationParser.notations(matches));
        }
        apply(matches.get(0));
    }

    public void move(String notation) throws InvalidMoveException {
        Move move = NotationParser.findMove(legalMoves(), notation);
        if (move == null) {
            throw new InvalidMoveException("Ход " + notation + " недопустим");
        }
        apply(move);
    }

    public void apply(Move move) throws InvalidMoveException {
        if (state != GameState.PLAYING) {
            throw new InvalidMoveException("Партия уже завершена: " + state.label());
        }
        if (!legalMoves().contains(move)) {
            throw new InvalidMoveException("Недопустимый ход: " + move.notation());
        }
        MoveCommand command = new MoveCommand(board, move);
        command.execute();
        commands.push(command);
        quietCounters.push(quietHalfmoves);
        history.record(turn, move);

        boolean progress = move.isCapture() || !board.get(move.to()).isKing();
        quietHalfmoves = progress ? 0 : quietHalfmoves + 1;

        Color mover = turn;
        turn = turn.opposite();
        listeners.forEach(listener -> listener.movePlayed(mover, move));
        updateState(mover);
        if (state.isOver()) {
            listeners.forEach(listener -> listener.gameOver(state));
        }
    }

    public boolean undo() {
        if (commands.isEmpty()) {
            return false;
        }
        commands.pop().undo();
        quietHalfmoves = quietCounters.pop();
        history.removeLast();
        turn = turn.opposite();
        state = GameState.PLAYING;
        return true;
    }

    private void updateState(Color mover) {
        if (board.count(turn) == 0 || rules.legalMoves(board, turn).isEmpty()) {
            state = mover == Color.WHITE ? GameState.WHITE_WINS : GameState.BLACK_WINS;
        } else if (quietHalfmoves >= DRAW_HALFMOVES) {
            state = GameState.DRAW;
        }
    }
}
