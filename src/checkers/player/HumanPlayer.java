package checkers.player;

import checkers.game.Game;
import checkers.game.InvalidMoveException;
import checkers.model.Color;
import checkers.model.Move;
import checkers.ui.NotationParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public final class HumanPlayer extends AbstractPlayer {
    private final BufferedReader input;

    public HumanPlayer(Color color, String name, BufferedReader input) {
        super(color, name);
        this.input = input;
    }

    @Override
    public Move chooseMove(Game game, List<Move> legal) {
        int attempts = 0;
        while (true) {
            System.out.printf("%s (%s), ваш ход (например e2f3; 'moves' — список, 'quit' — выход): ",
                    name(), color().label());
            try {
                String line = input.readLine();
                if (line == null) {
                    throw new GameAbortedException("Ввод закрыт, партия прервана");
                }
                line = line.trim();
                if (line.equals("quit")) {
                    throw new GameAbortedException("Выход по команде quit");
                } else if (line.equals("moves")) {
                    System.out.println("Возможные ходы: " + NotationParser.notations(legal));
                    continue;
                } else if (line.equals("help")) {
                    System.out.println("Ход задаётся нотацией e2f3, цепное взятие — e3c5a7. "
                            + "Команды: moves, quit.");
                    continue;
                }
                Move move = NotationParser.findMove(legal, line);
                if (move == null) {
                    throw new InvalidMoveException("Недопустимый ход: " + line);
                }
                return move;
            } catch (InvalidMoveException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } finally {
                attempts++;
                if (attempts == 3) {
                    System.out.println("Подсказка: введите 'moves', чтобы увидеть все допустимые ходы.");
                }
            }
        }
    }
}
