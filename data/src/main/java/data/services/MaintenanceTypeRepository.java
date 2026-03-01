package data.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.MaintenanceType;

public final class MaintenanceTypeRepository {
    private final DataSource dataSource;

    public MaintenanceTypeRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(MaintenanceType maintenanceType) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO maintenance_types"
                + " (maintenance_type_name, maintenance_category, typical_interval_km,"
                + " typical_interval_months, typical_cost_estimate, description)"
                + " VALUES (?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING maintenance_type_id")) {

                bindParameters(preparedStatement, maintenanceType, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long maintenanceTypeId = resultSet.getObject(1, Long.class);
                    return maintenanceTypeId;
                }
            }
        }
    }

    public final MaintenanceType findById(long maintenanceTypeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT maintenance_type_id, maintenance_type_name, maintenance_category,"
                + " typical_interval_km, typical_interval_months, typical_cost_estimate,"
                + " description, created_at"
                + " FROM maintenance_types"
                + " WHERE maintenance_type_id = ?")) {

                preparedStatement.setObject(1, maintenanceTypeId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    MaintenanceType maintenanceType = mapRow(resultSet);
                    return maintenanceType;
                }
            }
        }
    }

    public final ArrayList<MaintenanceType> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT maintenance_type_id, maintenance_type_name, maintenance_category,"
                + " typical_interval_km, typical_interval_months, typical_cost_estimate,"
                + " description, created_at"
                + " FROM maintenance_types"
                + " ORDER BY maintenance_type_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<MaintenanceType> maintenanceTypes = new ArrayList<>();
                    while (resultSet.next()) {
                        MaintenanceType maintenanceType = mapRow(resultSet);
                        maintenanceTypes.add(maintenanceType);
                    }
                    return maintenanceTypes;
                }
            }
        }
    }

    public final boolean update(MaintenanceType maintenanceType) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE maintenance_types"
                + " SET maintenance_type_name = ?,"
                + " maintenance_category = ?,"
                + " typical_interval_km = ?,"
                + " typical_interval_months = ?,"
                + " typical_cost_estimate = ?,"
                + " description = ?"
                + " WHERE maintenance_type_id = ?")) {

                bindParameters(preparedStatement, maintenanceType, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long maintenanceTypeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM maintenance_types"
                + " WHERE maintenance_type_id = ?")) {

                preparedStatement.setObject(1, maintenanceTypeId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, MaintenanceType maintenanceType, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, maintenanceType.maintenanceTypeName(), Types.VARCHAR);
        preparedStatement.setObject(2, maintenanceType.maintenanceCategory(), Types.VARCHAR);
        preparedStatement.setObject(3, maintenanceType.typicalIntervalKm(), Types.INTEGER);
        preparedStatement.setObject(4, maintenanceType.typicalIntervalMonths(), Types.INTEGER);
        preparedStatement.setObject(5, maintenanceType.typicalCostEstimate(), Types.NUMERIC);
        preparedStatement.setObject(6, maintenanceType.description(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(7, maintenanceType.maintenanceTypeId(), Types.BIGINT);
        }
    }

    private static final MaintenanceType mapRow(ResultSet resultSet) throws SQLException {
        MaintenanceType maintenanceType = new MaintenanceType(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, String.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, Integer.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, LocalDateTime.class)
        );
        return maintenanceType;
    }
}
