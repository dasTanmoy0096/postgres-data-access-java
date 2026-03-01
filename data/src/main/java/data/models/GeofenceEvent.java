package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record GeofenceEvent(
    long geofenceEventId,
    long vehicleId,
    long geofenceId,
    String eventType,
    LocalDateTime eventTimestamp,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal speedKmh,
    LocalDateTime createdAt
    ) {
}
