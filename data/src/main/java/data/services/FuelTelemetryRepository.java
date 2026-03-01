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
import data.models.FuelTelemetry;

public final class FuelTelemetryRepository {
    private final DataSource dataSource;

    public FuelTelemetryRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(FuelTelemetry fuelTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO fuel_telemetry"
                + " (vehicle_id, telemetry_timestamp, fuel_level_liters, fuel_level_percent,"
                + " fuel_rate_liters_per_hour, instantaneous_fuel_economy_kmpl,"
                + " average_fuel_economy_kmpl, distance_to_empty_km)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?,"
                + " ?, ?)"
                + " RETURNING fuel_telemetry_id")) {

                bindParameters(preparedStatement, fuelTelemetry, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long fuelTelemetryId = resultSet.getObject(1, Long.class);
                    return fuelTelemetryId;
                }
            }
        }
    }

    public final FuelTelemetry findById(long fuelTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fuel_telemetry_id, vehicle_id, telemetry_timestamp,"
                + " fuel_level_liters, fuel_level_percent, fuel_rate_liters_per_hour,"
                + " instantaneous_fuel_economy_kmpl, average_fuel_economy_kmpl,"
                + " distance_to_empty_km, created_at"
                + " FROM fuel_telemetry"
                + " WHERE fuel_telemetry_id = ?")) {

                preparedStatement.setObject(1, fuelTelemetryId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    FuelTelemetry fuelTelemetry = mapRow(resultSet);
                    return fuelTelemetry;
                }
            }
        }
    }

    public final ArrayList<FuelTelemetry> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fuel_telemetry_id, vehicle_id, telemetry_timestamp,"
                + " fuel_level_liters, fuel_level_percent, fuel_rate_liters_per_hour,"
                + " instantaneous_fuel_economy_kmpl, average_fuel_economy_kmpl,"
                + " distance_to_empty_km, created_at"
                + " FROM fuel_telemetry"
                + " ORDER BY fuel_telemetry_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<FuelTelemetry> fuelTelemetries = new ArrayList<>();
                    while (resultSet.next()) {
                        FuelTelemetry fuelTelemetry = mapRow(resultSet);
                        fuelTelemetries.add(fuelTelemetry);
                    }
                    return fuelTelemetries;
                }
            }
        }
    }

    public final boolean update(FuelTelemetry fuelTelemetry) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE fuel_telemetry"
                + " SET vehicle_id = ?,"
                + " telemetry_timestamp = ?,"
                + " fuel_level_liters = ?,"
                + " fuel_level_percent = ?,"
                + " fuel_rate_liters_per_hour = ?,"
                + " instantaneous_fuel_economy_kmpl = ?,"
                + " average_fuel_economy_kmpl = ?,"
                + " distance_to_empty_km = ?"
                + " WHERE fuel_telemetry_id = ?")) {

                bindParameters(preparedStatement, fuelTelemetry, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long fuelTelemetryId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM fuel_telemetry"
                + " WHERE fuel_telemetry_id = ?")) {

                preparedStatement.setObject(1, fuelTelemetryId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, FuelTelemetry fuelTelemetry, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, fuelTelemetry.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, fuelTelemetry.telemetryTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, fuelTelemetry.fuelLevelLiters(), Types.NUMERIC);
        preparedStatement.setObject(4, fuelTelemetry.fuelLevelPercent(), Types.NUMERIC);
        preparedStatement.setObject(5, fuelTelemetry.fuelRateLitersPerHour(), Types.NUMERIC);
        preparedStatement.setObject(6, fuelTelemetry.instantaneousFuelEconomyKmpl(), Types.NUMERIC);
        preparedStatement.setObject(7, fuelTelemetry.averageFuelEconomyKmpl(), Types.NUMERIC);
        preparedStatement.setObject(8, fuelTelemetry.distanceToEmptyKm(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(9, fuelTelemetry.fuelTelemetryId(), Types.BIGINT);
        }
    }

    private static final FuelTelemetry mapRow(ResultSet resultSet) throws SQLException {
        FuelTelemetry fuelTelemetry = new FuelTelemetry(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, BigDecimal.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, LocalDateTime.class)
        );
        return fuelTelemetry;
    }
}
