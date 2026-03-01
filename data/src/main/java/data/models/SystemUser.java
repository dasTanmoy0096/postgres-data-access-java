package data.models;

import java.time.LocalDateTime;

public final record SystemUser(
    long userId,
    long organizationId,
    String username,
    String email,
    String passwordHash,
    String firstName,
    String lastName,
    String role,
    String contactPhone,
    boolean isActive,
    LocalDateTime lastLoginTimestamp,
    int failedLoginAttempts,
    LocalDateTime accountLockedUntil,
    LocalDateTime passwordLastChanged,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
