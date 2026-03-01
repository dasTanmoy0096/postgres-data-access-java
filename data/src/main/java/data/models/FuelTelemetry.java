package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record FuelTelemetry(
    long fuelTelemetryId,
    long vehicleId,
    LocalDateTime telemetryTimestamp,
    BigDecimal fuelLevelLiters,
    BigDecimal fuelLevelPercent,
    BigDecimal fuelRateLitersPerHour,
    BigDecimal instantaneousFuelEconomyKmpl,
    BigDecimal averageFuelEconomyKmpl,
    BigDecimal distanceToEmptyKm,
    LocalDateTime createdAt
    ) {
}
