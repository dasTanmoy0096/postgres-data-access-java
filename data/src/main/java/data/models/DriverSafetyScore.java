package data.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final record DriverSafetyScore(
    long safetyScoreId,
    long driverId,
    LocalDate evaluationPeriodStart,
    LocalDate evaluationPeriodEnd,
    int totalTrips,
    BigDecimal totalDistanceKm,
    BigDecimal totalDurationHours,
    int harshAccelerationCount,
    int harshBrakingCount,
    int harshCorneringCount,
    int speedingCount,
    int idlingMinutes,
    BigDecimal overallScore,
    BigDecimal accelerationScore,
    BigDecimal brakingScore,
    BigDecimal corneringScore,
    BigDecimal speedingScore,
    BigDecimal efficiencyScore,
    LocalDateTime createdAt
    ) {
}
