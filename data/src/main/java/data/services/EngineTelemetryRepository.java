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
import data.models.EngineTelemetry;

public final class EngineTelemetryRepository {
    private final DataSource dataSource;

    public EngineTelemetryRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(EngineTelemetry engineTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO engine_telemetry"
                + " (vehicle_id, telemetry_timestamp, engine_rpm, engine_load_percent,"
                + " coolant_temperature_celsius, oil_pressure_kpa, oil_temperature_celsius,"
                + " intake_air_temperature_celsius, throttle_position_percent,"
                + " fuel_pressure_kpa, engine_runtime_hours)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?,"
                + " ?, ?)"
                + " RETURNING engine_telemetry_id")) {

                bindParameters(preparedStatement, engineTelemetry, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long engineTelemetryId = resultSet.getObject(1, Long.class);
                    return engineTelemetryId;
                }
            }
        }
    }

    public final EngineTelemetry findById(long engineTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT engine_telemetry_id, vehicle_id, telemetry_timestamp, engine_rpm,"
                + " engine_load_percent, coolant_temperature_celsius, oil_pressure_kpa,"
                + " oil_temperature_celsius, intake_air_temperature_celsius,"
                + " throttle_position_percent, fuel_pressure_kpa, engine_runtime_hours, created_at"
                + " FROM engine_telemetry"
                + " WHERE engine_telemetry_id = ?")) {

                preparedStatement.setObject(1, engineTelemetryId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    EngineTelemetry engineTelemetry = mapRow(resultSet);
                    return engineTelemetry;
                }
            }
        }
    }

    public final ArrayList<EngineTelemetry> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT engine_telemetry_id, vehicle_id, telemetry_timestamp, engine_rpm,"
                + " engine_load_percent, coolant_temperature_celsius, oil_pressure_kpa,"
                + " oil_temperature_celsius, intake_air_temperature_celsius,"
                + " throttle_position_percent, fuel_pressure_kpa, engine_runtime_hours, created_at"
                + " FROM engine_telemetry"
                + " ORDER BY engine_telemetry_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<EngineTelemetry> engineTelemetries = new ArrayList<>();
                    while (resultSet.next()) {
                        EngineTelemetry engineTelemetry = mapRow(resultSet);
                        engineTelemetries.add(engineTelemetry);
                    }
                    return engineTelemetries;
                }
            }
        }
    }

    public final boolean update(EngineTelemetry engineTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE engine_telemetry"
                + " SET vehicle_id = ?,"
                + " telemetry_timestamp = ?,"
                + " engine_rpm = ?,"
                + " engine_load_percent = ?,"
                + " coolant_temperature_celsius = ?,"
                + " oil_pressure_kpa = ?,"
                + " oil_temperature_celsius = ?,"
                + " intake_air_temperature_celsius = ?,"
                + " throttle_position_percent = ?,"
                + " fuel_pressure_kpa = ?,"
                + " engine_runtime_hours = ?"
                + " WHERE engine_telemetry_id = ?")) {

                bindParameters(preparedStatement, engineTelemetry, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long engineTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM engine_telemetry"
                + " WHERE engine_telemetry_id = ?")) {

                preparedStatement.setObject(1, engineTelemetryId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, EngineTelemetry engineTelemetry, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, engineTelemetry.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, engineTelemetry.telemetryTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, engineTelemetry.engineRpm(), Types.INTEGER);
        preparedStatement.setObject(4, engineTelemetry.engineLoadPercent(), Types.NUMERIC);
        preparedStatement.setObject(5, engineTelemetry.coolantTemperatureCelsius(), Types.NUMERIC);
        preparedStatement.setObject(6, engineTelemetry.oilPressureKpa(), Types.NUMERIC);
        preparedStatement.setObject(7, engineTelemetry.oilTemperatureCelsius(), Types.NUMERIC);
        preparedStatement.setObject(8, engineTelemetry.intakeAirTemperatureCelsius(), Types.NUMERIC);
        preparedStatement.setObject(9, engineTelemetry.throttlePositionPercent(), Types.NUMERIC);
        preparedStatement.setObject(10, engineTelemetry.fuelPressureKpa(), Types.NUMERIC);
        preparedStatement.setObject(11, engineTelemetry.engineRuntimeHours(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(12, engineTelemetry.engineTelemetryId(), Types.BIGINT);
        }
    }

    private static final EngineTelemetry mapRow(ResultSet resultSet) throws SQLException {
        EngineTelemetry engineTelemetry = new EngineTelemetry(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, LocalDateTime.class)
        );
        return engineTelemetry;
    }
}
