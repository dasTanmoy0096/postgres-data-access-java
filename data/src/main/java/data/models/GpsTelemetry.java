package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record GpsTelemetry(
    long gpsTelemetryId,
    long vehicleId,
    LocalDateTime gpsTimestamp,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal altitudeMeters,
    BigDecimal speedKmh,
    BigDecimal headingDegrees,
    BigDecimal gpsAccuracyMeters,
    Integer satelliteCount,
    BigDecimal odometerKm,
    LocalDateTime createdAt
    ) {
}
