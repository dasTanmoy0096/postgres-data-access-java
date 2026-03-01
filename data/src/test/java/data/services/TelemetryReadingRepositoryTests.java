package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.TelemetryReading;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class TelemetryReadingRepositoryTests {
    private final long vehicleSensorId;

    public TelemetryReadingRepositoryTests(TestDataFixture testDataFixture) {
        vehicleSensorId = testDataFixture.getVehicleSensorId();
    }

    @Test
    public final void findById_ShouldReturnTelemetryReading_WhenIdExists() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        LocalDateTime readingTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, readingTimestamp, new BigDecimal("98.765432"),
            new BigDecimal("0.88"), false, "Sensor calibration issue", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        TelemetryReading found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.telemetryReadingId());
        Assertions.assertEquals(vehicleSensorId, found.vehicleSensorId());
        Assertions.assertEquals(readingTimestamp, found.readingTimestamp());
        Assertions.assertEquals(0, new BigDecimal("98.765432").compareTo(found.readingValue()));
        Assertions.assertEquals(0, new BigDecimal("0.88").compareTo(found.readingQualityScore()));
        Assertions.assertFalse(found.isAnomaly());
        Assertions.assertEquals("Sensor calibration issue", found.anomalyReason());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, LocalDateTime.now(), new BigDecimal("42.000000"),
            null, false, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        TelemetryReading found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.telemetryReadingId());
        Assertions.assertEquals(vehicleSensorId, found.vehicleSensorId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.readingTimestamp());
        Assertions.assertEquals(0, new BigDecimal("42.000000").compareTo(found.readingValue()));
        Assertions.assertNull(found.readingQualityScore());
        Assertions.assertFalse(found.isAnomaly());
        Assertions.assertNull(found.anomalyReason());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, LocalDateTime.now(), new BigDecimal("55.000000"),
            new BigDecimal("0.92"), true, "Sudden spike detected", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        ArrayList<TelemetryReading> readings = repository.findAll();

        Assertions.assertTrue(readings.size() >= 1);

        boolean found = false;
        for (TelemetryReading telemetryReading : readings) {
            if (telemetryReading.telemetryReadingId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyTelemetryReading_WhenIdExists() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, LocalDateTime.now(), new BigDecimal("42.123456"),
            new BigDecimal("0.95"), false, "Baseline reading", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        LocalDateTime readingTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        TelemetryReading updatedReading = new TelemetryReading(
            insertedId, vehicleSensorId, readingTimestamp, new BigDecimal("99.654321"),
            new BigDecimal("0.75"), true, "Spike detected", LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedReading);
        Assertions.assertTrue(updateResult);

        TelemetryReading found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.telemetryReadingId());
        Assertions.assertEquals(vehicleSensorId, found.vehicleSensorId());
        Assertions.assertEquals(readingTimestamp, found.readingTimestamp());
        Assertions.assertEquals(0, new BigDecimal("99.654321").compareTo(found.readingValue()));
        Assertions.assertEquals(0, new BigDecimal("0.75").compareTo(found.readingQualityScore()));
        Assertions.assertTrue(found.isAnomaly());
        Assertions.assertEquals("Spike detected", found.anomalyReason());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, LocalDateTime.now(), new BigDecimal("42.123456"),
            new BigDecimal("0.95"), false, "Baseline reading", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        TelemetryReading updatedReading = new TelemetryReading(
            insertedId, vehicleSensorId, LocalDateTime.now(), new BigDecimal("77.888888"),
            null, true, null, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedReading);
        Assertions.assertTrue(updateResult);

        TelemetryReading found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.telemetryReadingId());
        Assertions.assertEquals(vehicleSensorId, found.vehicleSensorId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.readingTimestamp());
        Assertions.assertEquals(0, new BigDecimal("77.888888").compareTo(found.readingValue()));
        Assertions.assertNull(found.readingQualityScore());
        Assertions.assertTrue(found.isAnomaly());
        Assertions.assertNull(found.anomalyReason());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();
        TelemetryReading nonExistent = new TelemetryReading(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.MIN, new BigDecimal("0.00"),
            new BigDecimal("0.85"), true, "Calibration drift", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveTelemetryReading_WhenIdExists() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        TelemetryReading testReading = new TelemetryReading(
            0L, vehicleSensorId, LocalDateTime.now(), new BigDecimal("10.000000"),
            new BigDecimal("0.90"), true, "Sensor malfunction", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testReading);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        TelemetryReading found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TelemetryReadingRepository repository = new TelemetryReadingRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
