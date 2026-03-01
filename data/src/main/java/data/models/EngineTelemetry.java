package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record EngineTelemetry(
    long engineTelemetryId,
    long vehicleId,
    LocalDateTime telemetryTimestamp,
    Integer engineRpm,
    BigDecimal engineLoadPercent,
    BigDecimal coolantTemperatureCelsius,
    BigDecimal oilPressureKpa,
    BigDecimal oilTemperatureCelsius,
    BigDecimal intakeAirTemperatureCelsius,
    BigDecimal throttlePositionPercent,
    BigDecimal fuelPressureKpa,
    BigDecimal engineRuntimeHours,
    LocalDateTime createdAt
    ) {
}
