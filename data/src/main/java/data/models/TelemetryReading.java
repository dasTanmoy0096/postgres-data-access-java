package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record TelemetryReading(
    long telemetryReadingId,
    long vehicleSensorId,
    LocalDateTime readingTimestamp,
    BigDecimal readingValue,
    BigDecimal readingQualityScore,
    boolean isAnomaly,
    String anomalyReason,
    LocalDateTime createdAt
    ) {
}
