package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Alert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class AlertRepositoryTests {
    private final long driverId;
    private final long alertRuleId;
    private final long vehicleId;

    public AlertRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        alertRuleId = testDataFixture.getAlertRuleId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnAlert_WhenIdExists() throws SQLException {
        AlertRepository repository = new AlertRepository();

        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, driverId, LocalDateTime.now(),
            "critical", "Engine overheating", "Temperature exceeded 110C",
            new BigDecimal("34.05224000"), new BigDecimal("-118.24368000"), new BigDecimal("22000.50"),
            true, "admin@fleet.com", LocalDateTime.now(), "Engine serviced",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        Alert found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertId());
        Assertions.assertEquals(alertRuleId, found.alertRuleId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.alertTimestamp());
        Assertions.assertEquals("critical", found.severityLevel());
        Assertions.assertEquals("Engine overheating", found.alertMessage());
        Assertions.assertEquals("Temperature exceeded 110C", found.alertDetails());
        Assertions.assertEquals(0, new BigDecimal("34.05224000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("22000.50").compareTo(found.odometerKm()));
        Assertions.assertTrue(found.isAcknowledged());
        Assertions.assertEquals("admin@fleet.com", found.acknowledgedBy());
        Assertions.assertNotNull(found.acknowledgedAt());
        Assertions.assertEquals("Engine serviced", found.resolutionNotes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        AlertRepository repository = new AlertRepository();
        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, null, LocalDateTime.now(),
            "low", "Null test alert", null,
            null, null, null,
            false, null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        Alert found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertId());
        Assertions.assertEquals(alertRuleId, found.alertRuleId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.alertTimestamp());
        Assertions.assertEquals("low", found.severityLevel());
        Assertions.assertEquals("Null test alert", found.alertMessage());
        Assertions.assertNull(found.alertDetails());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertFalse(found.isAcknowledged());
        Assertions.assertNull(found.acknowledgedBy());
        Assertions.assertNull(found.acknowledgedAt());
        Assertions.assertNull(found.resolutionNotes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        AlertRepository repository = new AlertRepository();

        Alert found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        AlertRepository repository = new AlertRepository();

        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, driverId, LocalDateTime.now(),
            "low", "Minor speed warning", "Vehicle slightly over limit",
            new BigDecimal("41.88420000"), new BigDecimal("-87.63280000"), new BigDecimal("18500.00"),
            true, "admin@fleet.com", LocalDateTime.of(2025, 1, 15, 10, 30, 0), "Resolved by automated system",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        ArrayList<Alert> alerts = repository.findAll();

        Assertions.assertTrue(alerts.size() >= 1);

        boolean found = false;
        for (Alert alert : alerts) {
            if (alert.alertId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyAlert_WhenIdExists() throws SQLException {
        AlertRepository repository = new AlertRepository();

        LocalDateTime alertTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, driverId, alertTimestamp,
            "high", "Speed limit exceeded", "Vehicle exceeded speed limit on highway",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("15000.00"),
            false, "initial-admin@fleet.com", LocalDateTime.of(2025, 1, 10, 8, 0, 0), "Initial resolution notes",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        LocalDateTime acknowledgedTime = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Alert updatedAlert = new Alert(
            insertedId, alertRuleId, vehicleId, driverId, alertTimestamp,
            "high", "Speed limit exceeded", "Reviewed by dispatch",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("15000.00"),
            true, "dispatch@fleet.com", acknowledgedTime, "Driver warned",
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedAlert);
        Assertions.assertTrue(updateResult);

        Alert found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertId());
        Assertions.assertEquals(alertRuleId, found.alertRuleId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(alertTimestamp, found.alertTimestamp());
        Assertions.assertEquals("high", found.severityLevel());
        Assertions.assertEquals("Speed limit exceeded", found.alertMessage());
        Assertions.assertEquals("Reviewed by dispatch", found.alertDetails());
        Assertions.assertEquals(0, new BigDecimal("40.71278000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00594000").compareTo(found.longitude()));
        Assertions.assertEquals(0, new BigDecimal("15000.00").compareTo(found.odometerKm()));
        Assertions.assertTrue(found.isAcknowledged());
        Assertions.assertEquals("dispatch@fleet.com", found.acknowledgedBy());
        Assertions.assertNotNull(found.acknowledgedAt());
        Assertions.assertEquals("Driver warned", found.resolutionNotes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        AlertRepository repository = new AlertRepository();

        LocalDateTime alertTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, driverId, alertTimestamp,
            "high", "Speed limit exceeded", "Vehicle exceeded speed limit on highway",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("15000.00"),
            true, "initial-admin@fleet.com", LocalDateTime.of(2025, 1, 10, 8, 0, 0), "Initial resolution notes",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        Alert updatedAlert = new Alert(
            insertedId, alertRuleId, vehicleId, null, alertTimestamp,
            "low", "Null update alert", null,
            null, null, null,
            false, null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedAlert);
        Assertions.assertTrue(updateResult);

        Alert found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertId());
        Assertions.assertEquals(alertRuleId, found.alertRuleId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.alertTimestamp());
        Assertions.assertEquals("low", found.severityLevel());
        Assertions.assertEquals("Null update alert", found.alertMessage());
        Assertions.assertNull(found.alertDetails());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertFalse(found.isAcknowledged());
        Assertions.assertNull(found.acknowledgedBy());
        Assertions.assertNull(found.acknowledgedAt());
        Assertions.assertNull(found.resolutionNotes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AlertRepository repository = new AlertRepository();
        Alert nonExistent = new Alert(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            "low", "Nonexistent alert", "Details for non-existent alert",
            new BigDecimal("37.77490000"), new BigDecimal("-122.41940000"), new BigDecimal("5000.00"),
            true, "admin@fleet.com", LocalDateTime.of(2025, 1, 15, 10, 30, 0), "Resolved by automated system",
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveAlert_WhenIdExists() throws SQLException {
        AlertRepository repository = new AlertRepository();

        Alert testAlert = new Alert(
            0L, alertRuleId, vehicleId, driverId, LocalDateTime.now(),
            "low", "Minor alert", "Low priority alert details",
            new BigDecimal("42.36040000"), new BigDecimal("-71.05880000"), new BigDecimal("12000.00"),
            true, "admin@fleet.com", LocalDateTime.of(2025, 1, 15, 10, 30, 0), "Resolved by automated system",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAlert);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Alert found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AlertRepository repository = new AlertRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
