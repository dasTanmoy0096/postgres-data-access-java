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
import data.models.Geofence;

public final class GeofenceRepository {
    private final DataSource dataSource;

    public GeofenceRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Geofence geofence) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO geofences"
                + " (organization_id, geofence_name, geofence_type, center_latitude,"
                + " center_longitude, radius_meters, polygon_coordinates, description, is_active)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?)"
                + " RETURNING geofence_id")) {

                bindParameters(preparedStatement, geofence, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long geofenceId = resultSet.getObject(1, Long.class);
                    return geofenceId;
                }
            }
        }
    }

    public final Geofence findById(long geofenceId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT geofence_id, organization_id, geofence_name, geofence_type,"
                + " center_latitude, center_longitude, radius_meters, polygon_coordinates,"
                + " description, is_active, created_at, updated_at"
                + " FROM geofences"
                + " WHERE geofence_id = ?")) {

                preparedStatement.setObject(1, geofenceId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Geofence geofence = mapRow(resultSet);
                    return geofence;
                }
            }
        }
    }

    public final ArrayList<Geofence> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT geofence_id, organization_id, geofence_name, geofence_type,"
                + " center_latitude, center_longitude, radius_meters, polygon_coordinates,"
                + " description, is_active, created_at, updated_at"
                + " FROM geofences"
                + " ORDER BY geofence_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Geofence> geofences = new ArrayList<>();
                    while (resultSet.next()) {
                        Geofence geofence = mapRow(resultSet);
                        geofences.add(geofence);
                    }
                    return geofences;
                }
            }
        }
    }

    public final boolean update(Geofence geofence) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE geofences"
                + " SET organization_id = ?,"
                + " geofence_name = ?,"
                + " geofence_type = ?,"
                + " center_latitude = ?,"
                + " center_longitude = ?,"
                + " radius_meters = ?,"
                + " polygon_coordinates = ?,"
                + " description = ?,"
                + " is_active = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE geofence_id = ?")) {

                bindParameters(preparedStatement, geofence, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long geofenceId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM geofences"
                + " WHERE geofence_id = ?")) {

                preparedStatement.setObject(1, geofenceId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Geofence geofence, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, geofence.organizationId(), Types.BIGINT);
        preparedStatement.setObject(2, geofence.geofenceName(), Types.VARCHAR);
        preparedStatement.setObject(3, geofence.geofenceType(), Types.VARCHAR);
        preparedStatement.setObject(4, geofence.centerLatitude(), Types.NUMERIC);
        preparedStatement.setObject(5, geofence.centerLongitude(), Types.NUMERIC);
        preparedStatement.setObject(6, geofence.radiusMeters(), Types.NUMERIC);
        preparedStatement.setObject(7, geofence.polygonCoordinates(), Types.VARCHAR);
        preparedStatement.setObject(8, geofence.description(), Types.VARCHAR);
        preparedStatement.setObject(9, geofence.isActive(), Types.BOOLEAN);
        if (includeId) {
            preparedStatement.setObject(10, geofence.geofenceId(), Types.BIGINT);
        }
    }

    private static final Geofence mapRow(ResultSet resultSet) throws SQLException {
        Geofence geofence = new Geofence(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, BigDecimal.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, Boolean.class),
            resultSet.getObject(11, LocalDateTime.class),
            resultSet.getObject(12, LocalDateTime.class)
        );
        return geofence;
    }
}
