package tests;

import dbloader.BatchWriter;
import dbloader.DbContext;
import dbloader.MatchRecord;
import dbloader.RecordReader;
import dbloader.TransactionManager;
import dbloader.Transformer;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class DbLoaderSelfTest {
    private static int passed;
    private static int failed;

    private DbLoaderSelfTest() {
    }

    private static final class RecordingTx implements TransactionManager {
        int begins;
        int commits;
        int rollbacks;

        @Override
        public void begin() {
            begins++;
        }

        @Override
        public void commit() {
            commits++;
        }

        @Override
        public void rollback() {
            rollbacks++;
        }
    }

    private static final class StubContext implements DbContext {
        int initialized;
        int closed;

        @Override
        public void initialize() {
            initialized++;
        }

        @Override
        public Connection connection() {
            throw new UnsupportedOperationException("Реальное соединение не требуется");
        }

        @Override
        public void close() {
            closed++;
        }
    }

    public static void main(String[] args) {
        List<MatchRecord> records = sampleRecords();
        testChunking(records);
        testUpperCase(records);
        testRepacking(records);
        testPipelineSuccess(records);
        testPipelineRollback(records);
        System.out.printf("Итого: %d PASS, %d FAIL%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static List<MatchRecord> sampleRecords() {
        List<MatchRecord> records = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            records.add(MatchRecord.of("ivanov_" + i, "petrov_" + i,
                    2100 + i, 1950 + i, 40 + i, LocalDate.of(2026, 12, i + 1)));
        }
        return records;
    }

    private static RecordReader memoryReader(List<MatchRecord> records) {
        AtomicInteger index = new AtomicInteger();
        return () -> index.get() < records.size() ? records.get(index.getAndIncrement()) : null;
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

    private static List<Integer> sizes(List<List<MatchRecord>> batches) {
        return batches.stream().map(List::size).toList();
    }

    private static void testChunking(List<MatchRecord> records) {
        List<List<MatchRecord>> batches = new ArrayList<>();
        Iterator<List<MatchRecord>> chunks = memoryReader(records).chunks(3);
        while (chunks.hasNext()) {
            batches.add(chunks.next());
        }
        check(sizes(batches).equals(List.of(3, 3, 1)), "чтение пачками X=3: [3, 3, 1] с остатком");
    }

    private static void testUpperCase(List<MatchRecord> records) {
        List<MatchRecord> transformed = Transformer.upperCase().transformAll(records);
        check(transformed.stream().allMatch(r ->
                        r.whitePlayer().equals(r.whitePlayer().toUpperCase())
                                && r.blackPlayer().equals(r.blackPlayer().toUpperCase())
                                && r.whiteRating() > 0 && r.playedAt() != null),
                "UPPER CASE каждой записи, числа и дата сохранены");
    }

    private static void testRepacking(List<MatchRecord> records) {
        List<List<MatchRecord>> written = new ArrayList<>();
        BatchWriter writer = written::add;
        Iterator<List<MatchRecord>> chunks = memoryReader(records).chunks(3);
        Iterator<List<MatchRecord>> transformed = new Iterator<>() {
            @Override
            public boolean hasNext() {
                return chunks.hasNext();
            }

            @Override
            public List<MatchRecord> next() {
                return Transformer.upperCase().transformAll(chunks.next());
            }
        };
        writer.writeInBatches(transformed, 5);
        check(sizes(written).equals(List.of(5, 2)), "переупаковка X=3 в Y=5: [5, 2]");
    }

    private static void testPipelineSuccess(List<MatchRecord> records) {
        RecordingTx tx = new RecordingTx();
        StubContext context = new StubContext();
        List<List<MatchRecord>> written = new ArrayList<>();
        tx.executePipeline(context, memoryReader(records), Transformer.upperCase(), written::add, 3, 5);
        check(tx.begins == 1 && tx.commits == 1 && tx.rollbacks == 0, "успешный пайплайн: begin + commit");
        check(context.initialized == 1 && context.closed == 1, "контекст инициализирован и закрыт");
        check(sizes(written).equals(List.of(5, 2)), "пайплайн записал пачки [5, 2]");
        check(written.stream().flatMap(List::stream)
                        .allMatch(r -> r.whitePlayer().equals(r.whitePlayer().toUpperCase())),
                "все записи в БД прошли UPPER CASE");
    }

    private static void testPipelineRollback(List<MatchRecord> records) {
        RecordingTx tx = new RecordingTx();
        StubContext context = new StubContext();
        BatchWriter failing = batch -> {
            throw new IllegalStateException("Сбой записи в БД");
        };
        boolean thrown = false;
        try {
            tx.executePipeline(context, memoryReader(records), Transformer.upperCase(), failing, 3, 5);
        } catch (RuntimeException e) {
            thrown = true;
        }
        check(thrown && tx.rollbacks == 1 && tx.commits == 0, "rollback при сбое записи, commit не вызван");
        check(context.closed == 1, "ресурсы закрыты после сбоя");
    }
}
