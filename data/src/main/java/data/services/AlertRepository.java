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
import data.models.Alert;

public final class AlertRepository {
    private final DataSource dataSource;

    public AlertRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Alert alert) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO alerts"
                + " (alert_rule_id, vehicle_id, driver_id, alert_timestamp,"
                + " severity_level, alert_message, alert_details,"
                + " latitude, longitude, odometer_km,"
                + " is_acknowledged, acknowledged_by, acknowledged_at, resolution_notes)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING alert_id")) {

                bindParameters(preparedStatement, alert, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long alertId = resultSet.getObject(1, Long.class);
                    return alertId;
                }
            }
        }
    }

    public final Alert findById(long alertId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT alert_id, alert_rule_id, vehicle_id, driver_id, alert_timestamp,"
                + " severity_level, alert_message, alert_details,"
                + " latitude, longitude, odometer_km,"
                + " is_acknowledged, acknowledged_by, acknowledged_at, resolution_notes, created_at"
                + " FROM alerts"
                + " WHERE alert_id = ?")) {

                preparedStatement.setObject(1, alertId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Alert alert = mapRow(resultSet);
                    return alert;
                }
            }
        }
    }

    public final ArrayList<Alert> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT alert_id, alert_rule_id, vehicle_id, driver_id, alert_timestamp,"
                + " severity_level, alert_message, alert_details,"
                + " latitude, longitude, odometer_km,"
                + " is_acknowledged, acknowledged_by, acknowledged_at, resolution_notes, created_at"
                + " FROM alerts"
                + " ORDER BY alert_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Alert> alerts = new ArrayList<>();
                    while (resultSet.next()) {
                        Alert alert = mapRow(resultSet);
                        alerts.add(alert);
                    }
                    return alerts;
                }
            }
        }
    }

    public final boolean update(Alert alert) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE alerts"
                + " SET alert_rule_id = ?,"
                + " vehicle_id = ?,"
                + " driver_id = ?,"
                + " alert_timestamp = ?,"
                + " severity_level = ?,"
                + " alert_message = ?,"
                + " alert_details = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " odometer_km = ?,"
                + " is_acknowledged = ?,"
                + " acknowledged_by = ?,"
                + " acknowledged_at = ?,"
                + " resolution_notes = ?"
                + " WHERE alert_id = ?")) {

                bindParameters(preparedStatement, alert, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long alertId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM alerts"
                + " WHERE alert_id = ?")) {

                preparedStatement.setObject(1, alertId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Alert alert, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, alert.alertRuleId(), Types.BIGINT);
        preparedStatement.setObject(2, alert.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(3, alert.driverId(), Types.BIGINT);
        preparedStatement.setObject(4, alert.alertTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, alert.severityLevel(), Types.VARCHAR);
        preparedStatement.setObject(6, alert.alertMessage(), Types.VARCHAR);
        preparedStatement.setObject(7, alert.alertDetails(), Types.VARCHAR);
        preparedStatement.setObject(8, alert.latitude(), Types.NUMERIC);
        preparedStatement.setObject(9, alert.longitude(), Types.NUMERIC);
        preparedStatement.setObject(10, alert.odometerKm(), Types.NUMERIC);
        preparedStatement.setObject(11, alert.isAcknowledged(), Types.BOOLEAN);
        preparedStatement.setObject(12, alert.acknowledgedBy(), Types.VARCHAR);
        preparedStatement.setObject(13, alert.acknowledgedAt(), Types.TIMESTAMP);
        preparedStatement.setObject(14, alert.resolutionNotes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(15, alert.alertId(), Types.BIGINT);
        }
    }

    private static final Alert mapRow(ResultSet resultSet) throws SQLException {
        Alert alert = new Alert(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, Long.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, Boolean.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, LocalDateTime.class),
            resultSet.getObject(15, String.class),
            resultSet.getObject(16, LocalDateTime.class)
        );
        return alert;
    }
}
