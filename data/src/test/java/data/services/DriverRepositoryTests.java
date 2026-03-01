package data.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Driver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class DriverRepositoryTests {
    private final long organizationId;

    public DriverRepositoryTests(TestDataFixture testDataFixture) {
        organizationId = testDataFixture.getOrganizationId();
    }

    @Test
    public final void findById_ShouldReturnDriver_WhenIdExists() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "Jane", "Smith",
            LocalDate.of(1990, 5, 15), "LIC-002", "Class A", "US",
            LocalDate.of(2028, 12, 31), "555-0200", "jane@example.com",
            "123 Main St", "Apt 4B", "New York",
            "NY", "10001", LocalDate.of(2020, 1, 15), LocalDate.of(2026, 8, 31),
            true, "Experienced driver", LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        Driver found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.driverId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueDriverCode, found.driverCode());
        Assertions.assertEquals("Jane", found.firstName());
        Assertions.assertEquals("Smith", found.lastName());
        Assertions.assertEquals(LocalDate.of(1990, 5, 15), found.dateOfBirth());
        Assertions.assertEquals("LIC-002", found.licenseNumber());
        Assertions.assertEquals("Class A", found.licenseClass());
        Assertions.assertEquals("US", found.licenseIssuingCountry());
        Assertions.assertEquals(LocalDate.of(2028, 12, 31), found.licenseExpiryDate());
        Assertions.assertEquals("555-0200", found.contactPhone());
        Assertions.assertEquals("jane@example.com", found.contactEmail());
        Assertions.assertEquals("123 Main St", found.addressLine1());
        Assertions.assertEquals("Apt 4B", found.addressLine2());
        Assertions.assertEquals("New York", found.city());
        Assertions.assertEquals("NY", found.stateProvince());
        Assertions.assertEquals("10001", found.postalCode());
        Assertions.assertEquals(LocalDate.of(2020, 1, 15), found.hireDate());
        Assertions.assertEquals(LocalDate.of(2026, 8, 31), found.terminationDate());
        Assertions.assertTrue(found.isActive());
        Assertions.assertEquals("Experienced driver", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "NullTest", "Driver",
            null, "LIC-NULL-001", null, null, null,
            null, null, null, null, null,
            null, null, null, null,
            true, null, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        Driver found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.driverId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueDriverCode, found.driverCode());
        Assertions.assertEquals("NullTest", found.firstName());
        Assertions.assertEquals("Driver", found.lastName());
        Assertions.assertNull(found.dateOfBirth());
        Assertions.assertEquals("LIC-NULL-001", found.licenseNumber());
        Assertions.assertNull(found.licenseClass());
        Assertions.assertNull(found.licenseIssuingCountry());
        Assertions.assertNull(found.licenseExpiryDate());
        Assertions.assertNull(found.contactPhone());
        Assertions.assertNull(found.contactEmail());
        Assertions.assertNull(found.addressLine1());
        Assertions.assertNull(found.addressLine2());
        Assertions.assertNull(found.city());
        Assertions.assertNull(found.stateProvince());
        Assertions.assertNull(found.postalCode());
        Assertions.assertNull(found.hireDate());
        Assertions.assertNull(found.terminationDate());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        DriverRepository repository = new DriverRepository();

        Driver found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "Bob", "Jones",
            LocalDate.of(1988, 7, 10), "LIC-003", "Class C", "US", LocalDate.of(2027, 12, 31),
            "+1-555-0200", "findall@example.com", "200 FindAll St", "Unit 2", "FindAllCity",
            "FindAllState", "40001", LocalDate.of(2019, 6, 15), LocalDate.of(2026, 9, 30),
            true, "FindAll test driver", LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        ArrayList<Driver> drivers = repository.findAll();

        Assertions.assertTrue(drivers.size() >= 1);

        boolean found = false;
        for (Driver driver : drivers) {
            if (driver.driverId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyDriver_WhenIdExists() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "Original", "Name",
            LocalDate.of(1980, 6, 15), "LIC-004", "Class C", "US", LocalDate.of(2027, 12, 31),
            "+1-555-0500", "original@example.com", "789 Original Ave", "Suite 100", "OriginalCity",
            "OriginalState", "70001", LocalDate.of(2018, 3, 15), LocalDate.of(2025, 12, 31),
            true, "Original notes", LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        Driver updatedDriver = new Driver(
            insertedId, organizationId, uniqueDriverCode, "Updated", "Person",
            LocalDate.of(1985, 3, 20), "LIC-004-UPD", "Class B", "GB",
            LocalDate.of(2030, 6, 30), "555-9999", "updated@example.com",
            "456 New St", "Floor 2", "London",
            "England", "SW1A 1AA", LocalDate.of(2019, 6, 1),
            LocalDate.of(2026, 1, 31),
            false, "Updated notes", LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedDriver);
        Assertions.assertTrue(updateResult);

        Driver found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.driverId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueDriverCode, found.driverCode());
        Assertions.assertEquals("Updated", found.firstName());
        Assertions.assertEquals("Person", found.lastName());
        Assertions.assertEquals(LocalDate.of(1985, 3, 20), found.dateOfBirth());
        Assertions.assertEquals("LIC-004-UPD", found.licenseNumber());
        Assertions.assertEquals("Class B", found.licenseClass());
        Assertions.assertEquals("GB", found.licenseIssuingCountry());
        Assertions.assertEquals(LocalDate.of(2030, 6, 30), found.licenseExpiryDate());
        Assertions.assertEquals("555-9999", found.contactPhone());
        Assertions.assertEquals("updated@example.com", found.contactEmail());
        Assertions.assertEquals("456 New St", found.addressLine1());
        Assertions.assertEquals("Floor 2", found.addressLine2());
        Assertions.assertEquals("London", found.city());
        Assertions.assertEquals("England", found.stateProvince());
        Assertions.assertEquals("SW1A 1AA", found.postalCode());
        Assertions.assertEquals(LocalDate.of(2019, 6, 1), found.hireDate());
        Assertions.assertEquals(LocalDate.of(2026, 1, 31), found.terminationDate());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals("Updated notes", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "Original", "Name",
            LocalDate.of(1980, 6, 15), "LIC-004", "Class C", "US", LocalDate.of(2027, 12, 31),
            "+1-555-0500", "original@example.com", "789 Original Ave", "Suite 100", "OriginalCity",
            "OriginalState", "70001", LocalDate.of(2018, 3, 15), LocalDate.of(2025, 12, 31),
            true, "Original notes", LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        Driver updatedDriver = new Driver(
            insertedId, organizationId, uniqueDriverCode, "Updated", "Person",
            null, "LIC-004-UPD", null, null,
            null, null, null,
            null, null, null,
            null, null, null,
            null,
            false, null, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedDriver);
        Assertions.assertTrue(updateResult);

        Driver found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.driverId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueDriverCode, found.driverCode());
        Assertions.assertEquals("Updated", found.firstName());
        Assertions.assertEquals("Person", found.lastName());
        Assertions.assertNull(found.dateOfBirth());
        Assertions.assertEquals("LIC-004-UPD", found.licenseNumber());
        Assertions.assertNull(found.licenseClass());
        Assertions.assertNull(found.licenseIssuingCountry());
        Assertions.assertNull(found.licenseExpiryDate());
        Assertions.assertNull(found.contactPhone());
        Assertions.assertNull(found.contactEmail());
        Assertions.assertNull(found.addressLine1());
        Assertions.assertNull(found.addressLine2());
        Assertions.assertNull(found.city());
        Assertions.assertNull(found.stateProvince());
        Assertions.assertNull(found.postalCode());
        Assertions.assertNull(found.hireDate());
        Assertions.assertNull(found.terminationDate());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver nonExistent = new Driver(
            Long.MAX_VALUE, Long.MAX_VALUE, uniqueDriverCode, "Non", "Existent",
            LocalDate.of(1992, 11, 5), "LIC-999", "Class A", "GB", LocalDate.of(2030, 3, 31),
            "+1-555-0300", "nonexist@example.com", "300 Ghost Ln", "Suite 3", "GhostCity",
            "GhostState", "50001", LocalDate.of(2022, 9, 1), LocalDate.of(2026, 11, 30),
            true, "Non-existent driver", LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveDriver_WhenIdExists() throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueDriverCode = "TEST_" + UUID.randomUUID().toString();
        Driver testDriver = new Driver(
            0L, organizationId, uniqueDriverCode, "Delete", "Test",
            LocalDate.of(1995, 1, 25), "LIC-005", "Class C", "US", LocalDate.of(2028, 6, 30),
            "+1-555-0400", "delete@example.com", "400 Delete Ave", "Rm 4", "DeleteCity",
            "DeleteState", "60001", LocalDate.of(2020, 12, 1), LocalDate.of(2026, 7, 15),
            true, "Delete test driver", LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testDriver);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Driver found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverRepository repository = new DriverRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
