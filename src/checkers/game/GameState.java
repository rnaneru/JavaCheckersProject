package checkers.game;

public enum GameState {
    PLAYING,
    WHITE_WINS,
    BLACK_WINS,
    DRAW;

    public boolean isOver() {
        return this != PLAYING;
    }

    public String label() {
        return switch (this) {
            case PLAYING -> "партия продолжается";
            case WHITE_WINS -> "победа белых";
            case BLACK_WINS -> "победа чёрных";
            case DRAW -> "ничья";
        };
    }
}
