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
import data.models.Trip;

public final class TripRepository {
    private final DataSource dataSource;

    public TripRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Trip trip) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO trips"
                + " (vehicle_id, driver_id, trip_start_timestamp, trip_end_timestamp,"
                + " start_latitude, start_longitude, end_latitude, end_longitude,"
                + " start_odometer_km, end_odometer_km, total_distance_km,"
                + " total_duration_minutes, average_speed_kmh, max_speed_kmh,"
                + " idle_time_minutes, fuel_consumed_liters, energy_consumed_kwh,"
                + " trip_purpose, trip_status)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?)"
                + " RETURNING trip_id")) {

                bindParameters(preparedStatement, trip, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long tripId = resultSet.getObject(1, Long.class);
                    return tripId;
                }
            }
        }
    }

    public final Trip findById(long tripId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT trip_id, vehicle_id, driver_id, trip_start_timestamp,"
                + " trip_end_timestamp, start_latitude, start_longitude, end_latitude,"
                + " end_longitude, start_odometer_km, end_odometer_km, total_distance_km,"
                + " total_duration_minutes, average_speed_kmh, max_speed_kmh,"
                + " idle_time_minutes, fuel_consumed_liters, energy_consumed_kwh,"
                + " trip_purpose, trip_status, created_at, updated_at"
                + " FROM trips"
                + " WHERE trip_id = ?")) {

                preparedStatement.setObject(1, tripId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Trip trip = mapRow(resultSet);
                    return trip;
                }
            }
        }
    }

    public final ArrayList<Trip> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT trip_id, vehicle_id, driver_id, trip_start_timestamp,"
                + " trip_end_timestamp, start_latitude, start_longitude, end_latitude,"
                + " end_longitude, start_odometer_km, end_odometer_km, total_distance_km,"
                + " total_duration_minutes, average_speed_kmh, max_speed_kmh,"
                + " idle_time_minutes, fuel_consumed_liters, energy_consumed_kwh,"
                + " trip_purpose, trip_status, created_at, updated_at"
                + " FROM trips"
                + " ORDER BY trip_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Trip> trips = new ArrayList<>();
                    while (resultSet.next()) {
                        Trip trip = mapRow(resultSet);
                        trips.add(trip);
                    }
                    return trips;
                }
            }
        }
    }

    public final boolean update(Trip trip) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE trips"
                + " SET vehicle_id = ?,"
                + " driver_id = ?,"
                + " trip_start_timestamp = ?,"
                + " trip_end_timestamp = ?,"
                + " start_latitude = ?,"
                + " start_longitude = ?,"
                + " end_latitude = ?,"
                + " end_longitude = ?,"
                + " start_odometer_km = ?,"
                + " end_odometer_km = ?,"
                + " total_distance_km = ?,"
                + " total_duration_minutes = ?,"
                + " average_speed_kmh = ?,"
                + " max_speed_kmh = ?,"
                + " idle_time_minutes = ?,"
                + " fuel_consumed_liters = ?,"
                + " energy_consumed_kwh = ?,"
                + " trip_purpose = ?,"
                + " trip_status = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE trip_id = ?")) {

                bindParameters(preparedStatement, trip, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long tripId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM trips"
                + " WHERE trip_id = ?")) {

                preparedStatement.setObject(1, tripId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Trip trip, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, trip.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, trip.driverId(), Types.BIGINT);
        preparedStatement.setObject(3, trip.tripStartTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, trip.tripEndTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, trip.startLatitude(), Types.NUMERIC);
        preparedStatement.setObject(6, trip.startLongitude(), Types.NUMERIC);
        preparedStatement.setObject(7, trip.endLatitude(), Types.NUMERIC);
        preparedStatement.setObject(8, trip.endLongitude(), Types.NUMERIC);
        preparedStatement.setObject(9, trip.startOdometerKm(), Types.NUMERIC);
        preparedStatement.setObject(10, trip.endOdometerKm(), Types.NUMERIC);
        preparedStatement.setObject(11, trip.totalDistanceKm(), Types.NUMERIC);
        preparedStatement.setObject(12, trip.totalDurationMinutes(), Types.INTEGER);
        preparedStatement.setObject(13, trip.averageSpeedKmh(), Types.NUMERIC);
        preparedStatement.setObject(14, trip.maxSpeedKmh(), Types.NUMERIC);
        preparedStatement.setObject(15, trip.idleTimeMinutes(), Types.INTEGER);
        preparedStatement.setObject(16, trip.fuelConsumedLiters(), Types.NUMERIC);
        preparedStatement.setObject(17, trip.energyConsumedKwh(), Types.NUMERIC);
        preparedStatement.setObject(18, trip.tripPurpose(), Types.VARCHAR);
        preparedStatement.setObject(19, trip.tripStatus(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(20, trip.tripId(), Types.BIGINT);
        }
    }

    private static final Trip mapRow(ResultSet resultSet) throws SQLException {
        Trip trip = new Trip(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, Integer.class),
            resultSet.getObject(14, BigDecimal.class),
            resultSet.getObject(15, BigDecimal.class),
            resultSet.getObject(16, Integer.class),
            resultSet.getObject(17, BigDecimal.class),
            resultSet.getObject(18, BigDecimal.class),
            resultSet.getObject(19, String.class),
            resultSet.getObject(20, String.class),
            resultSet.getObject(21, LocalDateTime.class),
            resultSet.getObject(22, LocalDateTime.class)
        );
        return trip;
    }
}
