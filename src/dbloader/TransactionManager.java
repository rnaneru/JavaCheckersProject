package dbloader;

import java.util.Iterator;
import java.util.List;

public interface TransactionManager {
    void begin();

    void commit();

    void rollback();

    default void runInTransaction(Runnable pipeline) {
        begin();
        try {
            pipeline.run();
            commit();
        } catch (RuntimeException e) {
            rollback();
            throw e;
        }
    }

    default void executePipeline(DbContext context, RecordReader reader, Transformer transformer,
                                 BatchWriter writer, int x, int y) {
        context.initialize();
        try {
            runInTransaction(() -> {
                Iterator<List<MatchRecord>> chunks = reader.chunks(x);
                Iterator<List<MatchRecord>> transformed = new Iterator<>() {
                    @Override
                    public boolean hasNext() {
                        return chunks.hasNext();
                    }

                    @Override
                    public List<MatchRecord> next() {
                        return transformer.transformAll(chunks.next());
                    }
                };
                writer.writeInBatches(transformed, y);
            });
        } finally {
            closeQuietly(writer);
            closeQuietly(reader);
            closeQuietly(context);
        }
    }

    private static void closeQuietly(AutoCloseable closeable) {
        try {
            closeable.close();
        } catch (Exception e) {
            System.err.println("Ошибка закрытия ресурса: " + e.getMessage());
        }
    }
}
