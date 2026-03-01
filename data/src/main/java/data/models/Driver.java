package data.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final record Driver(
    long driverId,
    long organizationId,
    String driverCode,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    String licenseNumber,
    String licenseClass,
    String licenseIssuingCountry,
    LocalDate licenseExpiryDate,
    String contactPhone,
    String contactEmail,
    String addressLine1,
    String addressLine2,
    String city,
    String stateProvince,
    String postalCode,
    LocalDate hireDate,
    LocalDate terminationDate,
    boolean isActive,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
