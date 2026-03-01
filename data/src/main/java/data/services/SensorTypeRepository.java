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
import data.models.SensorType;

public final class SensorTypeRepository {
    private final DataSource dataSource;

    public SensorTypeRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(SensorType sensorType) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO sensor_types"
                + " (sensor_type_name, sensor_category, measurement_unit, data_type,"
                + " min_value, max_value, description)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING sensor_type_id")) {

                bindParameters(preparedStatement, sensorType, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long sensorTypeId = resultSet.getObject(1, Long.class);
                    return sensorTypeId;
                }
            }
        }
    }

    public final SensorType findById(long sensorTypeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT sensor_type_id, sensor_type_name, sensor_category, measurement_unit,"
                + " data_type, min_value, max_value, description, created_at"
                + " FROM sensor_types"
                + " WHERE sensor_type_id = ?")) {

                preparedStatement.setObject(1, sensorTypeId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    SensorType sensorType = mapRow(resultSet);
                    return sensorType;
                }
            }
        }
    }

    public final ArrayList<SensorType> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT sensor_type_id, sensor_type_name, sensor_category, measurement_unit,"
                + " data_type, min_value, max_value, description, created_at"
                + " FROM sensor_types"
                + " ORDER BY sensor_type_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<SensorType> sensorTypes = new ArrayList<>();
                    while (resultSet.next()) {
                        SensorType sensorType = mapRow(resultSet);
                        sensorTypes.add(sensorType);
                    }
                    return sensorTypes;
                }
            }
        }
    }

    public final boolean update(SensorType sensorType) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE sensor_types"
                + " SET sensor_type_name = ?,"
                + " sensor_category = ?,"
                + " measurement_unit = ?,"
                + " data_type = ?,"
                + " min_value = ?,"
                + " max_value = ?,"
                + " description = ?"
                + " WHERE sensor_type_id = ?")) {

                bindParameters(preparedStatement, sensorType, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long sensorTypeId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM sensor_types"
                + " WHERE sensor_type_id = ?")) {

                preparedStatement.setObject(1, sensorTypeId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, SensorType sensorType, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, sensorType.sensorTypeName(), Types.VARCHAR);
        preparedStatement.setObject(2, sensorType.sensorCategory(), Types.VARCHAR);
        preparedStatement.setObject(3, sensorType.measurementUnit(), Types.VARCHAR);
        preparedStatement.setObject(4, sensorType.dataType(), Types.VARCHAR);
        preparedStatement.setObject(5, sensorType.minValue(), Types.NUMERIC);
        preparedStatement.setObject(6, sensorType.maxValue(), Types.NUMERIC);
        preparedStatement.setObject(7, sensorType.description(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(8, sensorType.sensorTypeId(), Types.BIGINT);
        }
    }

    private static final SensorType mapRow(ResultSet resultSet) throws SQLException {
        SensorType sensorType = new SensorType(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, String.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, LocalDateTime.class)
        );
        return sensorType;
    }
}
