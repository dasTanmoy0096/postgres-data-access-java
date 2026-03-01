package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.ChargingSession;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class ChargingSessionRepositoryTests {
    private final long driverId;
    private final long vehicleId;

    public ChargingSessionRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnChargingSession_WhenIdExists() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        LocalDateTime sessionStartTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, driverId, sessionStartTimestamp,
            LocalDateTime.of(2025, 6, 15, 16, 30, 0), "Airport Charger", "456 Airport Rd",
            new BigDecimal("34.05224000"), new BigDecimal("-118.24368000"), "DC Fast",
            new BigDecimal("15.00"), new BigDecimal("90.00"), new BigDecimal("55.00"), new BigDecimal("50.00"),
            new BigDecimal("0.20"), new BigDecimal("11.00"), 90, "Fleet Card",
            "RCP-001", "Fast charge session",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        ChargingSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.chargingSessionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(sessionStartTimestamp, found.sessionStartTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2025, 6, 15, 16, 30, 0), found.sessionEndTimestamp());
        Assertions.assertEquals("Airport Charger", found.chargingStationName());
        Assertions.assertEquals("456 Airport Rd", found.chargingStationLocation());
        Assertions.assertEquals(0, new BigDecimal("34.05224000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368000").compareTo(found.longitude()));
        Assertions.assertEquals("DC Fast", found.chargerType());
        Assertions.assertEquals(0, new BigDecimal("15.00").compareTo(found.startChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("90.00").compareTo(found.endChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("55.00").compareTo(found.energyDeliveredKwh()));
        Assertions.assertEquals(0, new BigDecimal("50.00").compareTo(found.chargingRateKw()));
        Assertions.assertEquals(0, new BigDecimal("0.20").compareTo(found.costPerKwh()));
        Assertions.assertEquals(0, new BigDecimal("11.00").compareTo(found.totalCost()));
        TestStaticUtilities.assertEquals(90, found.sessionDurationMinutes());
        Assertions.assertEquals("Fleet Card", found.paymentMethod());
        Assertions.assertEquals("RCP-001", found.receiptNumber());
        Assertions.assertEquals("Fast charge session", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, null, LocalDateTime.now(),
            null, null, null,
            null, null, null,
            null, null, null, null,
            null, null, null, null,
            null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        ChargingSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.chargingSessionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNull(found.sessionEndTimestamp());
        Assertions.assertNull(found.chargingStationName());
        Assertions.assertNull(found.chargingStationLocation());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.chargerType());
        Assertions.assertNull(found.startChargePercent());
        Assertions.assertNull(found.endChargePercent());
        Assertions.assertNull(found.energyDeliveredKwh());
        Assertions.assertNull(found.chargingRateKw());
        Assertions.assertNull(found.costPerKwh());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.sessionDurationMinutes());
        Assertions.assertNull(found.paymentMethod());
        Assertions.assertNull(found.receiptNumber());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.sessionStartTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        ChargingSession found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, driverId, LocalDateTime.now(),
            LocalDateTime.of(2025, 1, 15, 12, 0, 0), "Mall Charger", "789 Mall Blvd",
            new BigDecimal("41.88220000"), new BigDecimal("-87.62740000"), "Level 1",
            new BigDecimal("30.00"), new BigDecimal("70.00"), new BigDecimal("30.00"), new BigDecimal("3.50"),
            new BigDecimal("0.12"), new BigDecimal("3.60"), 180, "Cash",
            "RCP-003", "Routine charge",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        ArrayList<ChargingSession> sessions = repository.findAll();

        Assertions.assertTrue(sessions.size() >= 1);

        boolean found = false;
        for (ChargingSession session : sessions) {
            if (session.chargingSessionId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyChargingSession_WhenIdExists() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        LocalDateTime sessionStart = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, driverId, sessionStart,
            sessionStart.plusHours(1), "Downtown Charger", "123 Main St",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), "Level 2",
            new BigDecimal("20.00"), new BigDecimal("80.00"), new BigDecimal("45.00"), new BigDecimal("7.20"),
            new BigDecimal("0.15"), new BigDecimal("6.75"), 120, "Credit Card",
            "RCP-INI-001", "Initial session",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        LocalDateTime sessionEnd = sessionStart.plusHours(2);
        ChargingSession updatedSession = new ChargingSession(
            insertedId, vehicleId, driverId, sessionStart,
            sessionEnd, "Downtown Charger", "123 Main St",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), "Level 2",
            new BigDecimal("20.00"), new BigDecimal("95.00"), new BigDecimal("56.00"), new BigDecimal("7.20"),
            new BigDecimal("0.15"), new BigDecimal("8.40"), 150, "Credit Card",
            "RCP-002", "Completed session",
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSession);
        Assertions.assertTrue(updateResult);

        ChargingSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.chargingSessionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(sessionStart, found.sessionStartTimestamp());
        Assertions.assertEquals(sessionEnd, found.sessionEndTimestamp());
        Assertions.assertEquals("Downtown Charger", found.chargingStationName());
        Assertions.assertEquals("123 Main St", found.chargingStationLocation());
        Assertions.assertEquals(0, new BigDecimal("40.71278000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00594000").compareTo(found.longitude()));
        Assertions.assertEquals("Level 2", found.chargerType());
        Assertions.assertEquals(0, new BigDecimal("20.00").compareTo(found.startChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("95.00").compareTo(found.endChargePercent()));
        Assertions.assertEquals(0, new BigDecimal("56.00").compareTo(found.energyDeliveredKwh()));
        Assertions.assertEquals(0, new BigDecimal("7.20").compareTo(found.chargingRateKw()));
        Assertions.assertEquals(0, new BigDecimal("0.15").compareTo(found.costPerKwh()));
        Assertions.assertEquals(0, new BigDecimal("8.40").compareTo(found.totalCost()));
        TestStaticUtilities.assertEquals(150, found.sessionDurationMinutes());
        Assertions.assertEquals("Credit Card", found.paymentMethod());
        Assertions.assertEquals("RCP-002", found.receiptNumber());
        Assertions.assertEquals("Completed session", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();
        LocalDateTime sessionStart = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, driverId, sessionStart,
            sessionStart.plusHours(1), "Downtown Charger", "123 Main St",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), "Level 2",
            new BigDecimal("20.00"), new BigDecimal("80.00"), new BigDecimal("45.00"), new BigDecimal("7.20"),
            new BigDecimal("0.15"), new BigDecimal("6.75"), 120, "Credit Card",
            "RCP-INI-001", "Initial session",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        LocalDateTime updatedSessionStart = LocalDateTime.of(2026, 4, 1, 10, 0, 0);
        ChargingSession updatedSession = new ChargingSession(
            insertedId, vehicleId, null, updatedSessionStart,
            null, null, null,
            null, null, null,
            null, null, null, null,
            null, null, null, null,
            null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSession);
        Assertions.assertTrue(updateResult);

        ChargingSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.chargingSessionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertEquals(updatedSessionStart, found.sessionStartTimestamp());
        Assertions.assertNull(found.sessionEndTimestamp());
        Assertions.assertNull(found.chargingStationName());
        Assertions.assertNull(found.chargingStationLocation());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.chargerType());
        Assertions.assertNull(found.startChargePercent());
        Assertions.assertNull(found.endChargePercent());
        Assertions.assertNull(found.energyDeliveredKwh());
        Assertions.assertNull(found.chargingRateKw());
        Assertions.assertNull(found.costPerKwh());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.sessionDurationMinutes());
        Assertions.assertNull(found.paymentMethod());
        Assertions.assertNull(found.receiptNumber());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();
        ChargingSession nonExistent = new ChargingSession(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            LocalDateTime.of(2025, 1, 15, 14, 0, 0), "Unknown Charger", "999 Nowhere St",
            new BigDecimal("39.95230000"), new BigDecimal("-75.16370000"), "Level 2",
            new BigDecimal("25.00"), new BigDecimal("85.00"), new BigDecimal("40.00"), new BigDecimal("6.00"),
            new BigDecimal("0.18"), new BigDecimal("7.20"), 100, "Fleet Card",
            "RCP-999", "Test session",
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveChargingSession_WhenIdExists() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        ChargingSession testSession = new ChargingSession(
            0L, vehicleId, driverId, LocalDateTime.now(),
            LocalDateTime.of(2025, 1, 15, 16, 0, 0), "Park Charger", "321 Park Ave",
            new BigDecimal("37.77490000"), new BigDecimal("-122.41940000"), "DC Fast",
            new BigDecimal("10.00"), new BigDecimal("90.00"), new BigDecimal("60.00"), new BigDecimal("50.00"),
            new BigDecimal("0.25"), new BigDecimal("15.00"), 60, "Credit Card",
            "RCP-004", "Quick charge",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        ChargingSession found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        ChargingSessionRepository repository = new ChargingSessionRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
