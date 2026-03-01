package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record MaintenanceRecord(
    long maintenanceRecordId,
    long vehicleId,
    long maintenanceTypeId,
    LocalDate scheduledDate,
    LocalDate completedDate,
    BigDecimal odometerAtServiceKm,
    BigDecimal engineHoursAtService,
    String serviceProviderName,
    String serviceProviderContact,
    BigDecimal laborCost,
    BigDecimal partsCost,
    BigDecimal totalCost,
    String serviceDescription,
    String partsReplaced,
    BigDecimal nextServiceDueKm,
    LocalDate nextServiceDueDate,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
