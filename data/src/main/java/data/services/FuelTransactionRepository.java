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
import data.models.FuelTransaction;

public final class FuelTransactionRepository {
    private final DataSource dataSource;

    public FuelTransactionRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(FuelTransaction fuelTransaction) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO fuel_transactions"
                + " (vehicle_id, driver_id, transaction_timestamp, fuel_type,"
                + " quantity_liters, price_per_liter, total_cost, odometer_km,"
                + " is_full_tank, fuel_station_name, fuel_station_location,"
                + " latitude, longitude, payment_method, receipt_number, notes)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?, ?)"
                + " RETURNING fuel_transaction_id")) {

                bindParameters(preparedStatement, fuelTransaction, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long fuelTransactionId = resultSet.getObject(1, Long.class);
                    return fuelTransactionId;
                }
            }
        }
    }

    public final FuelTransaction findById(long fuelTransactionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fuel_transaction_id, vehicle_id, driver_id, transaction_timestamp,"
                + " fuel_type, quantity_liters, price_per_liter, total_cost, odometer_km,"
                + " is_full_tank, fuel_station_name, fuel_station_location,"
                + " latitude, longitude, payment_method, receipt_number, notes, created_at"
                + " FROM fuel_transactions"
                + " WHERE fuel_transaction_id = ?")) {

                preparedStatement.setObject(1, fuelTransactionId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    FuelTransaction fuelTransaction = mapRow(resultSet);
                    return fuelTransaction;
                }
            }
        }
    }

    public final ArrayList<FuelTransaction> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT fuel_transaction_id, vehicle_id, driver_id, transaction_timestamp,"
                + " fuel_type, quantity_liters, price_per_liter, total_cost, odometer_km,"
                + " is_full_tank, fuel_station_name, fuel_station_location,"
                + " latitude, longitude, payment_method, receipt_number, notes, created_at"
                + " FROM fuel_transactions"
                + " ORDER BY fuel_transaction_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<FuelTransaction> fuelTransactions = new ArrayList<>();
                    while (resultSet.next()) {
                        FuelTransaction fuelTransaction = mapRow(resultSet);
                        fuelTransactions.add(fuelTransaction);
                    }
                    return fuelTransactions;
                }
            }
        }
    }

    public final boolean update(FuelTransaction fuelTransaction) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE fuel_transactions"
                + " SET vehicle_id = ?,"
                + " driver_id = ?,"
                + " transaction_timestamp = ?,"
                + " fuel_type = ?,"
                + " quantity_liters = ?,"
                + " price_per_liter = ?,"
                + " total_cost = ?,"
                + " odometer_km = ?,"
                + " is_full_tank = ?,"
                + " fuel_station_name = ?,"
                + " fuel_station_location = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " payment_method = ?,"
                + " receipt_number = ?,"
                + " notes = ?"
                + " WHERE fuel_transaction_id = ?")) {

                bindParameters(preparedStatement, fuelTransaction, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long fuelTransactionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM fuel_transactions"
                + " WHERE fuel_transaction_id = ?")) {

                preparedStatement.setObject(1, fuelTransactionId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, FuelTransaction fuelTransaction, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, fuelTransaction.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, fuelTransaction.driverId(), Types.BIGINT);
        preparedStatement.setObject(3, fuelTransaction.transactionTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, fuelTransaction.fuelType(), Types.VARCHAR);
        preparedStatement.setObject(5, fuelTransaction.quantityLiters(), Types.NUMERIC);
        preparedStatement.setObject(6, fuelTransaction.pricePerLiter(), Types.NUMERIC);
        preparedStatement.setObject(7, fuelTransaction.totalCost(), Types.NUMERIC);
        preparedStatement.setObject(8, fuelTransaction.odometerKm(), Types.NUMERIC);
        preparedStatement.setObject(9, fuelTransaction.isFullTank(), Types.BOOLEAN);
        preparedStatement.setObject(10, fuelTransaction.fuelStationName(), Types.VARCHAR);
        preparedStatement.setObject(11, fuelTransaction.fuelStationLocation(), Types.VARCHAR);
        preparedStatement.setObject(12, fuelTransaction.latitude(), Types.NUMERIC);
        preparedStatement.setObject(13, fuelTransaction.longitude(), Types.NUMERIC);
        preparedStatement.setObject(14, fuelTransaction.paymentMethod(), Types.VARCHAR);
        preparedStatement.setObject(15, fuelTransaction.receiptNumber(), Types.VARCHAR);
        preparedStatement.setObject(16, fuelTransaction.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(17, fuelTransaction.fuelTransactionId(), Types.BIGINT);
        }
    }

    private static final FuelTransaction mapRow(ResultSet resultSet) throws SQLException {
        FuelTransaction fuelTransaction = new FuelTransaction(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, Boolean.class),
            resultSet.getObject(11, String.class),
            resultSet.getObject(12, String.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, BigDecimal.class),
            resultSet.getObject(15, String.class),
            resultSet.getObject(16, String.class),
            resultSet.getObject(17, String.class),
            resultSet.getObject(18, LocalDateTime.class)
        );
        return fuelTransaction;
    }
}
