package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.DiagnosticTroubleCode;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class DiagnosticTroubleCodeRepositoryTests {
    private final long vehicleId;

    public DiagnosticTroubleCodeRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnDiagnosticTroubleCode_WhenIdExists() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        LocalDateTime occurrenceTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        LocalDateTime clearedTimestamp = LocalDateTime.of(2025, 2, 10, 14, 30, 0);
        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0420", "Catalyst System Efficiency Below Threshold", "critical",
            occurrenceTimestamp, clearedTimestamp, true, new BigDecimal("75000.50"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        DiagnosticTroubleCode found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.dtcId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals("P0420", found.dtcCode());
        Assertions.assertEquals("Catalyst System Efficiency Below Threshold", found.dtcDescription());
        Assertions.assertEquals("critical", found.dtcSeverity());
        Assertions.assertEquals(occurrenceTimestamp, found.occurrenceTimestamp());
        Assertions.assertTrue(found.isActive());
        Assertions.assertEquals(clearedTimestamp, found.clearedTimestamp());
        Assertions.assertEquals(0, new BigDecimal("75000.50").compareTo(found.odometerAtOccurrenceKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0442", null, null,
            LocalDateTime.now(), null, true, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        DiagnosticTroubleCode found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.dtcId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals("P0442", found.dtcCode());
        Assertions.assertNull(found.dtcDescription());
        Assertions.assertNull(found.dtcSeverity());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNull(found.clearedTimestamp());
        Assertions.assertNull(found.odometerAtOccurrenceKm());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.occurrenceTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        DiagnosticTroubleCode found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0301", "Cylinder 1 Misfire", "warning",
            LocalDateTime.now(), LocalDateTime.of(2025, 1, 16, 8, 0, 0), false, new BigDecimal("45000.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        ArrayList<DiagnosticTroubleCode> dtcs = repository.findAll();

        Assertions.assertTrue(dtcs.size() >= 1);

        boolean found = false;
        for (DiagnosticTroubleCode dtc : dtcs) {
            if (dtc.dtcId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyDiagnosticTroubleCode_WhenIdExists() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        LocalDateTime occurrenceTime = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0301", "Cylinder 1 Misfire", "warning",
            occurrenceTime, LocalDateTime.of(2025, 3, 10, 12, 0, 0), true, new BigDecimal("50000.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        LocalDateTime clearedTime = LocalDateTime.of(2025, 3, 15, 14, 30, 0);
        DiagnosticTroubleCode updatedDtc = new DiagnosticTroubleCode(
            insertedId, vehicleId, "P0301", "Cylinder 1 Misfire - Resolved", "info",
            occurrenceTime, clearedTime, false, new BigDecimal("50500.00"), LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedDtc);
        Assertions.assertTrue(updateResult);

        DiagnosticTroubleCode found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.dtcId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals("P0301", found.dtcCode());
        Assertions.assertEquals("Cylinder 1 Misfire - Resolved", found.dtcDescription());
        Assertions.assertEquals("info", found.dtcSeverity());
        Assertions.assertEquals(occurrenceTime, found.occurrenceTimestamp());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(clearedTime, found.clearedTimestamp());
        Assertions.assertEquals(0, new BigDecimal("50500.00").compareTo(found.odometerAtOccurrenceKm()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        LocalDateTime occurrenceTime = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0420", "Catalyst System Efficiency Below Threshold", "critical",
            occurrenceTime, LocalDateTime.of(2025, 4, 10, 10, 0, 0), true, new BigDecimal("60000.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        DiagnosticTroubleCode updatedDtc = new DiagnosticTroubleCode(
            insertedId, vehicleId, "P0421", null, null,
            occurrenceTime, null, false, null, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedDtc);
        Assertions.assertTrue(updateResult);

        DiagnosticTroubleCode found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.dtcId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals("P0421", found.dtcCode());
        Assertions.assertNull(found.dtcDescription());
        Assertions.assertNull(found.dtcSeverity());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNull(found.clearedTimestamp());
        Assertions.assertNull(found.odometerAtOccurrenceKm());
        Assertions.assertEquals(occurrenceTime, found.occurrenceTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();
        DiagnosticTroubleCode nonExistent = new DiagnosticTroubleCode(
            Long.MAX_VALUE, Long.MAX_VALUE, "P0000", "Unknown Code", "info",
            LocalDateTime.now(), LocalDateTime.of(2025, 1, 16, 8, 0, 0), false, new BigDecimal("10000.00"), LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveDiagnosticTroubleCode_WhenIdExists() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        DiagnosticTroubleCode testDtc = new DiagnosticTroubleCode(
            0L, vehicleId, "P0301", "Cylinder 1 Misfire", "warning",
            LocalDateTime.now(), LocalDateTime.of(2025, 1, 16, 8, 0, 0), false, new BigDecimal("48000.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDtc);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        DiagnosticTroubleCode found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DiagnosticTroubleCodeRepository repository = new DiagnosticTroubleCodeRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
