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
import data.models.VehicleModel;

public final class VehicleModelRepository {
    private final DataSource dataSource;

    public VehicleModelRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(VehicleModel vehicleModel) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO vehicle_models"
                + " (vehicle_make_id, model_name, model_year, vehicle_type, fuel_type,"
                + " engine_capacity_liters, transmission_type, drivetrain, seating_capacity,"
                + " cargo_capacity_cubic_meters, gross_vehicle_weight_kg)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?)"
                + " RETURNING vehicle_model_id")) {

                bindParameters(preparedStatement, vehicleModel, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long vehicleModelId = resultSet.getObject(1, Long.class);
                    return vehicleModelId;
                }
            }
        }
    }

    public final VehicleModel findById(long vehicleModelId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_model_id, vehicle_make_id, model_name, model_year, vehicle_type,"
                + " fuel_type, engine_capacity_liters, transmission_type, drivetrain, seating_capacity,"
                + " cargo_capacity_cubic_meters, gross_vehicle_weight_kg, created_at"
                + " FROM vehicle_models"
                + " WHERE vehicle_model_id = ?")) {

                preparedStatement.setObject(1, vehicleModelId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    VehicleModel vehicleModel = mapRow(resultSet);
                    return vehicleModel;
                }
            }
        }
    }

    public final ArrayList<VehicleModel> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_model_id, vehicle_make_id, model_name, model_year, vehicle_type,"
                + " fuel_type, engine_capacity_liters, transmission_type, drivetrain, seating_capacity,"
                + " cargo_capacity_cubic_meters, gross_vehicle_weight_kg, created_at"
                + " FROM vehicle_models"
                + " ORDER BY vehicle_model_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<VehicleModel> vehicleModels = new ArrayList<>();
                    while (resultSet.next()) {
                        VehicleModel vehicleModel = mapRow(resultSet);
                        vehicleModels.add(vehicleModel);
                    }
                    return vehicleModels;
                }
            }
        }
    }

    public final boolean update(VehicleModel vehicleModel) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE vehicle_models"
                + " SET vehicle_make_id = ?,"
                + " model_name = ?,"
                + " model_year = ?,"
                + " vehicle_type = ?,"
                + " fuel_type = ?,"
                + " engine_capacity_liters = ?,"
                + " transmission_type = ?,"
                + " drivetrain = ?,"
                + " seating_capacity = ?,"
                + " cargo_capacity_cubic_meters = ?,"
                + " gross_vehicle_weight_kg = ?"
                + " WHERE vehicle_model_id = ?")) {

                bindParameters(preparedStatement, vehicleModel, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long vehicleModelId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM vehicle_models"
                + " WHERE vehicle_model_id = ?")) {

                preparedStatement.setObject(1, vehicleModelId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, VehicleModel vehicleModel, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, vehicleModel.vehicleMakeId(), Types.BIGINT);
        preparedStatement.setObject(2, vehicleModel.modelName(), Types.VARCHAR);
        preparedStatement.setObject(3, vehicleModel.modelYear(), Types.INTEGER);
        preparedStatement.setObject(4, vehicleModel.vehicleType(), Types.VARCHAR);
        preparedStatement.setObject(5, vehicleModel.fuelType(), Types.VARCHAR);
        preparedStatement.setObject(6, vehicleModel.engineCapacityLiters(), Types.NUMERIC);
        preparedStatement.setObject(7, vehicleModel.transmissionType(), Types.VARCHAR);
        preparedStatement.setObject(8, vehicleModel.drivetrain(), Types.VARCHAR);
        preparedStatement.setObject(9, vehicleModel.seatingCapacity(), Types.INTEGER);
        preparedStatement.setObject(10, vehicleModel.cargoCapacityCubicMeters(), Types.NUMERIC);
        preparedStatement.setObject(11, vehicleModel.grossVehicleWeightKg(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(12, vehicleModel.vehicleModelId(), Types.BIGINT);
        }
    }

    private static final VehicleModel mapRow(ResultSet resultSet) throws SQLException {
        VehicleModel vehicleModel = new VehicleModel(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, Integer.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, Integer.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, LocalDateTime.class)
        );
        return vehicleModel;
    }
}
