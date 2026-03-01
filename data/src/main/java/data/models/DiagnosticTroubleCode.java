package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record DiagnosticTroubleCode(
    long dtcId,
    long vehicleId,
    String dtcCode,
    String dtcDescription,
    String dtcSeverity,
    LocalDateTime occurrenceTimestamp,
    LocalDateTime clearedTimestamp,
    boolean isActive,
    BigDecimal odometerAtOccurrenceKm,
    LocalDateTime createdAt
    ) {
}
