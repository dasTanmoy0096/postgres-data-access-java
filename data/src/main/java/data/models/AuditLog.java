package data.models;

import java.time.LocalDateTime;

public final record AuditLog(
    long auditLogId,
    Long userId,
    String actionType,
    LocalDateTime actionTimestamp,
    String entityType,
    Long entityId,
    String actionDescription,
    String oldValues,
    String newValues,
    String ipAddress,
    String userAgent,
    String status,
    String errorMessage,
    LocalDateTime createdAt
    ) {
}
