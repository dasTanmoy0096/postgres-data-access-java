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
import data.models.Vehicle;

public final class VehicleRepository {
    private final DataSource dataSource;

    public VehicleRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Vehicle vehicle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO vehicles"
                + " (fleet_id, vehicle_model_id, vehicle_identification_number, license_plate,"
                + " registration_number, registration_country, registration_expiry_date,"
                + " purchase_date, purchase_price, current_odometer_km, current_engine_hours,"
                + " fuel_tank_capacity_liters, battery_capacity_kwh, color, status, is_active,"
                + " decommission_date, decommission_reason, notes)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING vehicle_id")) {

                bindParameters(preparedStatement, vehicle, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long vehicleId = resultSet.getObject(1, Long.class);
                    return vehicleId;
                }
            }
        }
    }

    public final Vehicle findById(long vehicleId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_id, fleet_id, vehicle_model_id, vehicle_identification_number,"
                + " license_plate, registration_number, registration_country,"
                + " registration_expiry_date, purchase_date, purchase_price,"
                + " current_odometer_km, current_engine_hours, fuel_tank_capacity_liters,"
                + " battery_capacity_kwh, color, status, is_active, decommission_date,"
                + " decommission_reason, notes, created_at, updated_at"
                + " FROM vehicles"
                + " WHERE vehicle_id = ?")) {

                preparedStatement.setObject(1, vehicleId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Vehicle vehicle = mapRow(resultSet);
                    return vehicle;
                }
            }
        }
    }

    public final ArrayList<Vehicle> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT vehicle_id, fleet_id, vehicle_model_id, vehicle_identification_number,"
                + " license_plate, registration_number, registration_country,"
                + " registration_expiry_date, purchase_date, purchase_price,"
                + " current_odometer_km, current_engine_hours, fuel_tank_capacity_liters,"
                + " battery_capacity_kwh, color, status, is_active, decommission_date,"
                + " decommission_reason, notes, created_at, updated_at"
                + " FROM vehicles"
                + " ORDER BY vehicle_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Vehicle> vehicles = new ArrayList<>();
                    while (resultSet.next()) {
                        Vehicle vehicle = mapRow(resultSet);
                        vehicles.add(vehicle);
                    }
                    return vehicles;
                }
            }
        }
    }

    public final boolean update(Vehicle vehicle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE vehicles"
                + " SET fleet_id = ?,"
                + " vehicle_model_id = ?,"
                + " vehicle_identification_number = ?,"
                + " license_plate = ?,"
                + " registration_number = ?,"
                + " registration_country = ?,"
                + " registration_expiry_date = ?,"
                + " purchase_date = ?,"
                + " purchase_price = ?,"
                + " current_odometer_km = ?,"
                + " current_engine_hours = ?,"
                + " fuel_tank_capacity_liters = ?,"
                + " battery_capacity_kwh = ?,"
                + " color = ?,"
                + " status = ?,"
                + " is_active = ?,"
                + " decommission_date = ?,"
                + " decommission_reason = ?,"
                + " notes = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE vehicle_id = ?")) {

                bindParameters(preparedStatement, vehicle, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long vehicleId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM vehicles"
                + " WHERE vehicle_id = ?")) {

                preparedStatement.setObject(1, vehicleId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Vehicle vehicle, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, vehicle.fleetId(), Types.BIGINT);
        preparedStatement.setObject(2, vehicle.vehicleModelId(), Types.BIGINT);
        preparedStatement.setObject(3, vehicle.vehicleIdentificationNumber(), Types.VARCHAR);
        preparedStatement.setObject(4, vehicle.licensePlate(), Types.VARCHAR);
        preparedStatement.setObject(5, vehicle.registrationNumber(), Types.VARCHAR);
        preparedStatement.setObject(6, vehicle.registrationCountry(), Types.VARCHAR);
        preparedStatement.setObject(7, vehicle.registrationExpiryDate(), Types.DATE);
        preparedStatement.setObject(8, vehicle.purchaseDate(), Types.DATE);
        preparedStatement.setObject(9, vehicle.purchasePrice(), Types.NUMERIC);
        preparedStatement.setObject(10, vehicle.currentOdometerKm(), Types.NUMERIC);
        preparedStatement.setObject(11, vehicle.currentEngineHours(), Types.NUMERIC);
        preparedStatement.setObject(12, vehicle.fuelTankCapacityLiters(), Types.NUMERIC);
        preparedStatement.setObject(13, vehicle.batteryCapacityKwh(), Types.NUMERIC);
        preparedStatement.setObject(14, vehicle.color(), Types.VARCHAR);
        preparedStatement.setObject(15, vehicle.status(), Types.VARCHAR);
        preparedStatement.setObject(16, vehicle.isActive(), Types.BOOLEAN);
        preparedStatement.setObject(17, vehicle.decommissionDate(), Types.DATE);
        preparedStatement.setObject(18, vehicle.decommissionReason(), Types.VARCHAR);
        preparedStatement.setObject(19, vehicle.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(20, vehicle.vehicleId(), Types.BIGINT);
        }
    }

    private static final Vehicle mapRow(ResultSet resultSet) throws SQLException {
        Vehicle vehicle = new Vehicle(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, LocalDate.class),
            resultSet.getObject(9, LocalDate.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, BigDecimal.class),
            resultSet.getObject(15, String.class),
            resultSet.getObject(16, String.class),
            resultSet.getObject(17, Boolean.class),
            resultSet.getObject(18, LocalDate.class),
            resultSet.getObject(19, String.class),
            resultSet.getObject(20, String.class),
            resultSet.getObject(21, LocalDateTime.class),
            resultSet.getObject(22, LocalDateTime.class)
        );
        return vehicle;
    }
}
