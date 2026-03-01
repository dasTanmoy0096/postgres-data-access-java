package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record FuelTransaction(
    long fuelTransactionId,
    long vehicleId,
    Long driverId,
    LocalDateTime transactionTimestamp,
    String fuelType,
    BigDecimal quantityLiters,
    BigDecimal pricePerLiter,
    BigDecimal totalCost,
    BigDecimal odometerKm,
    boolean isFullTank,
    String fuelStationName,
    String fuelStationLocation,
    BigDecimal latitude,
    BigDecimal longitude,
    String paymentMethod,
    String receiptNumber,
    String notes,
    LocalDateTime createdAt
    ) {
}
