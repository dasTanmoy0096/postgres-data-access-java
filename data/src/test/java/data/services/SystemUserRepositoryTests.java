package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.SystemUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class SystemUserRepositoryTests {
    private final long organizationId;

    public SystemUserRepositoryTests(TestDataFixture testDataFixture) {
        organizationId = testDataFixture.getOrganizationId();
    }

    @Test
    public final void findById_ShouldReturnSystemUser_WhenIdExists() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_456",
            "Jane", "Smith", "OPERATOR", "555-0100",
            true, LocalDateTime.of(2025, 7, 20, 14, 30, 0), 0, LocalDateTime.of(2025, 8, 1, 0, 0, 0), LocalDateTime.of(2025, 7, 15, 9, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        SystemUser found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.userId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueUsername, found.username());
        Assertions.assertEquals(uniqueEmail, found.email());
        Assertions.assertEquals("hashed_password_456", found.passwordHash());
        Assertions.assertEquals("Jane", found.firstName());
        Assertions.assertEquals("Smith", found.lastName());
        Assertions.assertEquals("OPERATOR", found.role());
        Assertions.assertEquals("555-0100", found.contactPhone());
        Assertions.assertTrue(found.isActive());
        Assertions.assertEquals(LocalDateTime.of(2025, 7, 20, 14, 30, 0), found.lastLoginTimestamp());
        Assertions.assertEquals(0, found.failedLoginAttempts());
        Assertions.assertEquals(LocalDateTime.of(2025, 8, 1, 0, 0, 0), found.accountLockedUntil());
        Assertions.assertEquals(LocalDateTime.of(2025, 7, 15, 9, 0, 0), found.passwordLastChanged());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_null",
            "NullTest", "User", "VIEWER", null,
            true, null, 0, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        SystemUser found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.userId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(uniqueUsername, found.username());
        Assertions.assertEquals(uniqueEmail, found.email());
        Assertions.assertEquals("hashed_password_null", found.passwordHash());
        Assertions.assertEquals("NullTest", found.firstName());
        Assertions.assertEquals("User", found.lastName());
        Assertions.assertEquals("VIEWER", found.role());
        Assertions.assertNull(found.contactPhone());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNull(found.lastLoginTimestamp());
        Assertions.assertEquals(0, found.failedLoginAttempts());
        Assertions.assertNull(found.accountLockedUntil());
        Assertions.assertNull(found.passwordLastChanged());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();

        SystemUser found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_789",
            "Bob", "Jones", "VIEWER", "555-0003",
            true, LocalDateTime.of(2025, 3, 10, 14, 0, 0), 0, LocalDateTime.of(2025, 3, 5, 0, 0, 0), LocalDateTime.of(2025, 3, 1, 9, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        ArrayList<SystemUser> systemUsers = repository.findAll();

        Assertions.assertTrue(systemUsers.size() >= 1);

        boolean found = false;
        for (SystemUser systemUser : systemUsers) {
            if (systemUser.userId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifySystemUser_WhenIdExists() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_original",
            "Original", "User", "VIEWER", "555-0300",
            true, LocalDateTime.of(2025, 8, 10, 16, 0, 0), 0, LocalDateTime.of(2025, 9, 1, 0, 0, 0), LocalDateTime.of(2025, 8, 5, 12, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        String updatedUsername = "updated_" + UUID.randomUUID().toString();
        String updatedEmail = updatedUsername + "@example.com";
        SystemUser updatedUser = new SystemUser(
            insertedId, organizationId, updatedUsername, updatedEmail, "hashed_password_updated",
            "Updated", "Person", "ADMIN", "555-9999",
            false, LocalDateTime.of(2025, 9, 15, 18, 0, 0), 3, LocalDateTime.of(2025, 10, 1, 0, 0, 0), LocalDateTime.of(2025, 9, 10, 14, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedUser);
        Assertions.assertTrue(updateResult);

        SystemUser found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(updatedUsername, found.username());
        Assertions.assertEquals(updatedEmail, found.email());
        Assertions.assertEquals("hashed_password_updated", found.passwordHash());
        Assertions.assertEquals("Updated", found.firstName());
        Assertions.assertEquals("Person", found.lastName());
        Assertions.assertEquals("ADMIN", found.role());
        Assertions.assertEquals("555-9999", found.contactPhone());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(3, found.failedLoginAttempts());
        Assertions.assertEquals(insertedId, found.userId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals(LocalDateTime.of(2025, 9, 15, 18, 0, 0), found.lastLoginTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2025, 10, 1, 0, 0, 0), found.accountLockedUntil());
        Assertions.assertEquals(LocalDateTime.of(2025, 9, 10, 14, 0, 0), found.passwordLastChanged());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_original",
            "Original", "User", "VIEWER", "555-0300",
            true, LocalDateTime.of(2025, 8, 10, 16, 0, 0), 0, LocalDateTime.of(2025, 9, 1, 0, 0, 0), LocalDateTime.of(2025, 8, 5, 12, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        String updatedUsername = "updated_" + UUID.randomUUID().toString();
        String updatedEmail = updatedUsername + "@example.com";
        SystemUser updatedUser = new SystemUser(
            insertedId, organizationId, updatedUsername, updatedEmail, "hashed_password_updated_null",
            "NullUpdated", "NullPerson", "OPERATOR", null,
            false, null, 5, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedUser);
        Assertions.assertTrue(updateResult);

        SystemUser found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(updatedUsername, found.username());
        Assertions.assertEquals(updatedEmail, found.email());
        Assertions.assertEquals("hashed_password_updated_null", found.passwordHash());
        Assertions.assertEquals("NullUpdated", found.firstName());
        Assertions.assertEquals("NullPerson", found.lastName());
        Assertions.assertEquals("OPERATOR", found.role());
        Assertions.assertNull(found.contactPhone());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNull(found.lastLoginTimestamp());
        Assertions.assertEquals(5, found.failedLoginAttempts());
        Assertions.assertNull(found.accountLockedUntil());
        Assertions.assertNull(found.passwordLastChanged());
        Assertions.assertEquals(insertedId, found.userId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser nonExistent = new SystemUser(
            Long.MAX_VALUE, Long.MAX_VALUE, uniqueUsername, uniqueEmail,
            "hashed_password", "Non", "Existent", "VIEWER", "555-0004",
            true, LocalDateTime.of(2025, 1, 20, 16, 45, 0), 0, LocalDateTime.of(2025, 2, 1, 0, 0, 0), LocalDateTime.of(2025, 1, 10, 12, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveSystemUser_WhenIdExists() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        String uniqueEmail = uniqueUsername + "@example.com";
        SystemUser testUser = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueEmail, "hashed_password_del",
            "Delete", "Test", "VIEWER", "555-0005",
            true, LocalDateTime.of(2025, 5, 5, 11, 15, 0), 0, LocalDateTime.of(2025, 5, 10, 0, 0, 0), LocalDateTime.of(2025, 5, 1, 7, 30, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testUser);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        SystemUser found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
