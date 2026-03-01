package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.AlertRule;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class AlertRuleRepositoryTests {
    private final long organizationId;

    public AlertRuleRepositoryTests(TestDataFixture testDataFixture) {
        organizationId = testDataFixture.getOrganizationId();
    }

    @Test
    public final void findById_ShouldReturnAlertRule_WhenIdExists() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "Find Test Rule", "FUEL", "EFFICIENCY",
            "fuel_level < threshold", new BigDecimal("15.0"), "MEDIUM",
            "A test alert rule",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        AlertRule found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertRuleId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Find Test Rule", found.ruleName());
        Assertions.assertEquals("FUEL", found.ruleType());
        Assertions.assertEquals("EFFICIENCY", found.ruleCategory());
        Assertions.assertEquals("fuel_level < threshold", found.ruleCondition());
        Assertions.assertEquals(0, new BigDecimal("15.0").compareTo(found.thresholdValue()));
        Assertions.assertEquals("MEDIUM", found.severityLevel());
        Assertions.assertEquals("A test alert rule", found.description());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "Null Test Rule", "SPEED", "SAFETY",
            "speed > threshold", null, "HIGH", null,
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        AlertRule found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertRuleId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Null Test Rule", found.ruleName());
        Assertions.assertEquals("SPEED", found.ruleType());
        Assertions.assertEquals("SAFETY", found.ruleCategory());
        Assertions.assertEquals("speed > threshold", found.ruleCondition());
        Assertions.assertNull(found.thresholdValue());
        Assertions.assertEquals("HIGH", found.severityLevel());
        Assertions.assertNull(found.description());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();

        AlertRule found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "FindAll Test Rule", "TEMPERATURE", "MAINTENANCE",
            "temp > threshold", new BigDecimal("85.0"), "LOW", "Temperature monitoring rule",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        ArrayList<AlertRule> alertRules = repository.findAll();

        Assertions.assertTrue(alertRules.size() >= 1);

        boolean found = false;
        for (AlertRule alertRule : alertRules) {
            if (alertRule.alertRuleId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyAlertRule_WhenIdExists() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "Original Rule", "SPEED", "SAFETY",
            "speed > threshold", new BigDecimal("100.0"), "HIGH", "Original speed monitoring rule",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        AlertRule updatedRule = new AlertRule(
            insertedId, organizationId, "Updated Rule", "GEOFENCE", "COMPLIANCE",
            "location outside boundary", new BigDecimal("0.0"), "CRITICAL",
            "Updated description",
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedRule);
        Assertions.assertTrue(updateResult);

        AlertRule found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertRuleId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Updated Rule", found.ruleName());
        Assertions.assertEquals("GEOFENCE", found.ruleType());
        Assertions.assertEquals("COMPLIANCE", found.ruleCategory());
        Assertions.assertEquals("location outside boundary", found.ruleCondition());
        Assertions.assertEquals(0, new BigDecimal("0.0").compareTo(found.thresholdValue()));
        Assertions.assertEquals("CRITICAL", found.severityLevel());
        Assertions.assertEquals("Updated description", found.description());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "Original Rule", "SPEED", "SAFETY",
            "speed > threshold", new BigDecimal("100.0"), "HIGH", "Original speed monitoring rule",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        AlertRule updatedRule = new AlertRule(
            insertedId, organizationId, "Updated Rule", "GEOFENCE", "COMPLIANCE",
            "location outside boundary", null, "CRITICAL",
            null,
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedRule);
        Assertions.assertTrue(updateResult);

        AlertRule found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.alertRuleId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Updated Rule", found.ruleName());
        Assertions.assertEquals("GEOFENCE", found.ruleType());
        Assertions.assertEquals("COMPLIANCE", found.ruleCategory());
        Assertions.assertEquals("location outside boundary", found.ruleCondition());
        Assertions.assertNull(found.thresholdValue());
        Assertions.assertEquals("CRITICAL", found.severityLevel());
        Assertions.assertNull(found.description());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule nonExistent = new AlertRule(
            Long.MAX_VALUE, Long.MAX_VALUE, "Non-Existent", "SPEED", "SAFETY",
            "speed > 0", new BigDecimal("50.0"), "LOW", "Non-existent rule",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveAlertRule_WhenIdExists() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule testRule = new AlertRule(
            0L, organizationId, "Delete Test Rule", "SPEED", "SAFETY",
            "speed > 0", new BigDecimal("75.0"), "LOW", "Rule to be deleted",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testRule);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        AlertRule found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
