package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.EngineTelemetry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class EngineTelemetryRepositoryTests {
    private final long vehicleId;

    public EngineTelemetryRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnEngineTelemetry_WhenIdExists() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        LocalDateTime telemetryTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, telemetryTimestamp,
            2800, new BigDecimal("65.00"), new BigDecimal("88.50"),
            new BigDecimal("340.00"), new BigDecimal("105.00"), new BigDecimal("30.00"),
            new BigDecimal("40.00"), new BigDecimal("290.00"), new BigDecimal("980.25"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        EngineTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.engineTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(telemetryTimestamp, found.telemetryTimestamp());
        TestStaticUtilities.assertEquals(2800, found.engineRpm());
        Assertions.assertEquals(0, new BigDecimal("65.00").compareTo(found.engineLoadPercent()));
        Assertions.assertEquals(0, new BigDecimal("88.50").compareTo(found.coolantTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("340.00").compareTo(found.oilPressureKpa()));
        Assertions.assertEquals(0, new BigDecimal("105.00").compareTo(found.oilTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("30.00").compareTo(found.intakeAirTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("40.00").compareTo(found.throttlePositionPercent()));
        Assertions.assertEquals(0, new BigDecimal("290.00").compareTo(found.fuelPressureKpa()));
        Assertions.assertEquals(0, new BigDecimal("980.25").compareTo(found.engineRuntimeHours()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();
        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            null, null, null,
            null, null, null,
            null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        EngineTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.engineTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.telemetryTimestamp());
        Assertions.assertNull(found.engineRpm());
        Assertions.assertNull(found.engineLoadPercent());
        Assertions.assertNull(found.coolantTemperatureCelsius());
        Assertions.assertNull(found.oilPressureKpa());
        Assertions.assertNull(found.oilTemperatureCelsius());
        Assertions.assertNull(found.intakeAirTemperatureCelsius());
        Assertions.assertNull(found.throttlePositionPercent());
        Assertions.assertNull(found.fuelPressureKpa());
        Assertions.assertNull(found.engineRuntimeHours());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        EngineTelemetry found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            2200, new BigDecimal("55.00"), new BigDecimal("85.00"),
            new BigDecimal("330.00"), new BigDecimal("100.00"), new BigDecimal("28.00"),
            new BigDecimal("35.00"), new BigDecimal("280.00"), new BigDecimal("800.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        ArrayList<EngineTelemetry> engineRecords = repository.findAll();

        Assertions.assertTrue(engineRecords.size() >= 1);

        boolean found = false;
        for (EngineTelemetry engine : engineRecords) {
            if (engine.engineTelemetryId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyEngineTelemetry_WhenIdExists() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        LocalDateTime engineTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, engineTimestamp,
            3500, new BigDecimal("75.50"), new BigDecimal("90.00"),
            new BigDecimal("350.00"), new BigDecimal("110.00"), new BigDecimal("35.00"),
            new BigDecimal("45.00"), new BigDecimal("300.00"), new BigDecimal("1250.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        EngineTelemetry updatedEngine = new EngineTelemetry(
            insertedId, vehicleId, engineTimestamp,
            4000, new BigDecimal("80.00"), new BigDecimal("95.00"),
            new BigDecimal("360.00"), new BigDecimal("115.00"), new BigDecimal("38.00"),
            new BigDecimal("50.00"), new BigDecimal("310.00"), new BigDecimal("1260.75"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEngine);
        Assertions.assertTrue(updateResult);

        EngineTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.engineTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(engineTimestamp, found.telemetryTimestamp());
        TestStaticUtilities.assertEquals(4000, found.engineRpm());
        Assertions.assertEquals(0, new BigDecimal("80.00").compareTo(found.engineLoadPercent()));
        Assertions.assertEquals(0, new BigDecimal("95.00").compareTo(found.coolantTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("360.00").compareTo(found.oilPressureKpa()));
        Assertions.assertEquals(0, new BigDecimal("115.00").compareTo(found.oilTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("38.00").compareTo(found.intakeAirTemperatureCelsius()));
        Assertions.assertEquals(0, new BigDecimal("50.00").compareTo(found.throttlePositionPercent()));
        Assertions.assertEquals(0, new BigDecimal("310.00").compareTo(found.fuelPressureKpa()));
        Assertions.assertEquals(0, new BigDecimal("1260.75").compareTo(found.engineRuntimeHours()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        LocalDateTime engineTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, engineTimestamp,
            3500, new BigDecimal("75.50"), new BigDecimal("90.00"),
            new BigDecimal("350.00"), new BigDecimal("110.00"), new BigDecimal("35.00"),
            new BigDecimal("45.00"), new BigDecimal("300.00"), new BigDecimal("1250.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        EngineTelemetry updatedEngine = new EngineTelemetry(
            insertedId, vehicleId, engineTimestamp,
            null, null, null,
            null, null, null,
            null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEngine);
        Assertions.assertTrue(updateResult);

        EngineTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.engineTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(engineTimestamp, found.telemetryTimestamp());
        Assertions.assertNull(found.engineRpm());
        Assertions.assertNull(found.engineLoadPercent());
        Assertions.assertNull(found.coolantTemperatureCelsius());
        Assertions.assertNull(found.oilPressureKpa());
        Assertions.assertNull(found.oilTemperatureCelsius());
        Assertions.assertNull(found.intakeAirTemperatureCelsius());
        Assertions.assertNull(found.throttlePositionPercent());
        Assertions.assertNull(found.fuelPressureKpa());
        Assertions.assertNull(found.engineRuntimeHours());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();
        EngineTelemetry nonExistent = new EngineTelemetry(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            1800, new BigDecimal("45.00"), new BigDecimal("80.00"),
            new BigDecimal("320.00"), new BigDecimal("95.00"), new BigDecimal("25.00"),
            new BigDecimal("30.00"), new BigDecimal("270.00"), new BigDecimal("600.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveEngineTelemetry_WhenIdExists() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        EngineTelemetry testEngine = new EngineTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            3000, new BigDecimal("60.00"), new BigDecimal("87.00"),
            new BigDecimal("345.00"), new BigDecimal("102.00"), new BigDecimal("32.00"),
            new BigDecimal("40.00"), new BigDecimal("295.00"), new BigDecimal("950.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEngine);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        EngineTelemetry found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        EngineTelemetryRepository repository = new EngineTelemetryRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
