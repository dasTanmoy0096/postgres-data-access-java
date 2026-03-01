package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record MaintenanceType(
    long maintenanceTypeId,
    String maintenanceTypeName,
    String maintenanceCategory,
    Integer typicalIntervalKm,
    Integer typicalIntervalMonths,
    BigDecimal typicalCostEstimate,
    String description,
    LocalDateTime createdAt
    ) {
}
