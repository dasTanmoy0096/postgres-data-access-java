package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record VehicleModel(
    long vehicleModelId,
    long vehicleMakeId,
    String modelName,
    int modelYear,
    String vehicleType,
    String fuelType,
    BigDecimal engineCapacityLiters,
    String transmissionType,
    String drivetrain,
    Integer seatingCapacity,
    BigDecimal cargoCapacityCubicMeters,
    BigDecimal grossVehicleWeightKg,
    LocalDateTime createdAt
    ) {
}
