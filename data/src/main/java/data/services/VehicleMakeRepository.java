package data.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.VehicleMake;

public final class VehicleMakeRepository {
    private final DataSource dataSource;

    public VehicleMakeRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(VehicleMake vehicleMake) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO vehicle_makes"
                + " (make_name, country_of_origin)"
                + " VALUES (?, ?)"
                + " RETURNING vehicle_make_id")) {

                bindParameters(preparedStatement, vehicleMake, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long vehicleMakeId = resultSet.getObject(1, Long.class);
                    return vehicleMakeId;
                }
            }
        }
    }

    public final VehicleMake findById(long vehicleMakeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_make_id, make_name, country_of_origin, created_at"
                + " FROM vehicle_makes"
                + " WHERE vehicle_make_id = ?")) {

                preparedStatement.setObject(1, vehicleMakeId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    VehicleMake vehicleMake = mapRow(resultSet);
                    return vehicleMake;
                }
            }
        }
    }

    public final ArrayList<VehicleMake> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_make_id, make_name, country_of_origin, created_at"
                + " FROM vehicle_makes"
                + " ORDER BY vehicle_make_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<VehicleMake> vehicleMakes = new ArrayList<>();
                    while (resultSet.next()) {
                        VehicleMake vehicleMake = mapRow(resultSet);
                        vehicleMakes.add(vehicleMake);
                    }
                    return vehicleMakes;
                }
            }
        }
    }

    public final boolean update(VehicleMake vehicleMake) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE vehicle_makes"
                + " SET make_name = ?,"
                + " country_of_origin = ?"
                + " WHERE vehicle_make_id = ?")) {

                bindParameters(preparedStatement, vehicleMake, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long vehicleMakeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM vehicle_makes"
                + " WHERE vehicle_make_id = ?")) {

                preparedStatement.setObject(1, vehicleMakeId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, VehicleMake vehicleMake, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, vehicleMake.makeName(), Types.VARCHAR);
        preparedStatement.setObject(2, vehicleMake.countryOfOrigin(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(3, vehicleMake.vehicleMakeId(), Types.BIGINT);
        }
    }

    private static final VehicleMake mapRow(ResultSet resultSet) throws SQLException {
        VehicleMake vehicleMake = new VehicleMake(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, String.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, LocalDateTime.class)
        );
        return vehicleMake;
    }
}
