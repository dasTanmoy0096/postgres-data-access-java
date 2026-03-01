package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record TripWaypoint(
    long waypointId,
    long tripId,
    LocalDateTime waypointTimestamp,
    int waypointSequence,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal speedKmh,
    BigDecimal headingDegrees,
    BigDecimal odometerKm,
    LocalDateTime createdAt
    ) {
}
