package data.services;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.DriverVehicleAssignment;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class DriverVehicleAssignmentRepositoryTests {
    private final long driverId;
    private final long vehicleId;

    public DriverVehicleAssignmentRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnDriverVehicleAssignment_WhenIdExists() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        LocalDateTime startTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        LocalDateTime endTimestamp = LocalDateTime.of(2025, 6, 15, 17, 0, 0);
        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, startTimestamp, endTimestamp, true, "Primary assignment", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        DriverVehicleAssignment found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.assignmentId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertTrue(found.isPrimaryDriver());
        Assertions.assertEquals(endTimestamp, found.assignmentEndTimestamp());
        Assertions.assertEquals("Primary assignment", found.notes());
        Assertions.assertEquals(startTimestamp, found.assignmentStartTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, LocalDateTime.now(), null, true, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        DriverVehicleAssignment found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.assignmentId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertTrue(found.isPrimaryDriver());
        Assertions.assertNull(found.assignmentEndTimestamp());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.assignmentStartTimestamp());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        DriverVehicleAssignment found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, LocalDateTime.now(), LocalDateTime.of(2025, 6, 15, 17, 0, 0), false, "Fleet rotation assignment", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        ArrayList<DriverVehicleAssignment> assignments = repository.findAll();

        Assertions.assertTrue(assignments.size() >= 1);

        boolean found = false;
        for (DriverVehicleAssignment assignment : assignments) {
            if (assignment.assignmentId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyDriverVehicleAssignment_WhenIdExists() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        LocalDateTime startTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, startTimestamp, LocalDateTime.of(2025, 6, 15, 17, 0, 0), true, "Initial assignment notes", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        LocalDateTime endTimestamp = LocalDateTime.of(2025, 6, 20, 17, 0, 0);
        DriverVehicleAssignment updatedAssignment = new DriverVehicleAssignment(
            insertedId, driverId, vehicleId, startTimestamp, endTimestamp, false,
            "Assignment ended", LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedAssignment);
        Assertions.assertTrue(updateResult);

        DriverVehicleAssignment found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.assignmentId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(startTimestamp, found.assignmentStartTimestamp());
        Assertions.assertFalse(found.isPrimaryDriver());
        Assertions.assertEquals(endTimestamp, found.assignmentEndTimestamp());
        Assertions.assertEquals("Assignment ended", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        LocalDateTime startTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, startTimestamp, LocalDateTime.of(2025, 6, 15, 17, 0, 0), true, "Initial assignment notes", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        DriverVehicleAssignment updatedAssignment = new DriverVehicleAssignment(
            insertedId, driverId, vehicleId, startTimestamp, null, false,
            null, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedAssignment);
        Assertions.assertTrue(updateResult);

        DriverVehicleAssignment found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.assignmentId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(startTimestamp, found.assignmentStartTimestamp());
        Assertions.assertFalse(found.isPrimaryDriver());
        Assertions.assertNull(found.assignmentEndTimestamp());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();
        DriverVehicleAssignment nonExistent = new DriverVehicleAssignment(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(), LocalDateTime.of(2025, 6, 15, 17, 0, 0), false, "Non-existent assignment",
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveDriverVehicleAssignment_WhenIdExists() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        DriverVehicleAssignment testAssignment = new DriverVehicleAssignment(
            0L, driverId, vehicleId, LocalDateTime.now(), LocalDateTime.of(2025, 6, 15, 17, 0, 0), true, "Temporary assignment", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAssignment);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        DriverVehicleAssignment found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverVehicleAssignmentRepository repository = new DriverVehicleAssignmentRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
