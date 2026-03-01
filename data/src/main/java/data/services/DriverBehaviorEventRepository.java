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
import data.models.DriverBehaviorEvent;

public final class DriverBehaviorEventRepository {
    private final DataSource dataSource;

    public DriverBehaviorEventRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(DriverBehaviorEvent driverBehaviorEvent) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO driver_behavior_events"
                + " (trip_id, driver_id, event_timestamp, event_type,"
                + " severity_level, latitude, longitude, speed_kmh,"
                + " acceleration_g, event_duration_seconds, event_details)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING behavior_event_id")) {

                bindParameters(preparedStatement, driverBehaviorEvent, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long behaviorEventId = resultSet.getObject(1, Long.class);
                    return behaviorEventId;
                }
            }
        }
    }

    public final DriverBehaviorEvent findById(long behaviorEventId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT behavior_event_id, trip_id, driver_id, event_timestamp,"
                + " event_type, severity_level, latitude, longitude,"
                + " speed_kmh, acceleration_g, event_duration_seconds, event_details, created_at"
                + " FROM driver_behavior_events"
                + " WHERE behavior_event_id = ?")) {

                preparedStatement.setObject(1, behaviorEventId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    DriverBehaviorEvent driverBehaviorEvent = mapRow(resultSet);
                    return driverBehaviorEvent;
                }
            }
        }
    }

    public final ArrayList<DriverBehaviorEvent> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT behavior_event_id, trip_id, driver_id, event_timestamp,"
                + " event_type, severity_level, latitude, longitude,"
                + " speed_kmh, acceleration_g, event_duration_seconds, event_details, created_at"
                + " FROM driver_behavior_events"
                + " ORDER BY behavior_event_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<DriverBehaviorEvent> driverBehaviorEvents = new ArrayList<>();
                    while (resultSet.next()) {
                        DriverBehaviorEvent driverBehaviorEvent = mapRow(resultSet);
                        driverBehaviorEvents.add(driverBehaviorEvent);
                    }
                    return driverBehaviorEvents;
                }
            }
        }
    }

    public final boolean update(DriverBehaviorEvent driverBehaviorEvent) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE driver_behavior_events"
                + " SET trip_id = ?,"
                + " driver_id = ?,"
                + " event_timestamp = ?,"
                + " event_type = ?,"
                + " severity_level = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " speed_kmh = ?,"
                + " acceleration_g = ?,"
                + " event_duration_seconds = ?,"
                + " event_details = ?"
                + " WHERE behavior_event_id = ?")) {

                bindParameters(preparedStatement, driverBehaviorEvent, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long behaviorEventId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM driver_behavior_events"
                + " WHERE behavior_event_id = ?")) {

                preparedStatement.setObject(1, behaviorEventId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, DriverBehaviorEvent driverBehaviorEvent, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, driverBehaviorEvent.tripId(), Types.BIGINT);
        preparedStatement.setObject(2, driverBehaviorEvent.driverId(), Types.BIGINT);
        preparedStatement.setObject(3, driverBehaviorEvent.eventTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, driverBehaviorEvent.eventType(), Types.VARCHAR);
        preparedStatement.setObject(5, driverBehaviorEvent.severityLevel(), Types.VARCHAR);
        preparedStatement.setObject(6, driverBehaviorEvent.latitude(), Types.NUMERIC);
        preparedStatement.setObject(7, driverBehaviorEvent.longitude(), Types.NUMERIC);
        preparedStatement.setObject(8, driverBehaviorEvent.speedKmh(), Types.NUMERIC);
        preparedStatement.setObject(9, driverBehaviorEvent.accelerationG(), Types.NUMERIC);
        preparedStatement.setObject(10, driverBehaviorEvent.eventDurationSeconds(), Types.INTEGER);
        preparedStatement.setObject(11, driverBehaviorEvent.eventDetails(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(12, driverBehaviorEvent.behaviorEventId(), Types.BIGINT);
        }
    }

    private static final DriverBehaviorEvent mapRow(ResultSet resultSet) throws SQLException {
        DriverBehaviorEvent driverBehaviorEvent = new DriverBehaviorEvent(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, Integer.class),
            resultSet.getObject(12, String.class),
            resultSet.getObject(13, LocalDateTime.class)
        );
        return driverBehaviorEvent;
    }
}
