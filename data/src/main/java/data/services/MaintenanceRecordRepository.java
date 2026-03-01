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
import data.models.MaintenanceRecord;

public final class MaintenanceRecordRepository {
    private final DataSource dataSource;

    public MaintenanceRecordRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(MaintenanceRecord maintenanceRecord) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO maintenance_records"
                + " (vehicle_id, maintenance_type_id, scheduled_date, completed_date,"
                + " odometer_at_service_km, engine_hours_at_service, service_provider_name,"
                + " service_provider_contact, labor_cost, parts_cost, total_cost,"
                + " service_description, parts_replaced, next_service_due_km,"
                + " next_service_due_date, status)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?)"
                + " RETURNING maintenance_record_id")) {

                bindParameters(preparedStatement, maintenanceRecord, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long maintenanceRecordId = resultSet.getObject(1, Long.class);
                    return maintenanceRecordId;
                }
            }
        }
    }

    public final MaintenanceRecord findById(long maintenanceRecordId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT maintenance_record_id, vehicle_id, maintenance_type_id,"
                + " scheduled_date, completed_date, odometer_at_service_km,"
                + " engine_hours_at_service, service_provider_name, service_provider_contact,"
                + " labor_cost, parts_cost, total_cost, service_description, parts_replaced,"
                + " next_service_due_km, next_service_due_date, status, created_at, updated_at"
                + " FROM maintenance_records"
                + " WHERE maintenance_record_id = ?")) {

                preparedStatement.setObject(1, maintenanceRecordId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    MaintenanceRecord maintenanceRecord = mapRow(resultSet);
                    return maintenanceRecord;
                }
            }
        }
    }

    public final ArrayList<MaintenanceRecord> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT maintenance_record_id, vehicle_id, maintenance_type_id,"
                + " scheduled_date, completed_date, odometer_at_service_km,"
                + " engine_hours_at_service, service_provider_name, service_provider_contact,"
                + " labor_cost, parts_cost, total_cost, service_description, parts_replaced,"
                + " next_service_due_km, next_service_due_date, status, created_at, updated_at"
                + " FROM maintenance_records"
                + " ORDER BY maintenance_record_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<MaintenanceRecord> maintenanceRecords = new ArrayList<>();
                    while (resultSet.next()) {
                        MaintenanceRecord maintenanceRecord = mapRow(resultSet);
                        maintenanceRecords.add(maintenanceRecord);
                    }
                    return maintenanceRecords;
                }
            }
        }
    }

    public final boolean update(MaintenanceRecord maintenanceRecord) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE maintenance_records"
                + " SET vehicle_id = ?,"
                + " maintenance_type_id = ?,"
                + " scheduled_date = ?,"
                + " completed_date = ?,"
                + " odometer_at_service_km = ?,"
                + " engine_hours_at_service = ?,"
                + " service_provider_name = ?,"
                + " service_provider_contact = ?,"
                + " labor_cost = ?,"
                + " parts_cost = ?,"
                + " total_cost = ?,"
                + " service_description = ?,"
                + " parts_replaced = ?,"
                + " next_service_due_km = ?,"
                + " next_service_due_date = ?,"
                + " status = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE maintenance_record_id = ?")) {

                bindParameters(preparedStatement, maintenanceRecord, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long maintenanceRecordId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM maintenance_records"
                + " WHERE maintenance_record_id = ?")) {

                preparedStatement.setObject(1, maintenanceRecordId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, MaintenanceRecord maintenanceRecord, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, maintenanceRecord.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, maintenanceRecord.maintenanceTypeId(), Types.BIGINT);
        preparedStatement.setObject(3, maintenanceRecord.scheduledDate(), Types.DATE);
        preparedStatement.setObject(4, maintenanceRecord.completedDate(), Types.DATE);
        preparedStatement.setObject(5, maintenanceRecord.odometerAtServiceKm(), Types.NUMERIC);
        preparedStatement.setObject(6, maintenanceRecord.engineHoursAtService(), Types.NUMERIC);
        preparedStatement.setObject(7, maintenanceRecord.serviceProviderName(), Types.VARCHAR);
        preparedStatement.setObject(8, maintenanceRecord.serviceProviderContact(), Types.VARCHAR);
        preparedStatement.setObject(9, maintenanceRecord.laborCost(), Types.NUMERIC);
        preparedStatement.setObject(10, maintenanceRecord.partsCost(), Types.NUMERIC);
        preparedStatement.setObject(11, maintenanceRecord.totalCost(), Types.NUMERIC);
        preparedStatement.setObject(12, maintenanceRecord.serviceDescription(), Types.VARCHAR);
        preparedStatement.setObject(13, maintenanceRecord.partsReplaced(), Types.VARCHAR);
        preparedStatement.setObject(14, maintenanceRecord.nextServiceDueKm(), Types.NUMERIC);
        preparedStatement.setObject(15, maintenanceRecord.nextServiceDueDate(), Types.DATE);
        preparedStatement.setObject(16, maintenanceRecord.status(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(17, maintenanceRecord.maintenanceRecordId(), Types.BIGINT);
        }
    }

    private static final MaintenanceRecord mapRow(ResultSet resultSet) throws SQLException {
        MaintenanceRecord maintenanceRecord = new MaintenanceRecord(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDate.class),
            resultSet.getObject(5, LocalDate.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, BigDecimal.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, String.class),
            resultSet.getObject(15, BigDecimal.class),
            resultSet.getObject(16, LocalDate.class),
            resultSet.getObject(17, String.class),
            resultSet.getObject(18, LocalDateTime.class),
            resultSet.getObject(19, LocalDateTime.class)
        );
        return maintenanceRecord;
    }
}
