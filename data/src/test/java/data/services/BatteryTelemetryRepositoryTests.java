package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.BatteryTelemetry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class BatteryTelemetryRepositoryTests {
    private final long vehicleId;

    public BatteryTelemetryRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnBatteryTelemetry_WhenIdExists() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        LocalDateTime telemetryTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, telemetryTimestamp,
            new BigDecimal("72.00"), new BigDecimal("390.50"), new BigDecimal("12.00"),
            new BigDecimal("22.00"), new BigDecimal("92.50"), new BigDecimal("280.00"),
            "discharging", 0,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        BatteryTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.batteryTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(telemetryTimestamp, found.telemetryTimestamp());
        Assertions.assertEquals(0, new BigDecimal("72.00").compareTo(found.batteryChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("390.50").compareTo(found.batteryVoltageVolts()));
        Assertions.assertEquals(0, new BigDecimal("12.00").compareTo(found.batteryCurrentAmps()));
        Assertions.assertEquals(0, new BigDecimal("22.00").compareTo(found.batteryTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("92.50").compareTo(found.batteryHealthPercent()));
        Assertions.assertEquals(0, new BigDecimal("280.00").compareTo(found.rangeRemainingKm()));
        Assertions.assertEquals("discharging", found.chargingStatus());
        TestStaticUtilities.assertEquals(0, found.estimatedTimeToFullChargeMinutes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();
        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            null, null, null,
            null, null, null,
            null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        BatteryTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.batteryTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.telemetryTimestamp());
        Assertions.assertNull(found.batteryChargePercent());
        Assertions.assertNull(found.batteryVoltageVolts());
        Assertions.assertNull(found.batteryCurrentAmps());
        Assertions.assertNull(found.batteryTemperatureCelsius());
        Assertions.assertNull(found.batteryHealthPercent());
        Assertions.assertNull(found.rangeRemainingKm());
        Assertions.assertNull(found.chargingStatus());
        Assertions.assertNull(found.estimatedTimeToFullChargeMinutes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        BatteryTelemetry found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("60.00"), new BigDecimal("380.00"), new BigDecimal("10.00"),
            new BigDecimal("23.00"), new BigDecimal("90.00"), new BigDecimal("250.00"),
            "idle", 0,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        ArrayList<BatteryTelemetry> batteryRecords = repository.findAll();

        Assertions.assertTrue(batteryRecords.size() >= 1);

        boolean found = false;
        for (BatteryTelemetry battery : batteryRecords) {
            if (battery.batteryTelemetryId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyBatteryTelemetry_WhenIdExists() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        LocalDateTime batteryTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, batteryTimestamp,
            new BigDecimal("85.50"), new BigDecimal("400.00"), new BigDecimal("15.00"),
            new BigDecimal("25.00"), new BigDecimal("95.00"), new BigDecimal("320.00"),
            "charging", 45,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        BatteryTelemetry updatedBattery = new BatteryTelemetry(
            insertedId, vehicleId, batteryTimestamp,
            new BigDecimal("100.00"), new BigDecimal("410.00"), new BigDecimal("0.50"),
            new BigDecimal("24.00"), new BigDecimal("95.00"), new BigDecimal("400.00"),
            "full", 0,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedBattery);
        Assertions.assertTrue(updateResult);

        BatteryTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.batteryTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(batteryTimestamp, found.telemetryTimestamp());
        Assertions.assertEquals(0, new BigDecimal("100.00").compareTo(found.batteryChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("410.00").compareTo(found.batteryVoltageVolts()));
        Assertions.assertEquals(0, new BigDecimal("0.50").compareTo(found.batteryCurrentAmps()));
        Assertions.assertEquals(0, new BigDecimal("24.00").compareTo(found.batteryTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("95.00").compareTo(found.batteryHealthPercent()));
        Assertions.assertEquals(0, new BigDecimal("400.00").compareTo(found.rangeRemainingKm()));
        Assertions.assertEquals("full", found.chargingStatus());
        TestStaticUtilities.assertEquals(0, found.estimatedTimeToFullChargeMinutes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        LocalDateTime batteryTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, batteryTimestamp,
            new BigDecimal("85.50"), new BigDecimal("400.00"), new BigDecimal("15.00"),
            new BigDecimal("25.00"), new BigDecimal("95.00"), new BigDecimal("320.00"),
            "charging", 45,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        LocalDateTime updatedTimestamp = LocalDateTime.of(2026, 3, 1, 12, 0, 0);
        BatteryTelemetry updatedBattery = new BatteryTelemetry(
            insertedId, vehicleId, updatedTimestamp,
            null, null, null,
            null, null, null,
            null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedBattery);
        Assertions.assertTrue(updateResult);

        BatteryTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.batteryTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(updatedTimestamp, found.telemetryTimestamp());
        Assertions.assertNull(found.batteryChargePercent());
        Assertions.assertNull(found.batteryVoltageVolts());
        Assertions.assertNull(found.batteryCurrentAmps());
        Assertions.assertNull(found.batteryTemperatureCelsius());
        Assertions.assertNull(found.batteryHealthPercent());
        Assertions.assertNull(found.rangeRemainingKm());
        Assertions.assertNull(found.chargingStatus());
        Assertions.assertNull(found.estimatedTimeToFullChargeMinutes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();
        BatteryTelemetry nonExistent = new BatteryTelemetry(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            new BigDecimal("50.00"), new BigDecimal("370.00"), new BigDecimal("8.00"),
            new BigDecimal("20.00"), new BigDecimal("88.00"), new BigDecimal("200.00"),
            "discharging", 0,
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveBatteryTelemetry_WhenIdExists() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        BatteryTelemetry testBattery = new BatteryTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("55.00"), new BigDecimal("375.00"), new BigDecimal("9.00"),
            new BigDecimal("21.00"), new BigDecimal("89.00"), new BigDecimal("230.00"),
            "charging", 30,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testBattery);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        BatteryTelemetry found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        BatteryTelemetryRepository repository = new BatteryTelemetryRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
