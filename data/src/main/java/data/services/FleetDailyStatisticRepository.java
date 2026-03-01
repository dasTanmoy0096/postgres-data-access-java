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
import data.models.FleetDailyStatistic;

public final class FleetDailyStatisticRepository {
    private final DataSource dataSource;

    public FleetDailyStatisticRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(FleetDailyStatistic fleetDailyStatistic) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO fleet_daily_statistics"
                + " (fleet_id, statistic_date, active_vehicle_count, total_trips,"
                + " total_distance_km, total_duration_hours, total_fuel_consumed_liters,"
                + " total_energy_consumed_kwh, average_fleet_utilization_percent,"
                + " average_fuel_economy_kmpl, total_maintenance_cost, total_fuel_cost,"
                + " total_alert_count)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?,"
                + " ?, ?, ?,"
                + " ?)"
                + " RETURNING statistic_id")) {

                bindParameters(preparedStatement, fleetDailyStatistic, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long statisticId = resultSet.getObject(1, Long.class);
                    return statisticId;
                }
            }
        }
    }

    public final FleetDailyStatistic findById(long statisticId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT statistic_id, fleet_id, statistic_date, active_vehicle_count,"
                + " total_trips, total_distance_km, total_duration_hours,"
                + " total_fuel_consumed_liters, total_energy_consumed_kwh,"
                + " average_fleet_utilization_percent, average_fuel_economy_kmpl,"
                + " total_maintenance_cost, total_fuel_cost, total_alert_count, created_at"
                + " FROM fleet_daily_statistics"
                + " WHERE statistic_id = ?")) {

                preparedStatement.setObject(1, statisticId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    FleetDailyStatistic fleetDailyStatistic = mapRow(resultSet);
                    return fleetDailyStatistic;
                }
            }
        }
    }

    public final ArrayList<FleetDailyStatistic> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT statistic_id, fleet_id, statistic_date, active_vehicle_count,"
                + " total_trips, total_distance_km, total_duration_hours,"
                + " total_fuel_consumed_liters, total_energy_consumed_kwh,"
                + " average_fleet_utilization_percent, average_fuel_economy_kmpl,"
                + " total_maintenance_cost, total_fuel_cost, total_alert_count, created_at"
                + " FROM fleet_daily_statistics"
                + " ORDER BY statistic_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<FleetDailyStatistic> fleetDailyStatistics = new ArrayList<>();
                    while (resultSet.next()) {
                        FleetDailyStatistic fleetDailyStatistic = mapRow(resultSet);
                        fleetDailyStatistics.add(fleetDailyStatistic);
                    }
                    return fleetDailyStatistics;
                }
            }
        }
    }

    public final boolean update(FleetDailyStatistic fleetDailyStatistic) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE fleet_daily_statistics"
                + " SET fleet_id = ?,"
                + " statistic_date = ?,"
                + " active_vehicle_count = ?,"
                + " total_trips = ?,"
                + " total_distance_km = ?,"
                + " total_duration_hours = ?,"
                + " total_fuel_consumed_liters = ?,"
                + " total_energy_consumed_kwh = ?,"
                + " average_fleet_utilization_percent = ?,"
                + " average_fuel_economy_kmpl = ?,"
                + " total_maintenance_cost = ?,"
                + " total_fuel_cost = ?,"
                + " total_alert_count = ?"
                + " WHERE statistic_id = ?")) {

                bindParameters(preparedStatement, fleetDailyStatistic, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long statisticId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM fleet_daily_statistics"
                + " WHERE statistic_id = ?")) {

                preparedStatement.setObject(1, statisticId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, FleetDailyStatistic fleetDailyStatistic, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, fleetDailyStatistic.fleetId(), Types.BIGINT);
        preparedStatement.setObject(2, fleetDailyStatistic.statisticDate(), Types.DATE);
        preparedStatement.setObject(3, fleetDailyStatistic.activeVehicleCount(), Types.INTEGER);
        preparedStatement.setObject(4, fleetDailyStatistic.totalTrips(), Types.INTEGER);
        preparedStatement.setObject(5, fleetDailyStatistic.totalDistanceKm(), Types.NUMERIC);
        preparedStatement.setObject(6, fleetDailyStatistic.totalDurationHours(), Types.NUMERIC);
        preparedStatement.setObject(7, fleetDailyStatistic.totalFuelConsumedLiters(), Types.NUMERIC);
        preparedStatement.setObject(8, fleetDailyStatistic.totalEnergyConsumedKwh(), Types.NUMERIC);
        preparedStatement.setObject(9, fleetDailyStatistic.averageFleetUtilizationPercent(), Types.NUMERIC);
        preparedStatement.setObject(10, fleetDailyStatistic.averageFuelEconomyKmpl(), Types.NUMERIC);
        preparedStatement.setObject(11, fleetDailyStatistic.totalMaintenanceCost(), Types.NUMERIC);
        preparedStatement.setObject(12, fleetDailyStatistic.totalFuelCost(), Types.NUMERIC);
        preparedStatement.setObject(13, fleetDailyStatistic.totalAlertCount(), Types.INTEGER);
        if (includeId) {
            preparedStatement.setObject(14, fleetDailyStatistic.statisticId(), Types.BIGINT);
        }
    }

    private static final FleetDailyStatistic mapRow(ResultSet resultSet) throws SQLException {
        FleetDailyStatistic fleetDailyStatistic = new FleetDailyStatistic(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDate.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, Integer.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, Integer.class),
            resultSet.getObject(15, LocalDateTime.class)
        );
        return fleetDailyStatistic;
    }
}
