package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.FuelTelemetry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class FuelTelemetryRepositoryTests {
    private final long vehicleId;

    public FuelTelemetryRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnFuelTelemetry_WhenIdExists() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        LocalDateTime telemetryTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, telemetryTimestamp,
            new BigDecimal("38.75"), new BigDecimal("60.00"), new BigDecimal("7.20"),
            new BigDecimal("14.00"), new BigDecimal("13.50"), new BigDecimal("420.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        FuelTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(telemetryTimestamp, found.telemetryTimestamp());
        Assertions.assertEquals(0, new BigDecimal("38.75").compareTo(found.fuelLevelLiters()));
        Assertions.assertEquals(0, new BigDecimal("60.00").compareTo(found.fuelLevelPercent()));
        Assertions.assertEquals(0, new BigDecimal("7.20").compareTo(found.fuelRateLitersPerHour()));
        Assertions.assertEquals(0, new BigDecimal("14.00").compareTo(found.instantaneousFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("13.50").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("420.00").compareTo(found.distanceToEmptyKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();
        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            null, null, null,
            null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        FuelTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.telemetryTimestamp());
        Assertions.assertNull(found.fuelLevelLiters());
        Assertions.assertNull(found.fuelLevelPercent());
        Assertions.assertNull(found.fuelRateLitersPerHour());
        Assertions.assertNull(found.instantaneousFuelEconomyKmpl());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.distanceToEmptyKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        FuelTelemetry found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("40.00"), new BigDecimal("62.00"), new BigDecimal("7.80"),
            new BigDecimal("13.00"), new BigDecimal("12.50"), new BigDecimal("380.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        ArrayList<FuelTelemetry> fuelRecords = repository.findAll();

        Assertions.assertTrue(fuelRecords.size() >= 1);

        boolean found = false;
        for (FuelTelemetry fuel : fuelRecords) {
            if (fuel.fuelTelemetryId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyFuelTelemetry_WhenIdExists() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        LocalDateTime fuelTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, fuelTimestamp,
            new BigDecimal("42.50"), new BigDecimal("65.00"), new BigDecimal("8.50"),
            new BigDecimal("12.50"), new BigDecimal("11.80"), new BigDecimal("350.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        FuelTelemetry updatedFuel = new FuelTelemetry(
            insertedId, vehicleId, fuelTimestamp,
            new BigDecimal("35.00"), new BigDecimal("54.00"), new BigDecimal("9.00"),
            new BigDecimal("11.00"), new BigDecimal("10.50"), new BigDecimal("280.00"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedFuel);
        Assertions.assertTrue(updateResult);

        FuelTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(fuelTimestamp, found.telemetryTimestamp());
        Assertions.assertEquals(0, new BigDecimal("35.00").compareTo(found.fuelLevelLiters()));
        Assertions.assertEquals(0, new BigDecimal("54.00").compareTo(found.fuelLevelPercent()));
        Assertions.assertEquals(0, new BigDecimal("9.00").compareTo(found.fuelRateLitersPerHour()));
        Assertions.assertEquals(0, new BigDecimal("11.00").compareTo(found.instantaneousFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("10.50").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("280.00").compareTo(found.distanceToEmptyKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        LocalDateTime fuelTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, fuelTimestamp,
            new BigDecimal("42.50"), new BigDecimal("65.00"), new BigDecimal("8.50"),
            new BigDecimal("12.50"), new BigDecimal("11.80"), new BigDecimal("350.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        FuelTelemetry updatedFuel = new FuelTelemetry(
            insertedId, vehicleId, fuelTimestamp,
            null, null, null,
            null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedFuel);
        Assertions.assertTrue(updateResult);

        FuelTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(fuelTimestamp, found.telemetryTimestamp());
        Assertions.assertNull(found.fuelLevelLiters());
        Assertions.assertNull(found.fuelLevelPercent());
        Assertions.assertNull(found.fuelRateLitersPerHour());
        Assertions.assertNull(found.instantaneousFuelEconomyKmpl());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.distanceToEmptyKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();
        FuelTelemetry nonExistent = new FuelTelemetry(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            new BigDecimal("30.00"), new BigDecimal("46.00"), new BigDecimal("6.50"),
            new BigDecimal("11.00"), new BigDecimal("10.80"), new BigDecimal("300.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveFuelTelemetry_WhenIdExists() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        FuelTelemetry testFuel = new FuelTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("45.00"), new BigDecimal("70.00"), new BigDecimal("9.00"),
            new BigDecimal("15.00"), new BigDecimal("14.00"), new BigDecimal("450.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFuel);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        FuelTelemetry found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FuelTelemetryRepository repository = new FuelTelemetryRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
