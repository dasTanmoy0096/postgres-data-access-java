package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record FleetDailyStatistic(
    long statisticId,
    long fleetId,
    LocalDate statisticDate,
    int activeVehicleCount,
    int totalTrips,
    BigDecimal totalDistanceKm,
    BigDecimal totalDurationHours,
    BigDecimal totalFuelConsumedLiters,
    BigDecimal totalEnergyConsumedKwh,
    BigDecimal averageFleetUtilizationPercent,
    BigDecimal averageFuelEconomyKmpl,
    BigDecimal totalMaintenanceCost,
    BigDecimal totalFuelCost,
    int totalAlertCount,
    LocalDateTime createdAt
    ) {
}
