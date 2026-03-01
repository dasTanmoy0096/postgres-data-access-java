package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record SensorType(
    long sensorTypeId,
    String sensorTypeName,
    String sensorCategory,
    String measurementUnit,
    String dataType,
    BigDecimal minValue,
    BigDecimal maxValue,
    String description,
    LocalDateTime createdAt
    ) {
}
