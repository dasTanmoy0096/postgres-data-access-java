package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record Alert(
    long alertId,
    long alertRuleId,
    long vehicleId,
    Long driverId,
    LocalDateTime alertTimestamp,
    String severityLevel,
    String alertMessage,
    String alertDetails,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal odometerKm,
    boolean isAcknowledged,
    String acknowledgedBy,
    LocalDateTime acknowledgedAt,
    String resolutionNotes,
    LocalDateTime createdAt
    ) {
}
