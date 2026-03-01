package data.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.VehicleDailyStatistic;

public final class VehicleDailyStatisticRepository {
    private final DataSource dataSource;

    public VehicleDailyStatisticRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(VehicleDailyStatistic vehicleDailyStatistic) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO vehicle_daily_statistics"
                + " (vehicle_id, statistic_date, total_trips, total_distance_km,"
                + " total_duration_minutes, total_idle_time_minutes, total_fuel_consumed_liters,"
                + " total_energy_consumed_kwh, average_speed_kmh, max_speed_kmh,"
                + " average_fuel_economy_kmpl, engine_runtime_hours, alert_count, dtc_count)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING statistic_id")) {

                bindParameters(preparedStatement, vehicleDailyStatistic, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long statisticId = resultSet.getObject(1, Long.class);
                    return statisticId;
                }
            }
        }
    }

    public final VehicleDailyStatistic findById(long statisticId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT statistic_id, vehicle_id, statistic_date, total_trips,"
                + " total_distance_km, total_duration_minutes, total_idle_time_minutes,"
                + " total_fuel_consumed_liters, total_energy_consumed_kwh, average_speed_kmh,"
                + " max_speed_kmh, average_fuel_economy_kmpl, engine_runtime_hours,"
                + " alert_count, dtc_count, created_at"
                + " FROM vehicle_daily_statistics"
                + " WHERE statistic_id = ?")) {

                preparedStatement.setObject(1, statisticId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    VehicleDailyStatistic vehicleDailyStatistic = mapRow(resultSet);
                    return vehicleDailyStatistic;
                }
            }
        }
    }

    public final ArrayList<VehicleDailyStatistic> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT statistic_id, vehicle_id, statistic_date, total_trips,"
                + " total_distance_km, total_duration_minutes, total_idle_time_minutes,"
                + " total_fuel_consumed_liters, total_energy_consumed_kwh, average_speed_kmh,"
                + " max_speed_kmh, average_fuel_economy_kmpl, engine_runtime_hours,"
                + " alert_count, dtc_count, created_at"
                + " FROM vehicle_daily_statistics"
                + " ORDER BY statistic_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<VehicleDailyStatistic> vehicleDailyStatistics = new ArrayList<>();
                    while (resultSet.next()) {
                        VehicleDailyStatistic vehicleDailyStatistic = mapRow(resultSet);
                        vehicleDailyStatistics.add(vehicleDailyStatistic);
                    }
                    return vehicleDailyStatistics;
                }
            }
        }
    }

    public final boolean update(VehicleDailyStatistic vehicleDailyStatistic) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE vehicle_daily_statistics"
                + " SET vehicle_id = ?,"
                + " statistic_date = ?,"
                + " total_trips = ?,"
                + " total_distance_km = ?,"
                + " total_duration_minutes = ?,"
                + " total_idle_time_minutes = ?,"
                + " total_fuel_consumed_liters = ?,"
                + " total_energy_consumed_kwh = ?,"
                + " average_speed_kmh = ?,"
                + " max_speed_kmh = ?,"
                + " average_fuel_economy_kmpl = ?,"
                + " engine_runtime_hours = ?,"
                + " alert_count = ?,"
                + " dtc_count = ?"
                + " WHERE statistic_id = ?")) {

                bindParameters(preparedStatement, vehicleDailyStatistic, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long statisticId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM vehicle_daily_statistics"
                + " WHERE statistic_id = ?")) {

                preparedStatement.setObject(1, statisticId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, VehicleDailyStatistic vehicleDailyStatistic, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, vehicleDailyStatistic.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, vehicleDailyStatistic.statisticDate(), Types.DATE);
        preparedStatement.setObject(3, vehicleDailyStatistic.totalTrips(), Types.INTEGER);
        preparedStatement.setObject(4, vehicleDailyStatistic.totalDistanceKm(), Types.NUMERIC);
        preparedStatement.setObject(5, vehicleDailyStatistic.totalDurationMinutes(), Types.INTEGER);
        preparedStatement.setObject(6, vehicleDailyStatistic.totalIdleTimeMinutes(), Types.INTEGER);
        preparedStatement.setObject(7, vehicleDailyStatistic.totalFuelConsumedLiters(), Types.NUMERIC);
        preparedStatement.setObject(8, vehicleDailyStatistic.totalEnergyConsumedKwh(), Types.NUMERIC);
        preparedStatement.setObject(9, vehicleDailyStatistic.averageSpeedKmh(), Types.NUMERIC);
        preparedStatement.setObject(10, vehicleDailyStatistic.maxSpeedKmh(), Types.NUMERIC);
        preparedStatement.setObject(11, vehicleDailyStatistic.averageFuelEconomyKmpl(), Types.NUMERIC);
        preparedStatement.setObject(12, vehicleDailyStatistic.engineRuntimeHours(), Types.NUMERIC);
        preparedStatement.setObject(13, vehicleDailyStatistic.alertCount(), Types.INTEGER);
        preparedStatement.setObject(14, vehicleDailyStatistic.dtcCount(), Types.INTEGER);
        if (includeId) {
            preparedStatement.setObject(15, vehicleDailyStatistic.statisticId(), Types.BIGINT);
        }
    }

    private static final VehicleDailyStatistic mapRow(ResultSet resultSet) throws SQLException {
        VehicleDailyStatistic vehicleDailyStatistic = new VehicleDailyStatistic(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDate.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, Integer.class),
            resultSet.getObject(7, Integer.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, Integer.class),
            resultSet.getObject(15, Integer.class),
            resultSet.getObject(16, LocalDateTime.class)
        );
        return vehicleDailyStatistic;
    }
}
