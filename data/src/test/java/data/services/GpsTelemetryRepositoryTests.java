package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.GpsTelemetry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class GpsTelemetryRepositoryTests {
    private final long vehicleId;

    public GpsTelemetryRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnGpsTelemetry_WhenIdExists() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        LocalDateTime gpsTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, gpsTimestamp,
            new BigDecimal("34.05224000"), new BigDecimal("-118.24368000"), new BigDecimal("71.00"),
            new BigDecimal("88.50"), new BigDecimal("270.00"), new BigDecimal("2.00"), 15, new BigDecimal("25000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        GpsTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.gpsTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(gpsTimestamp, found.gpsTimestamp());
        Assertions.assertEquals(0, new BigDecimal("34.05224000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("71.00").compareTo(found.altitudeMeters()));
        Assertions.assertEquals(0, new BigDecimal("88.50").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("270.00").compareTo(found.headingDegrees()));
        Assertions.assertEquals(0, new BigDecimal("2.00").compareTo(found.gpsAccuracyMeters()));
        TestStaticUtilities.assertEquals(15, found.satelliteCount());
        Assertions.assertEquals(0, new BigDecimal("25000.00").compareTo(found.odometerKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();
        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("48.85661000"), new BigDecimal("2.35222000"), null,
            null, null, null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        GpsTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.gpsTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.gpsTimestamp());
        Assertions.assertEquals(0, new BigDecimal("48.85661000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("2.35222000").compareTo(found.longitude()));
        Assertions.assertNull(found.altitudeMeters());
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.headingDegrees());
        Assertions.assertNull(found.gpsAccuracyMeters());
        Assertions.assertNull(found.satelliteCount());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        GpsTelemetry found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("51.50735000"), new BigDecimal("-0.12776000"), new BigDecimal("25.00"),
            new BigDecimal("45.00"), new BigDecimal("90.00"), new BigDecimal("4.00"), 10, new BigDecimal("12000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        ArrayList<GpsTelemetry> gpsRecords = repository.findAll();

        Assertions.assertTrue(gpsRecords.size() >= 1);

        boolean found = false;
        for (GpsTelemetry gpsTelemetry : gpsRecords) {
            if (gpsTelemetry.gpsTelemetryId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyGpsTelemetry_WhenIdExists() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        LocalDateTime gpsTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, gpsTimestamp,
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("10.00"),
            new BigDecimal("55.00"), new BigDecimal("180.00"), new BigDecimal("3.50"), 12, new BigDecimal("15000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        GpsTelemetry updatedGps = new GpsTelemetry(
            insertedId, vehicleId, gpsTimestamp,
            new BigDecimal("40.71300000"), new BigDecimal("-74.00600000"), new BigDecimal("15.00"),
            new BigDecimal("65.00"), new BigDecimal("190.00"), new BigDecimal("2.50"), 14, new BigDecimal("15005.00"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedGps);
        Assertions.assertTrue(updateResult);

        GpsTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.gpsTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(gpsTimestamp, found.gpsTimestamp());
        Assertions.assertEquals(0, new BigDecimal("40.71300000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00600000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("15.00").compareTo(found.altitudeMeters()));
        Assertions.assertEquals(0, new BigDecimal("65.00").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("190.00").compareTo(found.headingDegrees()));
        Assertions.assertEquals(0, new BigDecimal("2.50").compareTo(found.gpsAccuracyMeters()));
        TestStaticUtilities.assertEquals(14, found.satelliteCount());
        Assertions.assertEquals(0, new BigDecimal("15005.00").compareTo(found.odometerKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        LocalDateTime gpsTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, gpsTimestamp,
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("10.00"),
            new BigDecimal("55.00"), new BigDecimal("180.00"), new BigDecimal("3.50"), 12, new BigDecimal("15000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        GpsTelemetry updatedGps = new GpsTelemetry(
            insertedId, vehicleId, gpsTimestamp,
            new BigDecimal("51.50735000"), new BigDecimal("-0.12776000"), null,
            null, null, null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedGps);
        Assertions.assertTrue(updateResult);

        GpsTelemetry found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.gpsTelemetryId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(gpsTimestamp, found.gpsTimestamp());
        Assertions.assertEquals(0, new BigDecimal("51.50735000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-0.12776000").compareTo(found.longitude()));
        Assertions.assertNull(found.altitudeMeters());
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.headingDegrees());
        Assertions.assertNull(found.gpsAccuracyMeters());
        Assertions.assertNull(found.satelliteCount());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();
        GpsTelemetry nonExistent = new GpsTelemetry(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            new BigDecimal("0.00000000"), new BigDecimal("0.00000000"), new BigDecimal("5.00"),
            new BigDecimal("30.00"), new BigDecimal("45.00"), new BigDecimal("5.00"), 8, new BigDecimal("5000.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveGpsTelemetry_WhenIdExists() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        GpsTelemetry testGps = new GpsTelemetry(
            0L, vehicleId, LocalDateTime.now(),
            new BigDecimal("51.50735000"), new BigDecimal("-0.12776000"), new BigDecimal("30.00"),
            new BigDecimal("50.00"), new BigDecimal("120.00"), new BigDecimal("3.00"), 11, new BigDecimal("18000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGps);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        GpsTelemetry found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GpsTelemetryRepository repository = new GpsTelemetryRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
