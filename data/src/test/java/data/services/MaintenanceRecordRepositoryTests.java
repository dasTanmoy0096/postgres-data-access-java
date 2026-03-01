package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.MaintenanceRecord;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class MaintenanceRecordRepositoryTests {
    private final long maintenanceTypeId;
    private final long vehicleId;

    public MaintenanceRecordRepositoryTests(TestDataFixture testDataFixture) {
        maintenanceTypeId = testDataFixture.getMaintenanceTypeId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnMaintenanceRecord_WhenIdExists() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 5),
            new BigDecimal("50000.00"), new BigDecimal("1200.00"),
            "AutoCare Plus", "+1-555-1234",
            new BigDecimal("150.00"), new BigDecimal("320.00"), new BigDecimal("470.00"),
            "Full engine service", "Oil filter, spark plugs",
            new BigDecimal("60000.00"), LocalDate.of(2025, 12, 1),
            "completed",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        MaintenanceRecord found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.maintenanceRecordId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(maintenanceTypeId, found.maintenanceTypeId());
        Assertions.assertEquals(LocalDate.of(2025, 6, 1), found.scheduledDate());
        Assertions.assertEquals(LocalDate.of(2025, 6, 5), found.completedDate());
        Assertions.assertEquals(0, new BigDecimal("50000.00").compareTo(found.odometerAtServiceKm()));
        Assertions.assertEquals(0, new BigDecimal("1200.00").compareTo(found.engineHoursAtService()));
        Assertions.assertEquals("AutoCare Plus", found.serviceProviderName());
        Assertions.assertEquals("+1-555-1234", found.serviceProviderContact());
        Assertions.assertEquals(0, new BigDecimal("150.00").compareTo(found.laborCost()));
        Assertions.assertEquals(0, new BigDecimal("320.00").compareTo(found.partsCost()));
        Assertions.assertEquals(0, new BigDecimal("470.00").compareTo(found.totalCost()));
        Assertions.assertEquals("Full engine service", found.serviceDescription());
        Assertions.assertEquals("Oil filter, spark plugs", found.partsReplaced());
        Assertions.assertEquals(0, new BigDecimal("60000.00").compareTo(found.nextServiceDueKm()));
        Assertions.assertEquals(LocalDate.of(2025, 12, 1), found.nextServiceDueDate());
        Assertions.assertEquals("completed", found.status());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            null, null, null, null,
            null, null,
            null, null, null, null, null,
            null, null, "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        MaintenanceRecord found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.maintenanceRecordId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(maintenanceTypeId, found.maintenanceTypeId());
        Assertions.assertNull(found.scheduledDate());
        Assertions.assertNull(found.completedDate());
        Assertions.assertNull(found.odometerAtServiceKm());
        Assertions.assertNull(found.engineHoursAtService());
        Assertions.assertNull(found.serviceProviderName());
        Assertions.assertNull(found.serviceProviderContact());
        Assertions.assertNull(found.laborCost());
        Assertions.assertNull(found.partsCost());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.serviceDescription());
        Assertions.assertNull(found.partsReplaced());
        Assertions.assertNull(found.nextServiceDueKm());
        Assertions.assertNull(found.nextServiceDueDate());
        Assertions.assertEquals("scheduled", found.status());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 3),
            new BigDecimal("52000.00"), new BigDecimal("1150.00"),
            "Fleet Maintenance Co", "+1-555-4321",
            new BigDecimal("120.00"), new BigDecimal("250.00"), new BigDecimal("370.00"), "Brake inspection", "Brake pads",
            new BigDecimal("58000.00"), LocalDate.of(2025, 10, 1), "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        ArrayList<MaintenanceRecord> records = repository.findAll();

        Assertions.assertTrue(records.size() >= 1);

        boolean found = false;
        for (MaintenanceRecord maintenanceRecord : records) {
            if (maintenanceRecord.maintenanceRecordId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyMaintenanceRecord_WhenIdExists() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 3),
            new BigDecimal("50000.00"), new BigDecimal("1050.00"),
            "AutoCare Plus", "+1-555-1234",
            new BigDecimal("100.00"), new BigDecimal("80.00"), new BigDecimal("180.00"), "Scheduled oil change", "None",
            new BigDecimal("55000.00"), LocalDate.of(2025, 9, 1), "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        MaintenanceRecord updatedRecord = new MaintenanceRecord(
            insertedId, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 10),
            new BigDecimal("50000.00"), new BigDecimal("1200.00"),
            "QuickFix Auto", "+1-555-9876",
            new BigDecimal("200.00"), new BigDecimal("150.00"), new BigDecimal("350.00"),
            "Oil change and inspection", "Oil filter",
            new BigDecimal("60000.00"), LocalDate.of(2025, 12, 10),
            "completed",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedRecord);
        Assertions.assertTrue(updateResult);

        MaintenanceRecord found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.maintenanceRecordId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(maintenanceTypeId, found.maintenanceTypeId());
        Assertions.assertEquals(LocalDate.of(2025, 6, 1), found.scheduledDate());
        Assertions.assertEquals(LocalDate.of(2025, 6, 10), found.completedDate());
        Assertions.assertEquals(0, new BigDecimal("50000.00").compareTo(found.odometerAtServiceKm()));
        Assertions.assertEquals(0, new BigDecimal("1200.00").compareTo(found.engineHoursAtService()));
        Assertions.assertEquals("QuickFix Auto", found.serviceProviderName());
        Assertions.assertEquals("+1-555-9876", found.serviceProviderContact());
        Assertions.assertEquals(0, new BigDecimal("200.00").compareTo(found.laborCost()));
        Assertions.assertEquals(0, new BigDecimal("150.00").compareTo(found.partsCost()));
        Assertions.assertEquals(0, new BigDecimal("350.00").compareTo(found.totalCost()));
        Assertions.assertEquals("Oil change and inspection", found.serviceDescription());
        Assertions.assertEquals("Oil filter", found.partsReplaced());
        Assertions.assertEquals(0, new BigDecimal("60000.00").compareTo(found.nextServiceDueKm()));
        Assertions.assertEquals(LocalDate.of(2025, 12, 10), found.nextServiceDueDate());
        Assertions.assertEquals("completed", found.status());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 3),
            new BigDecimal("50000.00"), new BigDecimal("1050.00"),
            "AutoCare Plus", "+1-555-1234",
            new BigDecimal("100.00"), new BigDecimal("80.00"), new BigDecimal("180.00"), "Scheduled oil change", "None",
            new BigDecimal("55000.00"), LocalDate.of(2025, 9, 1), "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        MaintenanceRecord updatedRecord = new MaintenanceRecord(
            insertedId, vehicleId, maintenanceTypeId,
            null, null, null, null,
            null, null,
            null, null, null, null, null,
            null, null, "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedRecord);
        Assertions.assertTrue(updateResult);

        MaintenanceRecord found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.maintenanceRecordId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(maintenanceTypeId, found.maintenanceTypeId());
        Assertions.assertNull(found.scheduledDate());
        Assertions.assertNull(found.completedDate());
        Assertions.assertNull(found.odometerAtServiceKm());
        Assertions.assertNull(found.engineHoursAtService());
        Assertions.assertNull(found.serviceProviderName());
        Assertions.assertNull(found.serviceProviderContact());
        Assertions.assertNull(found.laborCost());
        Assertions.assertNull(found.partsCost());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.serviceDescription());
        Assertions.assertNull(found.partsReplaced());
        Assertions.assertNull(found.nextServiceDueKm());
        Assertions.assertNull(found.nextServiceDueDate());
        Assertions.assertEquals("in_progress", found.status());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();
        MaintenanceRecord nonExistent = new MaintenanceRecord(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE,
            LocalDate.of(2025, 8, 1), LocalDate.of(2025, 8, 5), new BigDecimal("60000.00"), new BigDecimal("1300.00"),
            "AutoFix Shop", "+1-555-0000",
            new BigDecimal("80.00"), new BigDecimal("100.00"), new BigDecimal("180.00"), "Tire rotation", "None",
            new BigDecimal("65000.00"), LocalDate.of(2025, 11, 1), "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveMaintenanceRecord_WhenIdExists() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        MaintenanceRecord testRecord = new MaintenanceRecord(
            0L, vehicleId, maintenanceTypeId,
            LocalDate.of(2025, 5, 15), LocalDate.of(2025, 5, 16),
            new BigDecimal("48000.00"), new BigDecimal("1050.00"),
            "Precision Auto", "+1-555-8888",
            new BigDecimal("90.00"), new BigDecimal("180.00"), new BigDecimal("270.00"), "Air filter replacement", "Air filter",
            new BigDecimal("54000.00"), LocalDate.of(2025, 8, 15), "scheduled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRecord);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        MaintenanceRecord found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        MaintenanceRecordRepository repository = new MaintenanceRecordRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
