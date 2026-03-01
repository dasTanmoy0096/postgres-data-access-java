package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record Geofence(
    long geofenceId,
    long organizationId,
    String geofenceName,
    String geofenceType,
    BigDecimal centerLatitude,
    BigDecimal centerLongitude,
    BigDecimal radiusMeters,
    String polygonCoordinates,
    String description,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
