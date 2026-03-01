package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record BatteryTelemetry(
    long batteryTelemetryId,
    long vehicleId,
    LocalDateTime telemetryTimestamp,
    BigDecimal batteryChargePercent,
    BigDecimal batteryVoltageVolts,
    BigDecimal batteryCurrentAmps,
    BigDecimal batteryTemperatureCelsius,
    BigDecimal batteryHealthPercent,
    BigDecimal rangeRemainingKm,
    String chargingStatus,
    Integer estimatedTimeToFullChargeMinutes,
    LocalDateTime createdAt
    ) {
}
