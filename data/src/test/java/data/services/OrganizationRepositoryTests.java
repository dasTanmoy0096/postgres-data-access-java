package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.models.Organization;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class OrganizationRepositoryTests {
    public OrganizationRepositoryTests() {
    }

    @Test
    public final void findById_ShouldReturnOrganization_WhenIdExists() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "Find Test Org", uniqueCode, "Healthcare", "GB", "Europe/London",
            "find@example.com", "555-0100", "123 Test St", "Suite 100",
            "London", "England", "SW1A 1AA",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        try {
            Organization found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.organizationId());
            Assertions.assertEquals("Find Test Org", found.organizationName());
            Assertions.assertEquals(uniqueCode, found.organizationCode());
            Assertions.assertEquals("Healthcare", found.industryType());
            Assertions.assertEquals("GB", found.countryCode());
            Assertions.assertEquals("Europe/London", found.timezone());
            Assertions.assertEquals("find@example.com", found.contactEmail());
            Assertions.assertEquals("555-0100", found.contactPhone());
            Assertions.assertEquals("123 Test St", found.addressLine1());
            Assertions.assertEquals("Suite 100", found.addressLine2());
            Assertions.assertEquals("London", found.city());
            Assertions.assertEquals("England", found.stateProvince());
            Assertions.assertEquals("SW1A 1AA", found.postalCode());
            Assertions.assertTrue(found.isActive());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "Null Test Org", uniqueCode, null, null, "UTC",
            null, null, null, null, null, null, null,
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        try {
            Organization found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.organizationId());
            Assertions.assertEquals("Null Test Org", found.organizationName());
            Assertions.assertEquals(uniqueCode, found.organizationCode());
            Assertions.assertNull(found.industryType());
            Assertions.assertNull(found.countryCode());
            Assertions.assertEquals("UTC", found.timezone());
            Assertions.assertNull(found.contactEmail());
            Assertions.assertNull(found.contactPhone());
            Assertions.assertNull(found.addressLine1());
            Assertions.assertNull(found.addressLine2());
            Assertions.assertNull(found.city());
            Assertions.assertNull(found.stateProvince());
            Assertions.assertNull(found.postalCode());
            Assertions.assertTrue(found.isActive());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();

        Organization found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "FindAll Test Org", uniqueCode, "Technology", "US", "UTC",
            "findall@example.com", "+1-555-0200", "200 FindAll Blvd", "Suite 201",
            "FindAllCity", "FindAllState", "40001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        try {
            ArrayList<Organization> organizations = repository.findAll();

            Assertions.assertTrue(organizations.size() >= 1);

            boolean found = false;
            for (Organization organization : organizations) {
                if (organization.organizationId() == insertedId) {
                    found = true;
                    break;
                }
            }
            Assertions.assertTrue(found);
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyOrganization_WhenIdExists() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "Original Name", uniqueCode, "Technology", "US", "UTC",
            "original@example.com", "+1-555-0100", "100 Original Ave", "Floor 1",
            "OriginalCity", "OriginalState", "10001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        try {
            Organization updatedOrganization = new Organization(
                insertedId, "Updated Name", uniqueCode, "Healthcare", "GB", "Europe/London",
                "updated@example.com", "555-9999", "456 New St", "Unit 2",
                "Manchester", "England", "M1 1AA",
                false, LocalDateTime.MIN, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedOrganization);
            Assertions.assertTrue(updateResult);

            Organization found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals("Updated Name", found.organizationName());
            Assertions.assertEquals(uniqueCode, found.organizationCode());
            Assertions.assertEquals("Healthcare", found.industryType());
            Assertions.assertEquals("GB", found.countryCode());
            Assertions.assertEquals("Europe/London", found.timezone());
            Assertions.assertEquals("updated@example.com", found.contactEmail());
            Assertions.assertEquals("555-9999", found.contactPhone());
            Assertions.assertEquals("456 New St", found.addressLine1());
            Assertions.assertEquals("Unit 2", found.addressLine2());
            Assertions.assertEquals("Manchester", found.city());
            Assertions.assertEquals("England", found.stateProvince());
            Assertions.assertEquals("M1 1AA", found.postalCode());
            Assertions.assertFalse(found.isActive());
            Assertions.assertEquals(insertedId, found.organizationId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "Original Name", uniqueCode, "Technology", "US", "UTC",
            "original@example.com", "+1-555-0100", "100 Original Ave", "Floor 1",
            "OriginalCity", "OriginalState", "10001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        try {
            Organization updatedOrganization = new Organization(
                insertedId, "Updated Name", uniqueCode, null, null, "Europe/London",
                null, null, null, null, null, null, null,
                false, LocalDateTime.MIN, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedOrganization);
            Assertions.assertTrue(updateResult);

            Organization found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals("Updated Name", found.organizationName());
            Assertions.assertEquals(uniqueCode, found.organizationCode());
            Assertions.assertNull(found.industryType());
            Assertions.assertNull(found.countryCode());
            Assertions.assertEquals("Europe/London", found.timezone());
            Assertions.assertNull(found.contactEmail());
            Assertions.assertNull(found.contactPhone());
            Assertions.assertNull(found.addressLine1());
            Assertions.assertNull(found.addressLine2());
            Assertions.assertNull(found.city());
            Assertions.assertNull(found.stateProvince());
            Assertions.assertNull(found.postalCode());
            Assertions.assertFalse(found.isActive());
            Assertions.assertEquals(insertedId, found.organizationId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization nonExistent = new Organization(
            Long.MAX_VALUE, "Non-Existent", uniqueCode, "Technology", "US", "UTC",
            "nonexist@example.com", "+1-555-0300", "300 Missing Rd", "Unit 301",
            "GhostCity", "GhostState", "50001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveOrganization_WhenIdExists() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueCode = "TEST_" + UUID.randomUUID().toString();
        Organization testOrganization = new Organization(
            0L, "Delete Test Org", uniqueCode, "Technology", "US", "UTC",
            "delete@example.com", "+1-555-0400", "400 Delete Dr", "Apt 401",
            "DeleteCity", "DeleteState", "60001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testOrganization);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Organization found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
