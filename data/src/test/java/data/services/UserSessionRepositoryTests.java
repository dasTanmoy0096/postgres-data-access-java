package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.UserSession;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class UserSessionRepositoryTests {
    private final long userId;

    public UserSessionRepositoryTests(TestDataFixture testDataFixture) {
        userId = testDataFixture.getSystemUserId();
    }

    @Test
    public final void findById_ShouldReturnUserSession_WhenIdExists() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        LocalDateTime logoutTimestamp = LocalDateTime.of(2026, 1, 15, 17, 45, 0);
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            logoutTimestamp, "192.168.1.1", "TestBrowser/1.0",
            true, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        UserSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.sessionId());
        Assertions.assertEquals(userId, found.userId());
        Assertions.assertEquals(uniqueToken, found.sessionToken());
        Assertions.assertEquals(LocalDateTime.of(2026, 1, 15, 10, 30, 0), found.loginTimestamp());
        Assertions.assertEquals(logoutTimestamp, found.logoutTimestamp());
        Assertions.assertEquals("192.168.1.1", found.ipAddress());
        Assertions.assertEquals("TestBrowser/1.0", found.userAgent());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            null, null, null,
            true, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        UserSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.sessionId());
        Assertions.assertEquals(userId, found.userId());
        Assertions.assertEquals(uniqueToken, found.sessionToken());
        Assertions.assertEquals(LocalDateTime.of(2026, 1, 15, 10, 30, 0), found.loginTimestamp());
        Assertions.assertNull(found.logoutTimestamp());
        Assertions.assertNull(found.ipAddress());
        Assertions.assertNull(found.userAgent());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();

        UserSession found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            LocalDateTime.of(2026, 1, 15, 17, 45, 0), "192.168.1.1", "TestBrowser/1.0",
            false, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        ArrayList<UserSession> userSessions = repository.findAll();

        Assertions.assertTrue(userSessions.size() >= 1);

        boolean found = false;
        for (UserSession userSession : userSessions) {
            if (userSession.sessionId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyUserSession_WhenIdExists() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            LocalDateTime.of(2026, 1, 15, 16, 0, 0), "192.168.1.1", "TestBrowser/1.0",
            true, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        UserSession updatedSession = new UserSession(
            insertedId, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            LocalDateTime.of(2026, 1, 15, 18, 0, 0), "10.0.0.1", "UpdatedBrowser/2.0",
            false, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSession);
        Assertions.assertTrue(updateResult);

        UserSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(uniqueToken, found.sessionToken());
        Assertions.assertEquals(LocalDateTime.of(2026, 1, 15, 10, 30, 0), found.loginTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 1, 15, 18, 0, 0), found.logoutTimestamp());
        Assertions.assertEquals("10.0.0.1", found.ipAddress());
        Assertions.assertEquals("UpdatedBrowser/2.0", found.userAgent());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(insertedId, found.sessionId());
        Assertions.assertEquals(userId, found.userId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            LocalDateTime.of(2026, 1, 15, 16, 0, 0), "192.168.1.1", "TestBrowser/1.0",
            true, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        UserSession updatedSession = new UserSession(
            insertedId, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            null, null, null,
            false, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSession);
        Assertions.assertTrue(updateResult);

        UserSession found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(uniqueToken, found.sessionToken());
        Assertions.assertEquals(LocalDateTime.of(2026, 1, 15, 10, 30, 0), found.loginTimestamp());
        Assertions.assertNull(found.logoutTimestamp());
        Assertions.assertNull(found.ipAddress());
        Assertions.assertNull(found.userAgent());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(insertedId, found.sessionId());
        Assertions.assertEquals(userId, found.userId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession nonExistent = new UserSession(
            Long.MAX_VALUE, Long.MAX_VALUE, uniqueToken, LocalDateTime.of(2026, 1, 1, 0, 0, 0),
            LocalDateTime.of(2026, 1, 1, 8, 0, 0), "10.0.0.50", "TestAgent/3.0",
            false, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveUserSession_WhenIdExists() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();
        String uniqueToken = UUID.randomUUID().toString();
        UserSession testSession = new UserSession(
            0L, userId, uniqueToken, LocalDateTime.of(2026, 1, 15, 10, 30, 0),
            LocalDateTime.of(2026, 1, 15, 16, 0, 0), "192.168.1.1", "TestBrowser/1.0",
            false, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSession);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        UserSession found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        UserSessionRepository repository = new UserSessionRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
