package checkers.game;

import checkers.model.Color;
import checkers.model.Move;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class MoveHistory {
    public record Entry(int number, Color player, Move move, LocalDateTime timestamp) {
    }

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Entry> entries = new ArrayList<>();

    void record(Color player, Move move) {
        entries.add(new Entry(entries.size() + 1, player, move, LocalDateTime.now()));
    }

    void removeLast() {
        if (!entries.isEmpty()) {
            entries.remove(entries.size() - 1);
        }
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    public String summary() {
        StringBuilder sb = new StringBuilder("История партии:\n");
        for (Entry entry : entries) {
            sb.append(String.format("%3d. [%s] %-7s %-12s %s%n",
                    entry.number(), TIME_FORMAT.format(entry.timestamp()),
                    entry.player().label(), entry.move().notation(),
                    entry.move().isCapture() ? "взятие" : "ход"));
        }
        return sb.toString();
    }
}
