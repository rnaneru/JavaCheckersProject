package dbloader;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

@FunctionalInterface
public interface RecordReader extends AutoCloseable {
    MatchRecord readNext() throws IOException;

    default Iterator<List<MatchRecord>> chunks(int x) {
        if (x <= 0) {
            throw new IllegalArgumentException("Размер пачки чтения X должен быть положительным: " + x);
        }
        return new Iterator<>() {
            private List<MatchRecord> next;
            private boolean finished;

            @Override
            public boolean hasNext() {
                if (next == null && !finished) {
                    List<MatchRecord> batch = new ArrayList<>(x);
                    try {
                        while (batch.size() < x) {
                            MatchRecord record = readNext();
                            if (record == null) {
                                finished = true;
                                break;
                            }
                            batch.add(record);
                        }
                    } catch (IOException e) {
                        throw new UncheckedIOException("Ошибка чтения пачки из файла", e);
                    }
                    if (!batch.isEmpty()) {
                        next = batch;
                    }
                }
                return next != null;
            }

            @Override
            public List<MatchRecord> next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Пачек больше нет");
                }
                List<MatchRecord> batch = next;
                next = null;
                return batch;
            }
        };
    }

    @Override
    default void close() {
    }
}
