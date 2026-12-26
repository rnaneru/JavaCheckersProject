package tests;

import checkers.game.Game;
import checkers.game.GameState;
import checkers.game.InvalidMoveException;
import checkers.model.Board;
import checkers.model.Color;
import checkers.model.King;
import checkers.model.Man;
import checkers.model.Move;
import checkers.model.Square;
import checkers.player.HeuristicStrategy;
import checkers.player.MoveStrategy;
import checkers.rules.RussianCheckersRules;

import java.util.ArrayList;
import java.util.List;

public final class CheckersSelfTest {
    private static int passed;
    private static int failed;

    private CheckersSelfTest() {
    }

    public static void main(String[] args) throws InvalidMoveException {
        if (args.length > 0 && args[0].equals("generate-demo")) {
            generateDemo();
            return;
        }
        testInitialSetup();
        testIllegalQuietMove();
        testOpponentPiece();
        testMandatoryCapture();
        testBackwardCapture();
        testChainCapture();
        testFlyingKing();
        testKingCapture();
        testPromotionQuiet();
        testPromotionMidChain();
        testTurkishStrike();
        testWinByElimination();
        testUndo();
        System.out.printf("Итого: %d PASS, %d FAIL%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static Game game(Board board) {
        return new Game(board, new RussianCheckersRules(), Color.WHITE);
    }

    private static Square sq(String notation) {
        return Square.parse(notation);
    }

    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static void expectInvalid(Game game, String notation, String name) {
        try {
            game.move(notation);
            check(false, name);
        } catch (InvalidMoveException e) {
            check(true, name);
        }
    }

    private static boolean hasMove(Game game, String notation) {
        return game.legalMoves().stream().anyMatch(m -> m.notation().equals(notation));
    }

    private static void testInitialSetup() {
        Board board = Board.standard();
        check(board.count(Color.WHITE) == 12 && board.count(Color.BLACK) == 12, "начальная расстановка 12 на 12");
        check(new Game(new RussianCheckersRules()).legalMoves().size() == 7, "7 ходов в дебюте");
    }

    private static void testIllegalQuietMove() {
        expectInvalid(new Game(new RussianCheckersRules()), "a3a4", "ход не по диагонали отклонён");
    }

    private static void testOpponentPiece() {
        expectInvalid(new Game(new RussianCheckersRules()), "b6a5", "ход чужой фигурой отклонён");
    }

    private static void testMandatoryCapture() {
        Board board = new Board();
        board.set(sq("c3"), new Man(Color.WHITE));
        board.set(sq("d4"), new Man(Color.BLACK));
        Game game = game(board);
        check(hasMove(game, "c3e5"), "взятие c3e5 доступно");
        expectInvalid(game, "c3b4", "тихий ход при обязательном взятии отклонён");
    }

    private static void testBackwardCapture() {
        Board board = new Board();
        board.set(sq("c3"), new Man(Color.WHITE));
        board.set(sq("b2"), new Man(Color.BLACK));
        check(hasMove(game(board), "c3a1"), "простая шашка бьёт назад");
    }

    private static void testChainCapture() {
        Board board = new Board();
        board.set(sq("c3"), new Man(Color.WHITE));
        board.set(sq("d4"), new Man(Color.BLACK));
        board.set(sq("f6"), new Man(Color.BLACK));
        Game game = game(board);
        check(hasMove(game, "c3e5g7"), "цепное взятие c3e5g7");
        check(!hasMove(game, "c3e5"), "цепочку нельзя прервать на середине");
    }

    private static void testFlyingKing() {
        Board board = new Board();
        board.set(sq("a1"), new King(Color.WHITE));
        check(hasMove(game(board), "a1h8"), "летающая дамка a1h8");
    }

    private static void testKingCapture() {
        Board board = new Board();
        board.set(sq("a1"), new King(Color.WHITE));
        board.set(sq("d4"), new Man(Color.BLACK));
        Game game = game(board);
        List<Move> legal = game.legalMoves();
        check(legal.size() == 4 && legal.stream().allMatch(m -> m.captured().size() == 1),
                "дамка бьёт d4 с любой клетки за ней");
    }

    private static void testPromotionQuiet() throws InvalidMoveException {
        Board board = new Board();
        board.set(sq("g7"), new Man(Color.WHITE));
        board.set(sq("a7"), new Man(Color.BLACK));
        Game game = game(board);
        game.move("g7h8");
        check(board.get(sq("h8")).isKing(), "превращение в дамку тихим ходом");
    }

    private static void testPromotionMidChain() throws InvalidMoveException {
        Board board = new Board();
        board.set(sq("b6"), new Man(Color.WHITE));
        board.set(sq("c7"), new Man(Color.BLACK));
        board.set(sq("f6"), new Man(Color.BLACK));
        Game game = game(board);
        expectInvalid(game, "b6d8", "после превращения обязано продолжить взятие");
        check(hasMove(game, "b6d8g5") || hasMove(game, "b6d8h4"), "цепочка с превращением посреди взятия");
        game.move("b6d8g5");
        check(board.get(sq("g5")).isKing(), "шашка стала дамкой посреди цепочки");
    }

    private static void testTurkishStrike() {
        Board board = new Board();
        board.set(sq("c1"), new King(Color.WHITE));
        board.set(sq("d2"), new Man(Color.BLACK));
        Game game = game(board);
        check(game.legalMoves().stream().allMatch(m -> m.captured().size() == 1),
                "битая шашка не бьётся повторно (турецкий удар)");
    }

    private static void testWinByElimination() throws InvalidMoveException {
        Board board = new Board();
        board.set(sq("c3"), new Man(Color.WHITE));
        board.set(sq("d4"), new Man(Color.BLACK));
        Game game = game(board);
        game.move("c3e5");
        check(game.state() == GameState.WHITE_WINS, "победа при уничтожении всех фигур");
    }

    private static void testUndo() throws InvalidMoveException {
        Game game = new Game(new RussianCheckersRules());
        game.move("a3b4");
        check(game.undo(), "undo возвращает ход");
        check(game.board().get(sq("a3")) != null && game.board().get(sq("b4")) == null
                        && game.turn() == Color.WHITE && game.history().entries().isEmpty(),
                "позиция и очередь восстановлены после undo");
    }

    private static void generateDemo() throws InvalidMoveException {
        for (long seed = 1; seed <= 300; seed++) {
            Game game = new Game(new RussianCheckersRules());
            MoveStrategy white = new HeuristicStrategy(seed);
            MoveStrategy black = new HeuristicStrategy(seed * 31 + 7);
            List<String> notations = new ArrayList<>();
            while (!game.state().isOver() && notations.size() < 100) {
                MoveStrategy strategy = game.turn() == Color.WHITE ? white : black;
                Move move = strategy.select(game.legalMoves(), game.board());
                game.apply(move);
                notations.add(move.notation());
            }
            boolean decisive = game.state() == GameState.WHITE_WINS || game.state() == GameState.BLACK_WINS;
            if (decisive && notations.size() <= 80) {
                System.out.println("seed=" + seed + " moves=" + notations.size() + " result=" + game.state());
                notations.forEach(System.out::println);
                return;
            }
        }
        System.out.println("Результативная демо-партия не найдена");
    }
}
