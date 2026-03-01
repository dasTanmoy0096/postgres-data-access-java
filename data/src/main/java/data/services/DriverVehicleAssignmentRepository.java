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
import data.models.DriverVehicleAssignment;

public final class DriverVehicleAssignmentRepository {
    private final DataSource dataSource;

    public DriverVehicleAssignmentRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(DriverVehicleAssignment driverVehicleAssignment) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO driver_vehicle_assignments"
                + " (driver_id, vehicle_id, assignment_start_timestamp,"
                + " assignment_end_timestamp, is_primary_driver, notes)"
                + " VALUES (?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING assignment_id")) {

                bindParameters(preparedStatement, driverVehicleAssignment, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long assignmentId = resultSet.getObject(1, Long.class);
                    return assignmentId;
                }
            }
        }
    }

    public final DriverVehicleAssignment findById(long assignmentId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT assignment_id, driver_id, vehicle_id, assignment_start_timestamp,"
                + " assignment_end_timestamp, is_primary_driver, notes, created_at"
                + " FROM driver_vehicle_assignments"
                + " WHERE assignment_id = ?")) {

                preparedStatement.setObject(1, assignmentId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    DriverVehicleAssignment driverVehicleAssignment = mapRow(resultSet);
                    return driverVehicleAssignment;
                }
            }
        }
    }

    public final ArrayList<DriverVehicleAssignment> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT assignment_id, driver_id, vehicle_id, assignment_start_timestamp,"
                + " assignment_end_timestamp, is_primary_driver, notes, created_at"
                + " FROM driver_vehicle_assignments"
                + " ORDER BY assignment_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<DriverVehicleAssignment> driverVehicleAssignments = new ArrayList<>();
                    while (resultSet.next()) {
                        DriverVehicleAssignment driverVehicleAssignment = mapRow(resultSet);
                        driverVehicleAssignments.add(driverVehicleAssignment);
                    }
                    return driverVehicleAssignments;
                }
            }
        }
    }

    public final boolean update(DriverVehicleAssignment driverVehicleAssignment) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE driver_vehicle_assignments"
                + " SET driver_id = ?,"
                + " vehicle_id = ?,"
                + " assignment_start_timestamp = ?,"
                + " assignment_end_timestamp = ?,"
                + " is_primary_driver = ?,"
                + " notes = ?"
                + " WHERE assignment_id = ?")) {

                bindParameters(preparedStatement, driverVehicleAssignment, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long assignmentId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM driver_vehicle_assignments"
                + " WHERE assignment_id = ?")) {

                preparedStatement.setObject(1, assignmentId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, DriverVehicleAssignment driverVehicleAssignment, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, driverVehicleAssignment.driverId(), Types.BIGINT);
        preparedStatement.setObject(2, driverVehicleAssignment.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(3, driverVehicleAssignment.assignmentStartTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, driverVehicleAssignment.assignmentEndTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, driverVehicleAssignment.isPrimaryDriver(), Types.BOOLEAN);
        preparedStatement.setObject(6, driverVehicleAssignment.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(7, driverVehicleAssignment.assignmentId(), Types.BIGINT);
        }
    }

    private static final DriverVehicleAssignment mapRow(ResultSet resultSet) throws SQLException {
        DriverVehicleAssignment driverVehicleAssignment = new DriverVehicleAssignment(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, Boolean.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, LocalDateTime.class)
        );
        return driverVehicleAssignment;
    }
}
