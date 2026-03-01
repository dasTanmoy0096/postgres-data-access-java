package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.TripWaypoint;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class TripWaypointRepositoryTests {
    private final long tripId;

    public TripWaypointRepositoryTests(TestDataFixture testDataFixture) {
        tripId = testDataFixture.getTripId();
    }

    @Test
    public final void findById_ShouldReturnTripWaypoint_WhenIdExists() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        LocalDateTime waypointTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, waypointTimestamp, 2,
            new BigDecimal("34.05223400"), new BigDecimal("-118.24368500"),
            new BigDecimal("72.30"), new BigDecimal("270.00"), new BigDecimal("25000.75"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        TripWaypoint found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.waypointId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(2, found.waypointSequence());
        Assertions.assertEquals(0, new BigDecimal("34.05223400").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368500").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("72.30").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("270.00").compareTo(found.headingDegrees()));
        Assertions.assertEquals(0, new BigDecimal("25000.75").compareTo(found.odometerKm()));
        Assertions.assertEquals(waypointTimestamp, found.waypointTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();
        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, LocalDateTime.now(), 10,
            new BigDecimal("48.85661000"), new BigDecimal("2.35222000"),
            null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        TripWaypoint found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.waypointId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(10, found.waypointSequence());
        Assertions.assertEquals(0, new BigDecimal("48.85661000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("2.35222000").compareTo(found.longitude()));
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.headingDegrees());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.waypointTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        TripWaypoint found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, LocalDateTime.now(), 3,
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("60.00"), new BigDecimal("200.00"), new BigDecimal("16000.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        ArrayList<TripWaypoint> waypoints = repository.findAll();

        Assertions.assertTrue(waypoints.size() >= 1);

        boolean found = false;
        for (TripWaypoint tripWaypoint : waypoints) {
            if (tripWaypoint.waypointId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyTripWaypoint_WhenIdExists() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, LocalDateTime.now(), 4,
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("55.50"), new BigDecimal("180.25"), new BigDecimal("15000.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        LocalDateTime updatedTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        TripWaypoint updatedWaypoint = new TripWaypoint(
            insertedId, tripId, updatedTimestamp, 5,
            new BigDecimal("34.05223400"), new BigDecimal("-118.24368500"),
            new BigDecimal("72.30"), new BigDecimal("270.00"), new BigDecimal("15100.75"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedWaypoint);
        Assertions.assertTrue(updateResult);

        TripWaypoint found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.waypointId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(5, found.waypointSequence());
        Assertions.assertEquals(0, new BigDecimal("34.05223400").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368500").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("72.30").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("270.00").compareTo(found.headingDegrees()));
        Assertions.assertEquals(0, new BigDecimal("15100.75").compareTo(found.odometerKm()));
        Assertions.assertEquals(updatedTimestamp, found.waypointTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, LocalDateTime.now(), 4,
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("55.50"), new BigDecimal("180.25"), new BigDecimal("15000.50"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        TripWaypoint updatedWaypoint = new TripWaypoint(
            insertedId, tripId, LocalDateTime.now(), 7,
            new BigDecimal("34.05223400"), new BigDecimal("-118.24368500"),
            null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedWaypoint);
        Assertions.assertTrue(updateResult);

        TripWaypoint found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.waypointId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(7, found.waypointSequence());
        Assertions.assertEquals(0, new BigDecimal("34.05223400").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368500").compareTo(found.longitude()));
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.headingDegrees());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.waypointTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();
        TripWaypoint nonExistent = new TripWaypoint(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.MIN, 0,
            new BigDecimal("0.00"), new BigDecimal("0.00"),
            new BigDecimal("35.00"), new BigDecimal("90.00"), new BigDecimal("1000.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveTripWaypoint_WhenIdExists() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        TripWaypoint testWaypoint = new TripWaypoint(
            0L, tripId, LocalDateTime.now(), 6,
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("48.00"), new BigDecimal("150.00"), new BigDecimal("17500.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testWaypoint);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        TripWaypoint found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TripWaypointRepository repository = new TripWaypointRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
