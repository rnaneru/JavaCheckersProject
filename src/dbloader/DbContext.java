package dbloader;

import java.sql.Connection;

public interface DbContext extends AutoCloseable {
    void initialize();

    Connection connection();

    @Override
    void close();
}
