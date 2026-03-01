package logic.services;

import java.sql.SQLException;

import data.services.DatabaseService;

public final class SystemService {
    private final DatabaseService databaseService;

    public SystemService() {
        databaseService = new DatabaseService();
    }

    public final boolean verifyDatabaseConnectivity() throws SQLException {
        boolean isConnected = databaseService.verifyConnectivity();
        return isConnected;
    }
}
