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
import data.models.TelemetryReading;

public final class TelemetryReadingRepository {
    private final DataSource dataSource;

    public TelemetryReadingRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(TelemetryReading telemetryReading) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO telemetry_readings"
                + " (vehicle_sensor_id, reading_timestamp, reading_value,"
                + " reading_quality_score, is_anomaly, anomaly_reason)"
                + " VALUES (?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING telemetry_reading_id")) {

                bindParameters(preparedStatement, telemetryReading, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long telemetryReadingId = resultSet.getObject(1, Long.class);
                    return telemetryReadingId;
                }
            }
        }
    }

    public final TelemetryReading findById(long telemetryReadingId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT telemetry_reading_id, vehicle_sensor_id, reading_timestamp,"
                + " reading_value, reading_quality_score, is_anomaly, anomaly_reason, created_at"
                + " FROM telemetry_readings"
                + " WHERE telemetry_reading_id = ?")) {

                preparedStatement.setObject(1, telemetryReadingId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    TelemetryReading telemetryReading = mapRow(resultSet);
                    return telemetryReading;
                }
            }
        }
    }

    public final ArrayList<TelemetryReading> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT telemetry_reading_id, vehicle_sensor_id, reading_timestamp,"
                + " reading_value, reading_quality_score, is_anomaly, anomaly_reason, created_at"
                + " FROM telemetry_readings"
                + " ORDER BY telemetry_reading_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<TelemetryReading> telemetryReadings = new ArrayList<>();
                    while (resultSet.next()) {
                        TelemetryReading telemetryReading = mapRow(resultSet);
                        telemetryReadings.add(telemetryReading);
                    }
                    return telemetryReadings;
                }
            }
        }
    }

    public final boolean update(TelemetryReading telemetryReading) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE telemetry_readings"
                + " SET vehicle_sensor_id = ?,"
                + " reading_timestamp = ?,"
                + " reading_value = ?,"
                + " reading_quality_score = ?,"
                + " is_anomaly = ?,"
                + " anomaly_reason = ?"
                + " WHERE telemetry_reading_id = ?")) {

                bindParameters(preparedStatement, telemetryReading, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long telemetryReadingId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM telemetry_readings"
                + " WHERE telemetry_reading_id = ?")) {

                preparedStatement.setObject(1, telemetryReadingId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, TelemetryReading telemetryReading, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, telemetryReading.vehicleSensorId(), Types.BIGINT);
        preparedStatement.setObject(2, telemetryReading.readingTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, telemetryReading.readingValue(), Types.NUMERIC);
        preparedStatement.setObject(4, telemetryReading.readingQualityScore(), Types.NUMERIC);
        preparedStatement.setObject(5, telemetryReading.isAnomaly(), Types.BOOLEAN);
        preparedStatement.setObject(6, telemetryReading.anomalyReason(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(7, telemetryReading.telemetryReadingId(), Types.BIGINT);
        }
    }

    private static final TelemetryReading mapRow(ResultSet resultSet) throws SQLException {
        TelemetryReading telemetryReading = new TelemetryReading(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, BigDecimal.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, Boolean.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, LocalDateTime.class)
        );
        return telemetryReading;
    }
}
