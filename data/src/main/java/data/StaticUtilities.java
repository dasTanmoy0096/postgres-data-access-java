package data;

import javax.sql.DataSource;

import org.postgresql.ds.PGSimpleDataSource;

public final class StaticUtilities {
    private StaticUtilities() {
    }

    private static final DataSource ApplicationDataSource = initializeDataSource();

    public static final DataSource getDataSource() {
        return ApplicationDataSource;
    }

    private static final PGSimpleDataSource initializeDataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setServerNames(new String[]{"localhost"});
        dataSource.setPortNumbers(new int[]{5432});
        dataSource.setDatabaseName("your_database");
        dataSource.setUser("your_username");
        dataSource.setPassword("your_password");
        dataSource.setApplicationName("Fleet Telemetry & Analytics System/Java");
        return dataSource;
    }
}
