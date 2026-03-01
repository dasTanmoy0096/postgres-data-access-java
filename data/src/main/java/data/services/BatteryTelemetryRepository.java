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
import data.models.BatteryTelemetry;

public final class BatteryTelemetryRepository {
    private final DataSource dataSource;

    public BatteryTelemetryRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(BatteryTelemetry batteryTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO battery_telemetry"
                + " (vehicle_id, telemetry_timestamp, battery_charge_percent,"
                + " battery_voltage_volts, battery_current_amps, battery_temperature_celsius,"
                + " battery_health_percent, range_remaining_km, charging_status,"
                + " estimated_time_to_full_charge_minutes)"
                + " VALUES (?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?)"
                + " RETURNING battery_telemetry_id")) {

                bindParameters(preparedStatement, batteryTelemetry, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long batteryTelemetryId = resultSet.getObject(1, Long.class);
                    return batteryTelemetryId;
                }
            }
        }
    }

    public final BatteryTelemetry findById(long batteryTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT battery_telemetry_id, vehicle_id, telemetry_timestamp,"
                + " battery_charge_percent, battery_voltage_volts, battery_current_amps,"
                + " battery_temperature_celsius, battery_health_percent, range_remaining_km,"
                + " charging_status, estimated_time_to_full_charge_minutes, created_at"
                + " FROM battery_telemetry"
                + " WHERE battery_telemetry_id = ?")) {

                preparedStatement.setObject(1, batteryTelemetryId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    BatteryTelemetry batteryTelemetry = mapRow(resultSet);
                    return batteryTelemetry;
                }
            }
        }
    }

    public final ArrayList<BatteryTelemetry> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT battery_telemetry_id, vehicle_id, telemetry_timestamp,"
                + " battery_charge_percent, battery_voltage_volts, battery_current_amps,"
                + " battery_temperature_celsius, battery_health_percent, range_remaining_km,"
                + " charging_status, estimated_time_to_full_charge_minutes, created_at"
                + " FROM battery_telemetry"
                + " ORDER BY battery_telemetry_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<BatteryTelemetry> batteryTelemetries = new ArrayList<>();
                    while (resultSet.next()) {
                        BatteryTelemetry batteryTelemetry = mapRow(resultSet);
                        batteryTelemetries.add(batteryTelemetry);
                    }
                    return batteryTelemetries;
                }
            }
        }
    }

    public final boolean update(BatteryTelemetry batteryTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE battery_telemetry"
                + " SET vehicle_id = ?,"
                + " telemetry_timestamp = ?,"
                + " battery_charge_percent = ?,"
                + " battery_voltage_volts = ?,"
                + " battery_current_amps = ?,"
                + " battery_temperature_celsius = ?,"
                + " battery_health_percent = ?,"
                + " range_remaining_km = ?,"
                + " charging_status = ?,"
                + " estimated_time_to_full_charge_minutes = ?"
                + " WHERE battery_telemetry_id = ?")) {

                bindParameters(preparedStatement, batteryTelemetry, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long batteryTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM battery_telemetry"
                + " WHERE battery_telemetry_id = ?")) {

                preparedStatement.setObject(1, batteryTelemetryId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, BatteryTelemetry batteryTelemetry, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, batteryTelemetry.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, batteryTelemetry.telemetryTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, batteryTelemetry.batteryChargePercent(), Types.NUMERIC);
        preparedStatement.setObject(4, batteryTelemetry.batteryVoltageVolts(), Types.NUMERIC);
        preparedStatement.setObject(5, batteryTelemetry.batteryCurrentAmps(), Types.NUMERIC);
        preparedStatement.setObject(6, batteryTelemetry.batteryTemperatureCelsius(), Types.NUMERIC);
        preparedStatement.setObject(7, batteryTelemetry.batteryHealthPercent(), Types.NUMERIC);
        preparedStatement.setObject(8, batteryTelemetry.rangeRemainingKm(), Types.NUMERIC);
        preparedStatement.setObject(9, batteryTelemetry.chargingStatus(), Types.VARCHAR);
        preparedStatement.setObject(10, batteryTelemetry.estimatedTimeToFullChargeMinutes(), Types.INTEGER);
        if (includeId) {
            preparedStatement.setObject(11, batteryTelemetry.batteryTelemetryId(), Types.BIGINT);
        }
    }

    private static final BatteryTelemetry mapRow(ResultSet resultSet) throws SQLException {
        BatteryTelemetry batteryTelemetry = new BatteryTelemetry(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, BigDecimal.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, String.class),
            resultSet.getObject(11, Integer.class),
            resultSet.getObject(12, LocalDateTime.class)
        );
        return batteryTelemetry;
    }
}
