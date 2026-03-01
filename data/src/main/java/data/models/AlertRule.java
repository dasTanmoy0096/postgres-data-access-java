package data.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final record AlertRule(
    long alertRuleId,
    long organizationId,
    String ruleName,
    String ruleType,
    String ruleCategory,
    String ruleCondition,
    BigDecimal thresholdValue,
    String severityLevel,
    String description,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
    ) {
}
