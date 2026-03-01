package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.GeofenceEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class GeofenceEventRepositoryTests {
    private final long geofenceId;
    private final long vehicleId;

    public GeofenceEventRepositoryTests(TestDataFixture testDataFixture) {
        geofenceId = testDataFixture.getGeofenceId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnGeofenceEvent_WhenIdExists() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        LocalDateTime eventTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "exit", eventTimestamp,
            new BigDecimal("34.05300000"), new BigDecimal("-118.24400000"), new BigDecimal("60.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        GeofenceEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceEventId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(geofenceId, found.geofenceId());
        Assertions.assertEquals("exit", found.eventType());
        Assertions.assertEquals(0, new BigDecimal("34.05300000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24400000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("60.00").compareTo(found.speedKmh()));
        Assertions.assertEquals(eventTimestamp, found.eventTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "enter", LocalDateTime.now(),
            new BigDecimal("40.71300000"), new BigDecimal("-74.00600000"), null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        GeofenceEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceEventId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(geofenceId, found.geofenceId());
        Assertions.assertEquals("enter", found.eventType());
        Assertions.assertEquals(0, new BigDecimal("40.71300000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00600000").compareTo(found.longitude()));
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.eventTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        GeofenceEvent found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "enter", LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        ArrayList<GeofenceEvent> events = repository.findAll();

        Assertions.assertTrue(events.size() >= 1);

        boolean found = false;
        for (GeofenceEvent geoEvent : events) {
            if (geoEvent.geofenceEventId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyGeofenceEvent_WhenIdExists() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        LocalDateTime eventTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "enter", eventTimestamp,
            new BigDecimal("40.71300000"), new BigDecimal("-74.00600000"), new BigDecimal("35.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        GeofenceEvent updatedEvent = new GeofenceEvent(
            insertedId, vehicleId, geofenceId, "exit", eventTimestamp,
            new BigDecimal("40.71500000"), new BigDecimal("-74.00800000"), new BigDecimal("55.00"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEvent);
        Assertions.assertTrue(updateResult);

        GeofenceEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceEventId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(geofenceId, found.geofenceId());
        Assertions.assertEquals("exit", found.eventType());
        Assertions.assertEquals(0, new BigDecimal("40.71500000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00800000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("55.00").compareTo(found.speedKmh()));
        Assertions.assertEquals(eventTimestamp, found.eventTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        LocalDateTime eventTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "enter", eventTimestamp,
            new BigDecimal("40.71300000"), new BigDecimal("-74.00600000"), new BigDecimal("35.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        GeofenceEvent updatedEvent = new GeofenceEvent(
            insertedId, vehicleId, geofenceId, "exit", eventTimestamp,
            new BigDecimal("40.71500000"), new BigDecimal("-74.00800000"), null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEvent);
        Assertions.assertTrue(updateResult);

        GeofenceEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceEventId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(geofenceId, found.geofenceId());
        Assertions.assertEquals("exit", found.eventType());
        Assertions.assertEquals(0, new BigDecimal("40.71500000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00800000").compareTo(found.longitude()));
        Assertions.assertNull(found.speedKmh());
        Assertions.assertEquals(eventTimestamp, found.eventTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();
        GeofenceEvent nonExistent = new GeofenceEvent(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, "enter", LocalDateTime.now(),
            new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("25.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveGeofenceEvent_WhenIdExists() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        GeofenceEvent testEvent = new GeofenceEvent(
            0L, vehicleId, geofenceId, "enter", LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("45.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        GeofenceEvent found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GeofenceEventRepository repository = new GeofenceEventRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
