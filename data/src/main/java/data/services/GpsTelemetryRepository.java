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
import data.models.GpsTelemetry;

public final class GpsTelemetryRepository {
    private final DataSource dataSource;

    public GpsTelemetryRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(GpsTelemetry gpsTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO gps_telemetry"
                + " (vehicle_id, gps_timestamp, latitude, longitude, altitude_meters,"
                + " speed_kmh, heading_degrees, gps_accuracy_meters, satellite_count,"
                + " odometer_km)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?)"
                + " RETURNING gps_telemetry_id")) {

                bindParameters(preparedStatement, gpsTelemetry, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long gpsTelemetryId = resultSet.getObject(1, Long.class);
                    return gpsTelemetryId;
                }
            }
        }
    }

    public final GpsTelemetry findById(long gpsTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT gps_telemetry_id, vehicle_id, gps_timestamp, latitude, longitude,"
                + " altitude_meters, speed_kmh, heading_degrees, gps_accuracy_meters,"
                + " satellite_count, odometer_km, created_at"
                + " FROM gps_telemetry"
                + " WHERE gps_telemetry_id = ?")) {

                preparedStatement.setObject(1, gpsTelemetryId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    GpsTelemetry gpsTelemetry = mapRow(resultSet);
                    return gpsTelemetry;
                }
            }
        }
    }

    public final ArrayList<GpsTelemetry> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT gps_telemetry_id, vehicle_id, gps_timestamp, latitude, longitude,"
                + " altitude_meters, speed_kmh, heading_degrees, gps_accuracy_meters,"
                + " satellite_count, odometer_km, created_at"
                + " FROM gps_telemetry"
                + " ORDER BY gps_telemetry_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<GpsTelemetry> gpsTelemetries = new ArrayList<>();
                    while (resultSet.next()) {
                        GpsTelemetry gpsTelemetry = mapRow(resultSet);
                        gpsTelemetries.add(gpsTelemetry);
                    }
                    return gpsTelemetries;
                }
            }
        }
    }

    public final boolean update(GpsTelemetry gpsTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE gps_telemetry"
                + " SET vehicle_id = ?,"
                + " gps_timestamp = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " altitude_meters = ?,"
                + " speed_kmh = ?,"
                + " heading_degrees = ?,"
                + " gps_accuracy_meters = ?,"
                + " satellite_count = ?,"
                + " odometer_km = ?"
                + " WHERE gps_telemetry_id = ?")) {

                bindParameters(preparedStatement, gpsTelemetry, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long gpsTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM gps_telemetry"
                + " WHERE gps_telemetry_id = ?")) {

                preparedStatement.setObject(1, gpsTelemetryId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, GpsTelemetry gpsTelemetry, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, gpsTelemetry.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, gpsTelemetry.gpsTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, gpsTelemetry.latitude(), Types.NUMERIC);
        preparedStatement.setObject(4, gpsTelemetry.longitude(), Types.NUMERIC);
        preparedStatement.setObject(5, gpsTelemetry.altitudeMeters(), Types.NUMERIC);
        preparedStatement.setObject(6, gpsTelemetry.speedKmh(), Types.NUMERIC);
        preparedStatement.setObject(7, gpsTelemetry.headingDegrees(), Types.NUMERIC);
        preparedStatement.setObject(8, gpsTelemetry.gpsAccuracyMeters(), Types.NUMERIC);
        preparedStatement.setObject(9, gpsTelemetry.satelliteCount(), Types.INTEGER);
        preparedStatement.setObject(10, gpsTelemetry.odometerKm(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(11, gpsTelemetry.gpsTelemetryId(), Types.BIGINT);
        }
    }

    private static final GpsTelemetry mapRow(ResultSet resultSet) throws SQLException {
        GpsTelemetry gpsTelemetry = new GpsTelemetry(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, BigDecimal.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, Integer.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, LocalDateTime.class)
        );
        return gpsTelemetry;
    }
}
