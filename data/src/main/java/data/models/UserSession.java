package data.models;

import java.time.LocalDateTime;

public final record UserSession(
    long sessionId,
    long userId,
    String sessionToken,
    LocalDateTime loginTimestamp,
    LocalDateTime logoutTimestamp,
    String ipAddress,
    String userAgent,
    boolean isActive,
    LocalDateTime createdAt
    ) {
}
