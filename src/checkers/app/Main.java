package checkers.app;

import checkers.game.Game;
import checkers.game.GameListener;
import checkers.game.GameState;
import checkers.game.InvalidMoveException;
import checkers.model.Color;
import checkers.model.Move;
import checkers.player.GameAbortedException;
import checkers.player.Player;
import checkers.player.PlayerFactory;
import checkers.rules.RussianCheckersRules;
import checkers.ui.ConsoleRenderer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

public final class Main {
    private static final String USAGE = """
            Использование: run.sh <demo|computer|human> [--side white|black] [--seed N]
              demo     — автоматическая демонстрационная партия
              computer — игра против компьютера (--side задаёт сторону человека)
              human    — игра двух пользователей за одной консолью
            """;

    private Main() {
    }

    public static void main(String[] args) {
        String mode = null;
        Color side = Color.WHITE;
        long seed = 42;
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--mode" -> mode = args[++i];
                    case "--side" -> side = parseSide(args[++i]);
                    case "--seed" -> seed = Long.parseLong(args[++i]);
                    default -> {
                        if (args[i].startsWith("--")) {
                            throw new IllegalArgumentException("Неизвестный аргумент: " + args[i]);
                        }
                        if (mode != null) {
                            throw new IllegalArgumentException("Лишний аргумент: " + args[i]);
                        }
                        mode = args[i];
                    }
                }
            }
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            System.err.println("Ошибка аргументов: " + e.getMessage());
            System.err.print(USAGE);
            System.exit(2);
            return;
        }
        if (mode == null) {
            System.err.print(USAGE);
            System.exit(2);
            return;
        }
        switch (mode) {
            case "demo" -> runDemo();
            case "computer", "human" -> runGame(mode, side, seed);
            default -> {
                System.err.println("Неизвестный режим: " + mode);
                System.err.print(USAGE);
                System.exit(2);
            }
        }
    }

    private static Color parseSide(String value) {
        return switch (value.toLowerCase()) {
            case "white" -> Color.WHITE;
            case "black" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Сторона должна быть white или black: " + value);
        };
    }

    private static void runGame(String mode, Color side, long seed) {
        Game game = new Game(new RussianCheckersRules());
        ConsoleRenderer renderer = new ConsoleRenderer();
        game.subscribe((player, move) ->
                System.out.printf("Ход %s (%s): %s%s%n", player.label(), mode,
                        move.notation(), move.isCapture() ? " — взятие" : ""));
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        Player[] players = PlayerFactory.create(mode, side, input, seed);
        System.out.println("Режим: " + mode + ". Белые начинают. Дамка обозначается заглавной буквой.");
        try {
            while (!game.state().isOver()) {
                renderer.print(game.board());
                List<Move> legal = game.legalMoves();
                Player player = players[game.turn().ordinal()];
                Move move = player.chooseMove(game, legal);
                game.apply(move);
            }
        } catch (InvalidMoveException e) {
            System.err.println("Недопустимый ход: " + e.getMessage());
        } catch (GameAbortedException e) {
            System.out.println(e.getMessage());
        } finally {
            renderer.print(game.board());
            System.out.println("Итог: " + game.state().label());
            System.out.print(game.history().summary());
        }
    }

    private static void runDemo() {
        Game game = new Game(new RussianCheckersRules());
        ConsoleRenderer renderer = new ConsoleRenderer();
        game.subscribe(new GameListener() {
            @Override
            public void movePlayed(Color player, Move move) {
                System.out.printf("Демо: %s играют %s%s%n", player.label(), move.notation(),
                        move.isCapture() ? " (взятие)" : "");
            }

            @Override
            public void gameOver(GameState state) {
                System.out.println("Демо завершено: " + state.label());
            }
        });
        System.out.println("Демонстрационная партия русских шашек.");
        for (String notation : DemoScript.MOVES) {
            renderer.print(game.board());
            try {
                game.move(notation);
                Thread.sleep(250);
            } catch (InvalidMoveException e) {
                throw new IllegalStateException("Демо-сценарий содержит недопустимый ход: " + notation, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        renderer.print(game.board());
        System.out.println("Итог: " + game.state().label());
        System.out.print(game.history().summary());
    }
}
