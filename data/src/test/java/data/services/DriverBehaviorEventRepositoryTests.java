package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.DriverBehaviorEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class DriverBehaviorEventRepositoryTests {
    private final long driverId;
    private final long tripId;

    public DriverBehaviorEventRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        tripId = testDataFixture.getTripId();
    }

    @Test
    public final void findById_ShouldReturnDriverBehaviorEvent_WhenIdExists() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "rapid_acceleration", "high",
            new BigDecimal("34.05223400"), new BigDecimal("-118.24368500"),
            new BigDecimal("80.00"), new BigDecimal("1.200"),
            5, "Exceeded threshold", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        DriverBehaviorEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.behaviorEventId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.eventTimestamp());
        Assertions.assertEquals("rapid_acceleration", found.eventType());
        Assertions.assertEquals("high", found.severityLevel());
        Assertions.assertEquals(0, new BigDecimal("34.05223400").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368500").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("80.00").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("1.200").compareTo(found.accelerationG()));
        TestStaticUtilities.assertEquals(5, found.eventDurationSeconds());
        Assertions.assertEquals("Exceeded threshold", found.eventDetails());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "hard_braking", "medium",
            null, null, null, null,
            null, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        DriverBehaviorEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.behaviorEventId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.eventTimestamp());
        Assertions.assertEquals("hard_braking", found.eventType());
        Assertions.assertEquals("medium", found.severityLevel());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.accelerationG());
        Assertions.assertNull(found.eventDurationSeconds());
        Assertions.assertNull(found.eventDetails());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "speeding", "low",
            new BigDecimal("42.36040000"), new BigDecimal("-71.05880000"),
            new BigDecimal("75.00"), new BigDecimal("0.300"),
            2, "Minor speeding", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        ArrayList<DriverBehaviorEvent> events = repository.findAll();

        Assertions.assertTrue(events.size() >= 1);

        boolean found = false;
        for (DriverBehaviorEvent evt : events) {
            if (evt.behaviorEventId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyDriverBehaviorEvent_WhenIdExists() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "hard_braking", "low",
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("55.00"), new BigDecimal("0.500"),
            2, "Initial observation", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        DriverBehaviorEvent updatedEvent = new DriverBehaviorEvent(
            insertedId, tripId, driverId, LocalDateTime.now(), "hard_braking", "critical",
            new BigDecimal("40.71500000"), new BigDecimal("-74.00600000"),
            new BigDecimal("90.00"), new BigDecimal("1.500"),
            8, "Emergency braking event", LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEvent);
        Assertions.assertTrue(updateResult);

        DriverBehaviorEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.behaviorEventId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.eventTimestamp());
        Assertions.assertEquals("hard_braking", found.eventType());
        Assertions.assertEquals("critical", found.severityLevel());
        Assertions.assertEquals(0, new BigDecimal("40.71500000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00600000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("90.00").compareTo(found.speedKmh()));
        Assertions.assertEquals(0, new BigDecimal("1.500").compareTo(found.accelerationG()));
        TestStaticUtilities.assertEquals(8, found.eventDurationSeconds());
        Assertions.assertEquals("Emergency braking event", found.eventDetails());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "hard_braking", "low",
            new BigDecimal("40.71427800"), new BigDecimal("-74.00597200"),
            new BigDecimal("55.00"), new BigDecimal("0.500"),
            2, "Initial observation", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        DriverBehaviorEvent updatedEvent = new DriverBehaviorEvent(
            insertedId, tripId, driverId, LocalDateTime.now(), "rapid_acceleration", "high",
            null, null, null, null,
            null, null, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedEvent);
        Assertions.assertTrue(updateResult);

        DriverBehaviorEvent found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.behaviorEventId());
        Assertions.assertEquals(tripId, found.tripId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.eventTimestamp());
        Assertions.assertEquals("rapid_acceleration", found.eventType());
        Assertions.assertEquals("high", found.severityLevel());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.speedKmh());
        Assertions.assertNull(found.accelerationG());
        Assertions.assertNull(found.eventDurationSeconds());
        Assertions.assertNull(found.eventDetails());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();
        DriverBehaviorEvent nonExistent = new DriverBehaviorEvent(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.MIN,
            "speeding", "low", new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("60.00"), new BigDecimal("0.200"),
            1, "Test event", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveDriverBehaviorEvent_WhenIdExists() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        DriverBehaviorEvent testEvent = new DriverBehaviorEvent(
            0L, tripId, driverId, LocalDateTime.now(), "swerving", "medium",
            new BigDecimal("33.44840000"), new BigDecimal("-112.07400000"),
            new BigDecimal("45.00"), new BigDecimal("0.600"),
            4, "Lane departure", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testEvent);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        DriverBehaviorEvent found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverBehaviorEventRepository repository = new DriverBehaviorEventRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
