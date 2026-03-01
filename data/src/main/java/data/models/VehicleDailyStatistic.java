package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record VehicleDailyStatistic(
    long statisticId,
    long vehicleId,
    LocalDate statisticDate,
    int totalTrips,
    BigDecimal totalDistanceKm,
    int totalDurationMinutes,
    int totalIdleTimeMinutes,
    BigDecimal totalFuelConsumedLiters,
    BigDecimal totalEnergyConsumedKwh,
    BigDecimal averageSpeedKmh,
    BigDecimal maxSpeedKmh,
    BigDecimal averageFuelEconomyKmpl,
    BigDecimal engineRuntimeHours,
    int alertCount,
    int dtcCount,
    LocalDateTime createdAt
    ) {
}
