package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.AuditLog;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class AuditLogRepositoryTests {
    private final long userId;

    public AuditLogRepositoryTests(TestDataFixture testDataFixture) {
        userId = testDataFixture.getSystemUserId();
    }

    @Test
    public final void findById_ShouldReturnAuditLog_WhenIdExists() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, userId, "CREATE", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            "Organization", 1L, "Created new organization",
            "{\"org\": \"None\"}", "{\"name\": \"Test\"}", "192.168.1.1", "TestBrowser/1.0",
            "success", "No issues", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        try {
            AuditLog found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.auditLogId());
            TestStaticUtilities.assertEquals(userId, found.userId());
            Assertions.assertEquals("CREATE", found.actionType());
            Assertions.assertEquals(LocalDateTime.of(2026, 2, 1, 14, 0, 0), found.actionTimestamp());
            Assertions.assertEquals("Organization", found.entityType());
            TestStaticUtilities.assertEquals(1L, found.entityId());
            Assertions.assertEquals("Created new organization", found.actionDescription());
            Assertions.assertEquals("{\"org\": \"None\"}", found.oldValues());
            Assertions.assertEquals("{\"name\": \"Test\"}", found.newValues());
            Assertions.assertEquals("192.168.1.1", found.ipAddress());
            Assertions.assertEquals("TestBrowser/1.0", found.userAgent());
            Assertions.assertEquals("success", found.status());
            Assertions.assertEquals("No issues", found.errorMessage());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, null, "LOGIN", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            null, null, null, null, null, null, null,
            "success", null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        try {
            AuditLog found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.auditLogId());
            Assertions.assertNull(found.userId());
            Assertions.assertEquals("LOGIN", found.actionType());
            Assertions.assertEquals(LocalDateTime.of(2026, 2, 1, 14, 0, 0), found.actionTimestamp());
            Assertions.assertNull(found.entityType());
            Assertions.assertNull(found.entityId());
            Assertions.assertNull(found.actionDescription());
            Assertions.assertNull(found.oldValues());
            Assertions.assertNull(found.newValues());
            Assertions.assertNull(found.ipAddress());
            Assertions.assertNull(found.userAgent());
            Assertions.assertEquals("success", found.status());
            Assertions.assertNull(found.errorMessage());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();

        AuditLog found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, userId, "LOGIN", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            "SystemUser", 1L, "User session started", "{\"session\": \"inactive\"}", "{\"session\": \"active\"}", "10.0.0.50", "TestAgent/2.0",
            "success", "No errors encountered", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        try {
            ArrayList<AuditLog> auditLogs = repository.findAll();

            Assertions.assertTrue(auditLogs.size() >= 1);

            boolean found = false;
            for (AuditLog auditLog : auditLogs) {
                if (auditLog.auditLogId() == insertedId) {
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
    public final void update_ShouldModifyAuditLog_WhenIdExists() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, userId, "LOGIN", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            "SystemUser", 1L, "User authenticated", "{\"session\": \"started\"}", "{\"session\": \"ended\"}", "172.16.0.1", "TestClient/1.0",
            "success", "No issues", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        try {
            AuditLog updatedAuditLog = new AuditLog(
                insertedId, userId, "UPDATE", LocalDateTime.of(2026, 2, 1, 15, 0, 0),
                "Fleet", 2L, "Updated fleet details",
                "{\"name\": \"Old\"}", "{\"name\": \"New\"}", "10.0.0.1", "UpdatedBrowser/2.0",
                "completed", "No errors", LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedAuditLog);
            Assertions.assertTrue(updateResult);

            AuditLog found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals("UPDATE", found.actionType());
            Assertions.assertEquals(LocalDateTime.of(2026, 2, 1, 15, 0, 0), found.actionTimestamp());
            Assertions.assertEquals("Fleet", found.entityType());
            TestStaticUtilities.assertEquals(2L, found.entityId());
            Assertions.assertEquals("Updated fleet details", found.actionDescription());
            Assertions.assertEquals("{\"name\": \"Old\"}", found.oldValues());
            Assertions.assertEquals("{\"name\": \"New\"}", found.newValues());
            Assertions.assertEquals("10.0.0.1", found.ipAddress());
            Assertions.assertEquals("UpdatedBrowser/2.0", found.userAgent());
            Assertions.assertEquals("completed", found.status());
            Assertions.assertEquals("No errors", found.errorMessage());
            Assertions.assertEquals(insertedId, found.auditLogId());
            TestStaticUtilities.assertEquals(userId, found.userId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, userId, "LOGIN", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            "SystemUser", 1L, "User authenticated", "{\"session\": \"started\"}", "{\"session\": \"ended\"}", "172.16.0.1", "TestClient/1.0",
            "success", "No issues", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        try {
            AuditLog updatedAuditLog = new AuditLog(
                insertedId, null, "DELETE", LocalDateTime.of(2026, 2, 1, 16, 0, 0),
                null, null, null, null, null, null, null,
                "failed", null, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedAuditLog);
            Assertions.assertTrue(updateResult);

            AuditLog found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.auditLogId());
            Assertions.assertNull(found.userId());
            Assertions.assertEquals("DELETE", found.actionType());
            Assertions.assertEquals(LocalDateTime.of(2026, 2, 1, 16, 0, 0), found.actionTimestamp());
            Assertions.assertNull(found.entityType());
            Assertions.assertNull(found.entityId());
            Assertions.assertNull(found.actionDescription());
            Assertions.assertNull(found.oldValues());
            Assertions.assertNull(found.newValues());
            Assertions.assertNull(found.ipAddress());
            Assertions.assertNull(found.userAgent());
            Assertions.assertEquals("failed", found.status());
            Assertions.assertNull(found.errorMessage());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog nonExistent = new AuditLog(
            Long.MAX_VALUE, userId, "UPDATE", LocalDateTime.of(2026, 1, 1, 0, 0, 0),
            "Fleet", 999L, "Attempted fleet update", "{\"name\": \"OldFleet\"}", "{\"name\": \"NewFleet\"}", "10.0.0.1", "TestBrowser/1.0",
            "success", "No errors encountered", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveAuditLog_WhenIdExists() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();
        AuditLog testAuditLog = new AuditLog(
            0L, userId, "LOGIN", LocalDateTime.of(2026, 2, 1, 14, 0, 0),
            "SystemUser", 1L, "User login recorded", "{\"status\": \"offline\"}", "{\"status\": \"online\"}", "192.168.0.1", "DeleteTestAgent/1.0",
            "success", "No errors encountered", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testAuditLog);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        AuditLog found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AuditLogRepository repository = new AuditLogRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
