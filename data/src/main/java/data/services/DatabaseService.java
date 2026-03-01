package data.services;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import data.StaticUtilities;

public final class DatabaseService {
    private final DataSource dataSource;

    public DatabaseService() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final boolean verifyConnectivity() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                try (ResultSet resultSet = statement.executeQuery("SELECT 1")) {
                    boolean hasResult = resultSet.next();
                    return hasResult;
                }
            }
        }
    }
}
