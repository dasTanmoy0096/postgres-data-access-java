package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record VehicleSensor(
    long vehicleSensorId,
    long vehicleId,
    long sensorTypeId,
    String sensorSerialNumber,
    String sensorManufacturer,
    String sensorModel,
    LocalDate installationDate,
    LocalDate calibrationDate,
    LocalDate nextCalibrationDate,
    BigDecimal samplingRateHz,
    boolean isActive,
    LocalDate deactivationDate,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
