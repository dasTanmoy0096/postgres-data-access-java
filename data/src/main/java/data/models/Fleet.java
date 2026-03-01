package data.models;

import java.time.LocalDateTime;

public final record Fleet(
    long fleetId,
    long organizationId,
    String fleetName,
    String fleetCode,
    String fleetType,
    String description,
    String managerName,
    String managerEmail,
    String managerPhone,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
