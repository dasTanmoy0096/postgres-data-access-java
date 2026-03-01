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
import data.models.TripWaypoint;

public final class TripWaypointRepository {
    private final DataSource dataSource;

    public TripWaypointRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(TripWaypoint tripWaypoint) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO trip_waypoints"
                + " (trip_id, waypoint_timestamp, waypoint_sequence,"
                + " latitude, longitude, speed_kmh, heading_degrees, odometer_km)"
                + " VALUES (?, ?, ?,"
                + " ?, ?, ?, ?, ?)"
                + " RETURNING waypoint_id")) {

                bindParameters(preparedStatement, tripWaypoint, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long waypointId = resultSet.getObject(1, Long.class);
                    return waypointId;
                }
            }
        }
    }

    public final TripWaypoint findById(long waypointId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT waypoint_id, trip_id, waypoint_timestamp, waypoint_sequence,"
                + " latitude, longitude, speed_kmh, heading_degrees, odometer_km, created_at"
                + " FROM trip_waypoints"
                + " WHERE waypoint_id = ?")) {

                preparedStatement.setObject(1, waypointId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    TripWaypoint tripWaypoint = mapRow(resultSet);
                    return tripWaypoint;
                }
            }
        }
    }

    public final ArrayList<TripWaypoint> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT waypoint_id, trip_id, waypoint_timestamp, waypoint_sequence,"
                + " latitude, longitude, speed_kmh, heading_degrees, odometer_km, created_at"
                + " FROM trip_waypoints"
                + " ORDER BY waypoint_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<TripWaypoint> tripWaypoints = new ArrayList<>();
                    while (resultSet.next()) {
                        TripWaypoint tripWaypoint = mapRow(resultSet);
                        tripWaypoints.add(tripWaypoint);
                    }
                    return tripWaypoints;
                }
            }
        }
    }

    public final boolean update(TripWaypoint tripWaypoint) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE trip_waypoints"
                + " SET trip_id = ?,"
                + " waypoint_timestamp = ?,"
                + " waypoint_sequence = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " speed_kmh = ?,"
                + " heading_degrees = ?,"
                + " odometer_km = ?"
                + " WHERE waypoint_id = ?")) {

                bindParameters(preparedStatement, tripWaypoint, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long waypointId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM trip_waypoints"
                + " WHERE waypoint_id = ?")) {

                preparedStatement.setObject(1, waypointId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, TripWaypoint tripWaypoint, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, tripWaypoint.tripId(), Types.BIGINT);
        preparedStatement.setObject(2, tripWaypoint.waypointTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(3, tripWaypoint.waypointSequence(), Types.INTEGER);
        preparedStatement.setObject(4, tripWaypoint.latitude(), Types.NUMERIC);
        preparedStatement.setObject(5, tripWaypoint.longitude(), Types.NUMERIC);
        preparedStatement.setObject(6, tripWaypoint.speedKmh(), Types.NUMERIC);
        preparedStatement.setObject(7, tripWaypoint.headingDegrees(), Types.NUMERIC);
        preparedStatement.setObject(8, tripWaypoint.odometerKm(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(9, tripWaypoint.waypointId(), Types.BIGINT);
        }
    }

    private static final TripWaypoint mapRow(ResultSet resultSet) throws SQLException {
        TripWaypoint tripWaypoint = new TripWaypoint(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDateTime.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, LocalDateTime.class)
        );
        return tripWaypoint;
    }
}
