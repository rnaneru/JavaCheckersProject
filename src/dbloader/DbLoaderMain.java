package dbloader;

import java.sql.Connection;

public final class DbLoaderMain {
    private DbLoaderMain() {
    }

    public static void main(String[] args) {
        int x = 3;
        int y = 5;
        String file = "data.csv";
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--x" -> x = Integer.parseInt(args[++i]);
                case "--y" -> y = Integer.parseInt(args[++i]);
                case "--file" -> file = args[++i];
                default -> throw new IllegalArgumentException("Неизвестный аргумент: " + args[i]);
            }
        }
        System.out.printf("Загрузка %s в БД: чтение пачками по %d, запись пачками по %d%n", file, x, y);

        String source = file;
        RecordReader reader = () -> {
            throw new UnsupportedOperationException(
                    "Чтение реального файла не требуется по заданию: " + source);
        };
        BatchWriter writer = batch -> {
            throw new UnsupportedOperationException(
                    "Подключение к реальной БД не требуется по заданию (пачка: " + batch.size() + " записей)");
        };
        DbContext context = new DbContext() {
            @Override
            public void initialize() {
                System.out.println("Контекст БД инициализирован (декларация, без реального подключения)");
            }

            @Override
            public Connection connection() {
                throw new UnsupportedOperationException("Реальное соединение с БД не требуется по заданию");
            }

            @Override
            public void close() {
                System.out.println("Контекст БД закрыт");
            }
        };
        TransactionManager transactions = new TransactionManager() {
            private boolean active;

            @Override
            public void begin() {
                if (active) {
                    throw new IllegalStateException("Транзакция уже открыта");
                }
                active = true;
                System.out.println("Транзакция открыта");
            }

            @Override
            public void commit() {
                requireActive();
                active = false;
                System.out.println("Транзакция зафиксирована");
            }

            @Override
            public void rollback() {
                requireActive();
                active = false;
                System.out.println("Транзакция откачена");
            }

            private void requireActive() {
                if (!active) {
                    throw new IllegalStateException("Нет открытой транзакции");
                }
            }
        };

        transactions.executePipeline(context, reader, Transformer.upperCase(), writer, x, y);
    }
}
