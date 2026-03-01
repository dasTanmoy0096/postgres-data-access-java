package data.models;

import java.time.LocalDateTime;

public final record VehicleMake(
    long vehicleMakeId,
    String makeName,
    String countryOfOrigin,
    LocalDateTime createdAt
    ) {
}
