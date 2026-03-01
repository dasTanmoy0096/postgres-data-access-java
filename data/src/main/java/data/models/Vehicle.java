package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record Vehicle(
    long vehicleId,
    long fleetId,
    long vehicleModelId,
    String vehicleIdentificationNumber,
    String licensePlate,
    String registrationNumber,
    String registrationCountry,
    LocalDate registrationExpiryDate,
    LocalDate purchaseDate,
    BigDecimal purchasePrice,
    BigDecimal currentOdometerKm,
    BigDecimal currentEngineHours,
    BigDecimal fuelTankCapacityLiters,
    BigDecimal batteryCapacityKwh,
    String color,
    String status,
    boolean isActive,
    LocalDate decommissionDate,
    String decommissionReason,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
