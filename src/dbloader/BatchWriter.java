package dbloader;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@FunctionalInterface
public interface BatchWriter extends AutoCloseable {
    void writeBatch(List<MatchRecord> batch) throws SQLException;

    default void writeInBatches(Iterator<List<MatchRecord>> source, int y) {
        if (y <= 0) {
            throw new IllegalArgumentException("Размер пачки записи Y должен быть положительным: " + y);
        }
        List<MatchRecord> buffer = new ArrayList<>(y);
        while (source.hasNext()) {
            buffer.addAll(source.next());
            while (buffer.size() >= y) {
                List<MatchRecord> batch = new ArrayList<>(buffer.subList(0, y));
                buffer.subList(0, y).clear();
                flush(batch);
            }
        }
        if (!buffer.isEmpty()) {
            flush(new ArrayList<>(buffer));
        }
    }

    private void flush(List<MatchRecord> batch) {
        try {
            writeBatch(batch);
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка записи пачки в БД", e);
        }
    }

    @Override
    default void close() {
    }
}
