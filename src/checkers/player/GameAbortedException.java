package checkers.player;

public class GameAbortedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public GameAbortedException(String message) {
        super(message);
    }
}
