package checkers.player;

import checkers.model.Color;

import java.io.BufferedReader;

public final class PlayerFactory {
    private PlayerFactory() {
    }

    public static Player[] create(String mode, Color humanSide, BufferedReader input, long seed) {
        return switch (mode) {
            case "human" -> new Player[]{
                    new HumanPlayer(Color.WHITE, "Игрок 1", input),
                    new HumanPlayer(Color.BLACK, "Игрок 2", input)
            };
            case "computer" -> {
                Player human = new HumanPlayer(humanSide, "Человек", input);
                Player computer = new ComputerPlayer(humanSide.opposite(), "Компьютер",
                        new HeuristicStrategy(seed));
                yield humanSide == Color.WHITE
                        ? new Player[]{human, computer}
                        : new Player[]{computer, human};
            }
            default -> throw new IllegalArgumentException("Неизвестный режим: " + mode);
        };
    }
}
