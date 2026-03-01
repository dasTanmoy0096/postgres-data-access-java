package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record Trip(
    long tripId,
    long vehicleId,
    Long driverId,
    LocalDateTime tripStartTimestamp,
    LocalDateTime tripEndTimestamp,
    BigDecimal startLatitude,
    BigDecimal startLongitude,
    BigDecimal endLatitude,
    BigDecimal endLongitude,
    BigDecimal startOdometerKm,
    BigDecimal endOdometerKm,
    BigDecimal totalDistanceKm,
    Integer totalDurationMinutes,
    BigDecimal averageSpeedKmh,
    BigDecimal maxSpeedKmh,
    Integer idleTimeMinutes,
    BigDecimal fuelConsumedLiters,
    BigDecimal energyConsumedKwh,
    String tripPurpose,
    String tripStatus,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
