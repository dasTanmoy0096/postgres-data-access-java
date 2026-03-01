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
import data.models.VehicleSensor;

public final class VehicleSensorRepository {
    private final DataSource dataSource;

    public VehicleSensorRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(VehicleSensor vehicleSensor) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO vehicle_sensors"
                + " (vehicle_id, sensor_type_id, sensor_serial_number, sensor_manufacturer,"
                + " sensor_model, installation_date, calibration_date, next_calibration_date,"
                + " sampling_rate_hz, is_active, deactivation_date, notes)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING vehicle_sensor_id")) {

                bindParameters(preparedStatement, vehicleSensor, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long vehicleSensorId = resultSet.getObject(1, Long.class);
                    return vehicleSensorId;
                }
            }
        }
    }

    public final VehicleSensor findById(long vehicleSensorId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_sensor_id, vehicle_id, sensor_type_id, sensor_serial_number,"
                + " sensor_manufacturer, sensor_model, installation_date, calibration_date,"
                + " next_calibration_date, sampling_rate_hz, is_active, deactivation_date,"
                + " notes, created_at, updated_at"
                + " FROM vehicle_sensors"
                + " WHERE vehicle_sensor_id = ?")) {

                preparedStatement.setObject(1, vehicleSensorId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    VehicleSensor vehicleSensor = mapRow(resultSet);
                    return vehicleSensor;
                }
            }
        }
    }

    public final ArrayList<VehicleSensor> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_sensor_id, vehicle_id, sensor_type_id, sensor_serial_number,"
                + " sensor_manufacturer, sensor_model, installation_date, calibration_date,"
                + " next_calibration_date, sampling_rate_hz, is_active, deactivation_date,"
                + " notes, created_at, updated_at"
                + " FROM vehicle_sensors"
                + " ORDER BY vehicle_sensor_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<VehicleSensor> vehicleSensors = new ArrayList<>();
                    while (resultSet.next()) {
                        VehicleSensor vehicleSensor = mapRow(resultSet);
                        vehicleSensors.add(vehicleSensor);
                    }
                    return vehicleSensors;
                }
            }
        }
    }

    public final boolean update(VehicleSensor vehicleSensor) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE vehicle_sensors"
                + " SET vehicle_id = ?,"
                + " sensor_type_id = ?,"
                + " sensor_serial_number = ?,"
                + " sensor_manufacturer = ?,"
                + " sensor_model = ?,"
                + " installation_date = ?,"
                + " calibration_date = ?,"
                + " next_calibration_date = ?,"
                + " sampling_rate_hz = ?,"
                + " is_active = ?,"
                + " deactivation_date = ?,"
                + " notes = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE vehicle_sensor_id = ?")) {

                bindParameters(preparedStatement, vehicleSensor, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long vehicleSensorId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM vehicle_sensors"
                + " WHERE vehicle_sensor_id = ?")) {

                preparedStatement.setObject(1, vehicleSensorId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, VehicleSensor vehicleSensor, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, vehicleSensor.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, vehicleSensor.sensorTypeId(), Types.BIGINT);
        preparedStatement.setObject(3, vehicleSensor.sensorSerialNumber(), Types.VARCHAR);
        preparedStatement.setObject(4, vehicleSensor.sensorManufacturer(), Types.VARCHAR);
        preparedStatement.setObject(5, vehicleSensor.sensorModel(), Types.VARCHAR);
        preparedStatement.setObject(6, vehicleSensor.installationDate(), Types.DATE);
        preparedStatement.setObject(7, vehicleSensor.calibrationDate(), Types.DATE);
        preparedStatement.setObject(8, vehicleSensor.nextCalibrationDate(), Types.DATE);
        preparedStatement.setObject(9, vehicleSensor.samplingRateHz(), Types.NUMERIC);
        preparedStatement.setObject(10, vehicleSensor.isActive(), Types.BOOLEAN);
        preparedStatement.setObject(11, vehicleSensor.deactivationDate(), Types.DATE);
        preparedStatement.setObject(12, vehicleSensor.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(13, vehicleSensor.vehicleSensorId(), Types.BIGINT);
        }
    }

    private static final VehicleSensor mapRow(ResultSet resultSet) throws SQLException {
        VehicleSensor vehicleSensor = new VehicleSensor(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, LocalDate.class),
            resultSet.getObject(8, LocalDate.class),
            resultSet.getObject(9, LocalDate.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, Boolean.class),
            resultSet.getObject(12, LocalDate.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, LocalDateTime.class),
            resultSet.getObject(15, LocalDateTime.class)
        );
        return vehicleSensor;
    }
}
