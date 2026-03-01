package data.models;

import java.time.LocalDateTime;

public final record DriverVehicleAssignment(
    long assignmentId,
    long driverId,
    long vehicleId,
    LocalDateTime assignmentStartTimestamp,
    LocalDateTime assignmentEndTimestamp,
    boolean isPrimaryDriver,
    String notes,
    LocalDateTime createdAt
    ) {
}
