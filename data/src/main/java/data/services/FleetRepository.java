package data.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.Fleet;

public final class FleetRepository {
    private final DataSource dataSource;

    public FleetRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Fleet fleet) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO fleets"
                + " (organization_id, fleet_name, fleet_code, fleet_type, description,"
                + " manager_name, manager_email, manager_phone, is_active)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING fleet_id")) {

                bindParameters(preparedStatement, fleet, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long fleetId = resultSet.getObject(1, Long.class);
                    return fleetId;
                }
            }
        }
    }

    public final Fleet findById(long fleetId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fleet_id, organization_id, fleet_name, fleet_code, fleet_type,"
                + " description, manager_name, manager_email, manager_phone, is_active,"
                + " created_at, updated_at"
                + " FROM fleets"
                + " WHERE fleet_id = ?")) {

                preparedStatement.setObject(1, fleetId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Fleet fleet = mapRow(resultSet);
                    return fleet;
                }
            }
        }
    }

    public final ArrayList<Fleet> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fleet_id, organization_id, fleet_name, fleet_code, fleet_type,"
                + " description, manager_name, manager_email, manager_phone, is_active,"
                + " created_at, updated_at"
                + " FROM fleets"
                + " ORDER BY fleet_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Fleet> fleets = new ArrayList<>();
                    while (resultSet.next()) {
                        Fleet fleet = mapRow(resultSet);
                        fleets.add(fleet);
                    }
                    return fleets;
                }
            }
        }
    }

    public final boolean update(Fleet fleet) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE fleets"
                + " SET organization_id = ?,"
                + " fleet_name = ?,"
                + " fleet_code = ?,"
                + " fleet_type = ?,"
                + " description = ?,"
                + " manager_name = ?,"
                + " manager_email = ?,"
                + " manager_phone = ?,"
                + " is_active = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE fleet_id = ?")) {

                bindParameters(preparedStatement, fleet, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long fleetId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM fleets"
                + " WHERE fleet_id = ?")) {

                preparedStatement.setObject(1, fleetId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Fleet fleet, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, fleet.organizationId(), Types.BIGINT);
        preparedStatement.setObject(2, fleet.fleetName(), Types.VARCHAR);
        preparedStatement.setObject(3, fleet.fleetCode(), Types.VARCHAR);
        preparedStatement.setObject(4, fleet.fleetType(), Types.VARCHAR);
        preparedStatement.setObject(5, fleet.description(), Types.VARCHAR);
        preparedStatement.setObject(6, fleet.managerName(), Types.VARCHAR);
        preparedStatement.setObject(7, fleet.managerEmail(), Types.VARCHAR);
        preparedStatement.setObject(8, fleet.managerPhone(), Types.VARCHAR);
        preparedStatement.setObject(9, fleet.isActive(), Types.BOOLEAN);
        if (includeId) {
            preparedStatement.setObject(10, fleet.fleetId(), Types.BIGINT);
        }
    }

    private static final Fleet mapRow(ResultSet resultSet) throws SQLException {
        Fleet fleet = new Fleet(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, Boolean.class),
            resultSet.getObject(11, LocalDateTime.class),
            resultSet.getObject(12, LocalDateTime.class)
        );
        return fleet;
    }
}
