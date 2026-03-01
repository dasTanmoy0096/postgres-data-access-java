package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record ChargingSession(
    long chargingSessionId,
    long vehicleId,
    Long driverId,
    LocalDateTime sessionStartTimestamp,
    LocalDateTime sessionEndTimestamp,
    String chargingStationName,
    String chargingStationLocation,
    BigDecimal latitude,
    BigDecimal longitude,
    String chargerType,
    BigDecimal startChargePercent,
    BigDecimal endChargePercent,
    BigDecimal energyDeliveredKwh,
    BigDecimal chargingRateKw,
    BigDecimal costPerKwh,
    BigDecimal totalCost,
    Integer sessionDurationMinutes,
    String paymentMethod,
    String receiptNumber,
    String notes,
    LocalDateTime createdAt
    ) {
}
