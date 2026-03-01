package data.models;

import java.time.LocalDateTime;

public final record Organization(
    long organizationId,
    String organizationName,
    String organizationCode,
    String industryType,
    String countryCode,
    String timezone,
    String contactEmail,
    String contactPhone,
    String addressLine1,
    String addressLine2,
    String city,
    String stateProvince,
    String postalCode,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
