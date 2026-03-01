package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Trip;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class TripRepositoryTests {
    private final long driverId;
    private final long vehicleId;

    public TripRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnTrip_WhenIdExists() throws SQLException {
        TripRepository repository = new TripRepository();

        LocalDateTime tripStartTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        LocalDateTime tripEndTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Trip testTrip = new Trip(
            0L, vehicleId, driverId, tripStartTimestamp, tripEndTimestamp,
            new BigDecimal("34.05224000"), new BigDecimal("-118.24368000"), new BigDecimal("34.06220000"), new BigDecimal("-118.23010000"),
            new BigDecimal("25000.00"), new BigDecimal("25032.80"), new BigDecimal("32.80"), 45, new BigDecimal("55.50"), new BigDecimal("90.00"),
            5, new BigDecimal("8.50"), new BigDecimal("15.30"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        Trip found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.tripId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(tripStartTimestamp, found.tripStartTimestamp());
        Assertions.assertEquals(tripEndTimestamp, found.tripEndTimestamp());
        Assertions.assertEquals(0, new BigDecimal("34.05224000").compareTo(found.startLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368000").compareTo(found.startLongitude()));
        Assertions.assertEquals(0, new BigDecimal("34.06220000").compareTo(found.endLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.23010000").compareTo(found.endLongitude()));
        Assertions.assertEquals(0, new BigDecimal("25000.00").compareTo(found.startOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("25032.80").compareTo(found.endOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("32.80").compareTo(found.totalDistanceKm()));
        TestStaticUtilities.assertEquals(45, found.totalDurationMinutes());
        Assertions.assertEquals(0, new BigDecimal("55.50").compareTo(found.averageSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("90.00").compareTo(found.maxSpeedKmh()));
        TestStaticUtilities.assertEquals(5, found.idleTimeMinutes());
        Assertions.assertEquals(0, new BigDecimal("8.50").compareTo(found.fuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("15.30").compareTo(found.energyConsumedKwh()));
        Assertions.assertEquals("commute", found.tripPurpose());
        Assertions.assertEquals("in_progress", found.tripStatus());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        TripRepository repository = new TripRepository();
        Trip testTrip = new Trip(
            0L, vehicleId, null, LocalDateTime.now(), null,
            null, null, null, null,
            null, null, null, null, null, null,
            null, null, null, null, "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        Trip found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.tripId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNull(found.tripEndTimestamp());
        Assertions.assertNull(found.startLatitude());
        Assertions.assertNull(found.startLongitude());
        Assertions.assertNull(found.endLatitude());
        Assertions.assertNull(found.endLongitude());
        Assertions.assertNull(found.startOdometerKm());
        Assertions.assertNull(found.endOdometerKm());
        Assertions.assertNull(found.totalDistanceKm());
        Assertions.assertNull(found.totalDurationMinutes());
        Assertions.assertNull(found.averageSpeedKmh());
        Assertions.assertNull(found.maxSpeedKmh());
        Assertions.assertNull(found.idleTimeMinutes());
        Assertions.assertNull(found.fuelConsumedLiters());
        Assertions.assertNull(found.energyConsumedKwh());
        Assertions.assertNull(found.tripPurpose());
        Assertions.assertEquals("in_progress", found.tripStatus());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.tripStartTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        TripRepository repository = new TripRepository();

        Trip found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        TripRepository repository = new TripRepository();

        Trip testTrip = new Trip(
            0L, vehicleId, driverId, LocalDateTime.now(), LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("55.50"), new BigDecimal("90.00"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        ArrayList<Trip> trips = repository.findAll();

        Assertions.assertTrue(trips.size() >= 1);

        boolean found = false;
        for (Trip trip : trips) {
            if (trip.tripId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyTrip_WhenIdExists() throws SQLException {
        TripRepository repository = new TripRepository();

        LocalDateTime tripStart = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Trip testTrip = new Trip(
            0L, vehicleId, driverId, tripStart, tripStart,
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("55.50"), new BigDecimal("90.00"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        LocalDateTime tripEnd = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Trip updatedTrip = new Trip(
            insertedId, vehicleId, driverId, tripStart, tripEnd,
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("45.50"), new BigDecimal("80.00"),
            8, new BigDecimal("5.20"), new BigDecimal("10.80"), "commute", "completed",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedTrip);
        Assertions.assertTrue(updateResult);

        Trip found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.tripId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(tripStart, found.tripStartTimestamp());
        Assertions.assertEquals(tripEnd, found.tripEndTimestamp());
        Assertions.assertEquals(0, new BigDecimal("40.71278000").compareTo(found.startLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00594000").compareTo(found.startLongitude()));
        Assertions.assertEquals(0, new BigDecimal("40.75890000").compareTo(found.endLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-73.98513000").compareTo(found.endLongitude()));
        Assertions.assertEquals(0, new BigDecimal("15000.00").compareTo(found.startOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("15045.50").compareTo(found.endOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("45.50").compareTo(found.totalDistanceKm()));
        TestStaticUtilities.assertEquals(60, found.totalDurationMinutes());
        Assertions.assertEquals(0, new BigDecimal("45.50").compareTo(found.averageSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("80.00").compareTo(found.maxSpeedKmh()));
        TestStaticUtilities.assertEquals(8, found.idleTimeMinutes());
        Assertions.assertEquals(0, new BigDecimal("5.20").compareTo(found.fuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("10.80").compareTo(found.energyConsumedKwh()));
        Assertions.assertEquals("commute", found.tripPurpose());
        Assertions.assertEquals("completed", found.tripStatus());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        TripRepository repository = new TripRepository();

        LocalDateTime tripStart = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Trip testTrip = new Trip(
            0L, vehicleId, driverId, tripStart, tripStart,
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("55.50"), new BigDecimal("90.00"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        Trip updatedTrip = new Trip(
            insertedId, vehicleId, null, tripStart, null,
            null, null, null, null,
            null, null, null, null, null, null,
            null, null, null, null, "cancelled",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedTrip);
        Assertions.assertTrue(updateResult);

        Trip found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.tripId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNull(found.tripEndTimestamp());
        Assertions.assertNull(found.startLatitude());
        Assertions.assertNull(found.startLongitude());
        Assertions.assertNull(found.endLatitude());
        Assertions.assertNull(found.endLongitude());
        Assertions.assertNull(found.startOdometerKm());
        Assertions.assertNull(found.endOdometerKm());
        Assertions.assertNull(found.totalDistanceKm());
        Assertions.assertNull(found.totalDurationMinutes());
        Assertions.assertNull(found.averageSpeedKmh());
        Assertions.assertNull(found.maxSpeedKmh());
        Assertions.assertNull(found.idleTimeMinutes());
        Assertions.assertNull(found.fuelConsumedLiters());
        Assertions.assertNull(found.energyConsumedKwh());
        Assertions.assertNull(found.tripPurpose());
        Assertions.assertEquals("cancelled", found.tripStatus());
        Assertions.assertEquals(tripStart, found.tripStartTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TripRepository repository = new TripRepository();
        Trip nonExistent = new Trip(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(), LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("55.50"), new BigDecimal("90.00"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveTrip_WhenIdExists() throws SQLException {
        TripRepository repository = new TripRepository();

        Trip testTrip = new Trip(
            0L, vehicleId, driverId, LocalDateTime.now(), LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.75890000"), new BigDecimal("-73.98513000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 60, new BigDecimal("55.50"), new BigDecimal("90.00"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "commute", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTrip);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Trip found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        TripRepository repository = new TripRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
