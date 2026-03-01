package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record DriverBehaviorEvent(
    long behaviorEventId,
    long tripId,
    long driverId,
    LocalDateTime eventTimestamp,
    String eventType,
    String severityLevel,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal speedKmh,
    BigDecimal accelerationG,
    Integer eventDurationSeconds,
    String eventDetails,
    LocalDateTime createdAt
    ) {
}
