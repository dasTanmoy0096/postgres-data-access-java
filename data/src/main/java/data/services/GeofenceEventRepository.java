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
import data.models.GeofenceEvent;

public final class GeofenceEventRepository {
    private final DataSource dataSource;

    public GeofenceEventRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(GeofenceEvent geofenceEvent) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO geofence_events"
                + " (vehicle_id, geofence_id, event_type, event_timestamp,"
                + " latitude, longitude, speed_kmh)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING geofence_event_id")) {

                bindParameters(preparedStatement, geofenceEvent, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long geofenceEventId = resultSet.getObject(1, Long.class);
                    return geofenceEventId;
                }
            }
        }
    }

    public final GeofenceEvent findById(long geofenceEventId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT geofence_event_id, vehicle_id, geofence_id, event_type,"
                + " event_timestamp, latitude, longitude, speed_kmh, created_at"
                + " FROM geofence_events"
                + " WHERE geofence_event_id = ?")) {

                preparedStatement.setObject(1, geofenceEventId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    GeofenceEvent geofenceEvent = mapRow(resultSet);
                    return geofenceEvent;
                }
            }
        }
    }

    public final ArrayList<GeofenceEvent> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT geofence_event_id, vehicle_id, geofence_id, event_type,"
                + " event_timestamp, latitude, longitude, speed_kmh, created_at"
                + " FROM geofence_events"
                + " ORDER BY geofence_event_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<GeofenceEvent> geofenceEvents = new ArrayList<>();
                    while (resultSet.next()) {
                        GeofenceEvent geofenceEvent = mapRow(resultSet);
                        geofenceEvents.add(geofenceEvent);
                    }
                    return geofenceEvents;
                }
            }
        }
    }

    public final boolean update(GeofenceEvent geofenceEvent) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE geofence_events"
                + " SET vehicle_id = ?,"
                + " geofence_id = ?,"
                + " event_type = ?,"
                + " event_timestamp = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " speed_kmh = ?"
                + " WHERE geofence_event_id = ?")) {

                bindParameters(preparedStatement, geofenceEvent, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long geofenceEventId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM geofence_events"
                + " WHERE geofence_event_id = ?")) {

                preparedStatement.setObject(1, geofenceEventId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, GeofenceEvent geofenceEvent, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, geofenceEvent.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, geofenceEvent.geofenceId(), Types.BIGINT);
        preparedStatement.setObject(3, geofenceEvent.eventType(), Types.VARCHAR);
        preparedStatement.setObject(4, geofenceEvent.eventTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, geofenceEvent.latitude(), Types.NUMERIC);
        preparedStatement.setObject(6, geofenceEvent.longitude(), Types.NUMERIC);
        preparedStatement.setObject(7, geofenceEvent.speedKmh(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(8, geofenceEvent.geofenceEventId(), Types.BIGINT);
        }
    }

    private static final GeofenceEvent mapRow(ResultSet resultSet) throws SQLException {
        GeofenceEvent geofenceEvent = new GeofenceEvent(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, LocalDateTime.class)
        );
        return geofenceEvent;
    }
}
