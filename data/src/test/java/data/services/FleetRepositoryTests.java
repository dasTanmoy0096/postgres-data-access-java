package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Fleet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class FleetRepositoryTests {
    private final long organizationId;

    public FleetRepositoryTests(TestDataFixture testDataFixture) {
        organizationId = testDataFixture.getOrganizationId();
    }

    @Test
    public final void findById_ShouldReturnFleet_WhenIdExists() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "Find Test Fleet", uniqueFleetCode, "Logistics",
            "A test fleet", "John Manager", "john@example.com", "555-0100",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        Fleet found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fleetId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Find Test Fleet", found.fleetName());
        Assertions.assertEquals(uniqueFleetCode, found.fleetCode());
        Assertions.assertEquals("Logistics", found.fleetType());
        Assertions.assertEquals("A test fleet", found.description());
        Assertions.assertEquals("John Manager", found.managerName());
        Assertions.assertEquals("john@example.com", found.managerEmail());
        Assertions.assertEquals("555-0100", found.managerPhone());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "Null Test Fleet", uniqueFleetCode, null, null,
            null, null, null,
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        Fleet found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fleetId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Null Test Fleet", found.fleetName());
        Assertions.assertEquals(uniqueFleetCode, found.fleetCode());
        Assertions.assertNull(found.fleetType());
        Assertions.assertNull(found.description());
        Assertions.assertNull(found.managerName());
        Assertions.assertNull(found.managerEmail());
        Assertions.assertNull(found.managerPhone());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        FleetRepository repository = new FleetRepository();

        Fleet found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "FindAll Test Fleet", uniqueFleetCode, "Transport", "Test fleet for FindAll",
            "FindAll Manager", "findall@example.com", "+1-555-0300",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        ArrayList<Fleet> fleets = repository.findAll();

        Assertions.assertTrue(fleets.size() >= 1);

        boolean found = false;
        for (Fleet fleet : fleets) {
            if (fleet.fleetId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyFleet_WhenIdExists() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "Original Fleet", uniqueFleetCode, "Delivery", "Original description",
            "Original Manager", "original@example.com", "+1-555-0200",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        Fleet updatedFleet = new Fleet(
            insertedId, organizationId, "Updated Fleet", uniqueFleetCode, "Logistics",
            "Updated description", "Jane Manager", "jane@example.com", "555-9999",
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedFleet);
        Assertions.assertTrue(updateResult);

        Fleet found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals("Updated Fleet", found.fleetName());
        Assertions.assertEquals(uniqueFleetCode, found.fleetCode());
        Assertions.assertEquals("Logistics", found.fleetType());
        Assertions.assertEquals("Updated description", found.description());
        Assertions.assertEquals("Jane Manager", found.managerName());
        Assertions.assertEquals("jane@example.com", found.managerEmail());
        Assertions.assertEquals("555-9999", found.managerPhone());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(insertedId, found.fleetId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "Original Fleet", uniqueFleetCode, "Delivery", "Original description",
            "Original Manager", "original@example.com", "+1-555-0200",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        Fleet updatedFleet = new Fleet(
            insertedId, organizationId, "Updated Fleet", uniqueFleetCode, null,
            null, null, null, null,
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedFleet);
        Assertions.assertTrue(updateResult);

        Fleet found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals("Updated Fleet", found.fleetName());
        Assertions.assertEquals(uniqueFleetCode, found.fleetCode());
        Assertions.assertNull(found.fleetType());
        Assertions.assertNull(found.description());
        Assertions.assertNull(found.managerName());
        Assertions.assertNull(found.managerEmail());
        Assertions.assertNull(found.managerPhone());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(insertedId, found.fleetId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet nonExistent = new Fleet(
            Long.MAX_VALUE, Long.MAX_VALUE, "Non-Existent", uniqueFleetCode, "Logistics", "Non-existent fleet",
            "Ghost Manager", "ghost@example.com", "+1-555-0400",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveFleet_WhenIdExists() throws SQLException {
        FleetRepository repository = new FleetRepository();
        String uniqueFleetCode = "TEST_" + UUID.randomUUID().toString();
        Fleet testFleet = new Fleet(
            0L, organizationId, "Delete Test Fleet", uniqueFleetCode, "Delivery", "Fleet to be deleted",
            "Delete Manager", "delete@example.com", "+1-555-0500",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testFleet);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Fleet found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FleetRepository repository = new FleetRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
